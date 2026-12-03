package io.github.koppor.koppter.android

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import io.github.koppor.koppter.plan.CalendarTxt
import io.github.koppor.koppter.sync.GitSetup
import io.github.koppor.koppter.ui.TodoController
import kotlinx.datetime.toJavaLocalDate
import org.tinylog.Logger
import java.time.ZoneId
import kotlinx.coroutines.runBlocking
import kotlin.concurrent.thread

private const val ACTION_START = "io.github.koppor.koppter.android.BLOCK_START"
private const val ACTION_CLOCK = "io.github.koppor.koppter.android.BLOCK_CLOCK"
private const val ACTION_POSTPONE = "io.github.koppor.koppter.android.BLOCK_POSTPONE"
private const val ACTION_NOT_TODAY = "io.github.koppor.koppter.android.BLOCK_NOT_TODAY"
private const val EXTRA_NAME = "name"
private const val EXTRA_END = "end"
private const val CHANNEL = "plan"
private const val ALARM_CHANNEL = "alarm"

// One notification: that of a block replaces that of the block before.
private const val NOTIFICATION = 1

/**
 * Sets the alarm for the start of the next block of the plan, in place of the one set before.
 * One alarm is enough, as [PlanReceiver] sets the following one.
 */
// [impl->dsn~android-block-notification~3]
internal fun Context.scheduleBlockAlarm(controller: TodoController) {
    val alarms = getSystemService(AlarmManager::class.java)
    val alarm = PendingIntent.getBroadcast(this, 0, Intent(this, PlanReceiver::class.java).setAction(ACTION_START), PendingIntent.FLAG_IMMUTABLE)
    val next = CalendarTxt.next(controller.planBlocks.orEmpty(), controller.today(), controller.minuteOfDay())
    if (next == null) {
        alarms.cancel(alarm)
        return
    }
    val start = next.date.toJavaLocalDate().atStartOfDay(ZoneId.systemDefault()).plusMinutes(next.span.start.toLong())
    // [impl->dsn~android-alarm-of-priority-a~1]
    // A block that rings like an alarm clock rings on time: an inexact alarm may come minutes after the user left.
    if (controller.entryOf(next)?.task?.priority in controller.alarmPriorities && (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms())) {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        alarms.setAlarmClock(AlarmManager.AlarmClockInfo(start.toInstant().toEpochMilli(), open), alarm)
        return
    }
    // ponytail: an inexact alarm, which needs no permission; the system may deliver it some minutes late, more so while the device idles.
    // USE_EXACT_ALARM, which is meant for calendars, if that shows.
    alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, start.toInstant().toEpochMilli(), alarm)
}

/** Shows the block that runs now, if its task is open. */
private fun Context.notifyBlock(controller: TodoController) {
    val minute = controller.minuteOfDay()
    val block = CalendarTxt.current(controller.planBlocks.orEmpty(), controller.today(), minute) ?: return
    // Not for travel time, and not for a task that was completed, deleted or edited since it was planned.
    val entry = controller.entryOf(block) ?: return
    val manager = getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(NotificationChannel(CHANNEL, "Plan", NotificationManager.IMPORTANCE_DEFAULT))
    // [impl->dsn~android-alarm-of-priority-a~1]
    // Do Not Disturb lets alarms through by default, so the sound of an alarm reaches the user in a hectic morning; the settings of the system turn the channel off.
    val urgent = entry.task.priority in controller.alarmPriorities
    if (urgent) {
        manager.createNotificationChannel(
            NotificationChannel(ALARM_CHANNEL, "Plan, alarm", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
                )
                enableVibration(true)
            },
        )
    }
    val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
    // The name of the task in the plan, not its line: the file may change until the action is chosen.
    fun action(action: String) = PendingIntent.getBroadcast(
        this, 0, Intent(this, PlanReceiver::class.java).setAction(action).putExtra(EXTRA_NAME, block.text).putExtra(EXTRA_END, block.span.end),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val icon = Icon.createWithResource(this, R.drawable.ic_notification)
    manager.notify(
        NOTIFICATION,
        Notification.Builder(this, if (urgent) ALARM_CHANNEL else CHANNEL)
            .setSmallIcon(icon)
            .setCategory(if (urgent) Notification.CATEGORY_ALARM else Notification.CATEGORY_REMINDER)
            .setContentTitle(entry.task.description)
            .setContentText(CalendarTxt.timesText(block.span))
            .setContentIntent(open)
            .setAutoCancel(true)
            // No *Done*: a tap by mistake would complete the task. Android shows at most three actions.
            .addAction(Notification.Action.Builder(icon, "Start", action(ACTION_CLOCK)).build())
            .addAction(Notification.Action.Builder(icon, "Postpone", action(ACTION_POSTPONE)).build())
            .addAction(Notification.Action.Builder(icon, "Not today", action(ACTION_NOT_TODAY)).build())
            // The notification leaves with its block.
            .setTimeoutAfter((block.span.end - minute) * 60_000L)
            .build()
            // Rings and vibrates again until the user looks at it, as an alarm clock does.
            .apply { if (urgent) flags = flags or Notification.FLAG_INSISTENT },
    )
}

/**
 * Receives the alarm of a block and shows the block, and carries out the action that the user chooses in the notification.
 * It also runs after the device started and after the application was updated, as the system drops the alarm then.
 */
// [impl->dsn~android-block-notification~3]
class PlanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        // Not on the main thread, as the widget does it: the controller reads the file.
        thread {
            try {
                // ponytail: a controller per broadcast, as the share target does; its push may be cut short in the same way.
                val controller = context.todoController(GitSetup(context.filesDir.toPath().resolve("git")))
                val entry = intent.getStringExtra(EXTRA_NAME)?.let(controller::entryNamed)
                if (intent.action == ACTION_START) {
                    context.notifyBlock(controller)
                } else {
                    when (intent.action) {
                        ACTION_CLOCK -> entry?.let(controller::start)
                        ACTION_POSTPONE -> entry?.let { runBlocking { controller.postpone(it, intent.getIntExtra(EXTRA_END, controller.minuteOfDay())) } }
                        ACTION_NOT_TODAY -> entry?.let { runBlocking { controller.notToday(it) } }
                    }
                    // After a failure, the notification stays for another try.
                    if (controller.error == null) context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
                    context.updateAgendaWidgets()
                }
                context.publishAgenda(controller)
            } catch (e: Exception) {
                Logger.error(e, "The notification of the plan failed")
            } finally {
                pending.finish()
            }
        }
    }
}
