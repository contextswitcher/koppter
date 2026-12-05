package io.github.koppor.koppter.android

import android.app.Activity
import android.app.AlertDialog
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.Bundle

/**
 * The menu of *Snooze* in the notification of an alarm: ring again later, plan the task after the block, or stop ringing.
 * Backing out of it leaves the notification as it is.
 */
// [impl->dsn~android-alarm-snooze~1]
class SnoozeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The alarm rings on the lock screen as well; the menu must not ask to unlock first.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) setShowWhenLocked(true)
        val choices = listOf("Snooze 15 minutes", "Snooze 30 minutes", "Snooze 1 hour", "Postpone", "Dismiss")
        AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_Alert)
            .setTitle(intent.getStringExtra(Intent.EXTRA_TITLE))
            .setItems(choices.toTypedArray()) { _, which ->
                // The receiver carries out the action off the main thread and removes the notification after it.
                fun send(action: Intent.() -> Intent) = sendBroadcast(Intent(this, PlanReceiver::class.java).putExtras(intent).action())
                when (which) {
                    0 -> send { setAction(ACTION_SNOOZE).putExtra(EXTRA_MINUTES, 15) }
                    1 -> send { setAction(ACTION_SNOOZE).putExtra(EXTRA_MINUTES, 30) }
                    2 -> send { setAction(ACTION_SNOOZE).putExtra(EXTRA_MINUTES, 60) }
                    3 -> send { setAction(ACTION_POSTPONE) }
                    else -> getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
                }
            }
            .setOnDismissListener { finish() }
            .show()
    }
}
