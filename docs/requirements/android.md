# Android

Requirements and design that are specific to the Android application.
The screens are those of [ui.md](ui.md).

## Requirements

### Android application
`req~android-app~1`

The application runs on Android 8.0 (API level 26) and later with the same screens as on the desktop.

Covers:

* `feat~platforms~1`

Needs: dsn

### File of a document provider
`req~document-provider-file~1`

On Android, the user chooses the todo.txt file with the document picker of the system.
The file may belong to any document provider, including that of a cloud storage application.

Covers:

* `feat~sync-local-folder~1`

Needs: dsn

### File in OneDrive
`req~onedrive-file~1`

The user uses a todo.txt file that is stored in OneDrive: on Android by choosing it in the document picker, on the desktop by choosing it in the folder that the OneDrive client synchronizes.

Covers:

* `feat~sync-onedrive~1`

Needs: dsn

### Sharing to the application
`req~share-actions~1`

On Android, the user shares a text from another application, such as the link of an article, to koppter, which adds it as a task without asking anything.
The user defines share actions: each has a name and states what the task gets besides the shared text, such as a context, a due date relative to the day of sharing and a duration.
Each share action is a target of its own where the system offers that.

Covers:

* `feat~platforms~1`

Needs: dsn

### Folder of a document provider
`req~document-provider-folder~1`

On Android, the user chooses a folder with the document picker of the system instead of a single file.
The application then uses the file `todo.txt` of that folder together with the files next to it.

Covers:

* `feat~sync-local-folder~1`

Needs: dsn

### Back gesture
`req~back~1`

The back gesture of Android first closes what lies above the list and then returns to the list; from the list, it warns, as other applications do, and leaves the application when it follows at once.

Covers:

* `feat~platforms~1`

Needs: dsn

### Widget for the home screen
`req~android-widget~1`

On Android, the user places a widget on the home screen that shows what is planned from now on, by day, with the time of each block.
When nothing is planned from now on, it shows the open tasks as the list of the application does.

Covers:

* `feat~platforms~1`
* `feat~planning~1`

Needs: dsn

### Notification of a block
`req~android-block-notification~3`

On Android, the application tells the user with a notification that a block of the plan starts.
The notification names the task and the times of the block and offers to start the clock of the task, to plan it later today and to leave it for today.
It does not offer to complete the task, as a tap by mistake would do that.
A watch that is connected to the phone shows the notification with these actions.

Covers:

* `feat~platforms~1`
* `feat~planning~1`

Needs: dsn

### Alarm for a block of priority A
`req~android-alarm-of-priority-a~1`

On Android, the notification of a block of a task with a priority set in the configuration file, A if none is set, rings like an alarm clock at the start of the block, also while Do Not Disturb lets alarms through, so that a user who does not look at the phone in a hectic morning does not miss a task that is due at a time, such as packing before leaving.
The configuration file may set several priorities, or none, so that no block rings.
The notifications of the other blocks stay as they are.

Covers:

* `feat~platforms~1`
* `feat~planning~1`

Needs: dsn

### Snooze of an alarm
`req~android-alarm-snooze~1`

On Android, the notification of a block that rings like an alarm clock lets the user ring it again in 15 minutes, 30 minutes or an hour, plan the task after the block, or stop it, so that a user who cannot act at once is reminded again without changing the plan.
It keeps the actions to start the clock and to leave the task for today.

Covers:

* `feat~platforms~1`
* `feat~planning~1`

Needs: dsn

### Alarm of a task
`req~task-alarm~1`

The user lets the block of a single task ring like an alarm clock on Android, with its snooze, whatever its priority, so that an appointment at a fixed time, such as one at the dentist, is not missed, while other tasks with a fixed time, such as lunch, stay quiet.

Covers:

* `feat~platforms~1`
* `feat~planning~1`

Needs: dsn

### Application as the home screen
`req~android-home-screen~1`

On Android, the user makes koppter the home screen of a device, such as a tablet that is to show nothing but the tasks: the device then starts into koppter, and the home button returns to it.
A device on which the user did not ask for it does not offer koppter as a home screen.

Covers:

* `feat~platforms~1`

Needs: dsn

### Other applications from the home screen
`req~android-apps~1`

On a device whose home screen is koppter, such as a tablet in a hallway, the user starts another application of the device from koppter, such as the one for the lights, and returns with the home button.
The applications are recognized by their icons, and those that the user starts most often are found first.

Covers:

* `feat~platforms~1`

Needs: dsn

### Update from GitHub
`req~android-update~1`

A user who installed the APK of a release on GitHub learns in the application that there is a newer release and installs it from there, without looking for the file in a browser.

Covers:

* `feat~platforms~1`

Needs: dsn

### Agenda on a watch
`req~watch-agenda~1`

On a watch with Wear OS that is connected to the phone, the user sees what the widget shows: what is planned from now on, by day, or the open tasks when nothing is planned.
The user completes a task there, after confirming it.

Covers:

* `feat~platforms~1`
* `feat~planning~1`

Needs: dsn

### Tile on a watch
`req~watch-tile~1`

The user adds a tile to the watch that shows the next tasks of the agenda without opening the application.

Covers:

* `feat~platforms~1`
* `feat~planning~1`

Needs: dsn

## Design

### Shared UI as an Android library
`dsn~android-shell~1`

The module `:app` has an Android library target next to the desktop target; the screens are compiled for both from `commonMain`.
The module `:android` contains the activity, which creates the controller and shows `App`.

Covers:

* `req~android-app~1`

Needs: impl

### Locations on Android
`dsn~android-locations~1`

The settings file is `settings.properties` in the private files directory of the application.
Without a configured location, the todo.txt file is `todo.txt` in the same directory.
A configured location that starts with `content:` is opened as a document, or as a folder if it is the root of a tree of documents; any other is opened as a file.

Covers:

* `req~android-app~1`
* `req~persistent-settings~1`

Needs: impl

### Document storage
`dsn~document-storage~1`

`DocumentStorage` reads and writes the document behind a `content:` URI through the `PlatformFile` of FileKit.
The version is the modification time together with the size, as reported by the document provider.

Covers:

* `req~document-provider-file~1`
* `req~external-changes~1`
* `req~onedrive-file~1`
* `adr~onedrive-through-platform~1`

Needs: impl

### Folder storage
`dsn~folder-storage~1`

`FolderStorage` reads and writes the file `todo.txt` of a folder behind a `content:` URI and, as `CompanionFiles`, the files next to it by their path below the folder.
It finds a document by its name at every access: with some document providers, the address of a document does not contain its name, so that the address of a document that was created since is not known in advance.
It creates the directory of a file before it writes the file.
A folder without the file `todo.txt` reads as an empty list, a folder that is not accessible as a failure.

Covers:

* `req~document-provider-folder~1`
* `req~external-changes~1`

Needs: impl

### Choose the folder
`dsn~choose-folder~1`

Next to the button for a file, the settings dialog has a button that opens the dialog of the platform for a folder, through FileKit.
On Android, the application bookmarks the chosen folder, which takes the persistable read and write permission for it, and the location is the URI of the tree of the folder.
On the desktop, the location is the path of the file `todo.txt` in the chosen folder, which need not exist yet; a folder of a git repository is thus used as `dsn~git-detection~1` says.

Covers:

* `req~document-provider-folder~1`
* `req~choose-file~1`

Needs: impl

### Choose the file
`dsn~choose-file~1`

The settings dialog has a button that opens the file dialog of the platform and puts the chosen location into the field.
Both platforms open the dialog through FileKit ([decision 0036](../decisions/0036-file-dialogs-and-document-access-through-filekit.md)).
On Android, this is the document picker; the application bookmarks the chosen document, which takes the persistable read and write permission for it.
On the desktop, this is the file dialog of the operating system, which is shown from a thread of its own, so that the user interface keeps running as usual while the dialog is open.
The help of the field tells that the files next to the todo.txt file belong to it.
Below the button, the dialog shows what the platform passes as `chooseFileNote`: on Android, that the document picker gives access to a chosen file alone and that a chosen folder has the files next to the todo.txt file.

Covers:

* `req~document-provider-file~1`
* `req~choose-file~1`
* `req~onedrive-file~1`
* `adr~onedrive-through-platform~1`

Needs: impl

### Back gesture
`dsn~back~1`

`App` takes a `backHandler` from the platform: back closes the navigation drawer with the filter panel if it is open, and otherwise shows the list.
From the list, back shows the short message *Back again leaves koppter.*; another back while the message is shown calls the `leave` of the platform.
The Android application passes the `BackHandler` of its activity and moves its task to the background to leave, as back does it for the first activity of an application since Android 12; the desktop application passes none.
A dialog closes on back by itself, with the question about changes that are not saved.

Covers:

* `req~back~1`

Needs: impl, utest

### Share actions
`dsn~share-actions~1`

A `ShareAction` has a title and a template, a line in todo.txt syntax in which `{}` stands for the shared text; without `{}`, the shared text stands in front.
The values of `due:` and `t:` in the template may be relative to the day of sharing, as in the filter expressions: `due:2w`.
The shared text becomes the body of the task as it is, with line breaks as blanks.
A priority at the start of the template, `(B) {}`, is the priority of the task; without one, and without actions, it is D, below the C of a task entered by hand, since a shared task is not clarified yet.
A priority elsewhere in the template is text of the task, as in `{} (B)`; `ShareAction.problem` tells it with the corrected template.
The settings show the problem in place of the help below the field, in the color of an error, while the user types, and saving stays possible, since such a text may be meant.
The actions are kept in `koppter.yml` under the key `share-actions` and edited in the settings dialog, one per line as `title = template`.
`TodoController.share` applies the action with the given title, or the first one, and adds the task; without actions, the shared text is the task.

Covers:

* `req~share-actions~1`

Needs: impl, utest

### Share target on Android
`dsn~android-share-target~1`

`ShareActivity` receives text, or an image as `dsn~note-images~1` says, that is shared to the application, adds the task through a controller of its own, tells the result in a toast and finishes without showing a screen.
Its theme is translucent rather than `Theme.NoDisplay`, which requires the activity to finish before it is resumed, and the task is added on a thread.
Its subject is the first of `EXTRA_SUBJECT`, `EXTRA_TITLE` and the label of the clip, which the share sheet shows as the title of its preview.
A shared text that is a link alone, without a subject, becomes the Markdown link with the title of its page (`dsn~link-titles~1`); the page is waited for five seconds at most, on a thread other than the main thread.
The log names the extras that the sharing application sent, without their values.
`MainActivity` publishes one shortcut per share action; from Android 10 on, the share sheet offers these shortcuts as targets, and the id of the chosen shortcut names the action.
The entry of the application itself in the share sheet applies the first action.

Covers:

* `req~share-actions~1`

Needs: impl

### Links on Android
`dsn~android-links~1`

The manifest declares that `MainActivity` views links of the scheme `koppter`, and starts it as a single task, so that a link reaches the open application.
The activity passes the link of the intent that started it, and of each later intent, to `TodoController.openLink`; after a change of the configuration it does not pass the first one again.

Covers:

* `req~app-links~1`

Needs: impl

### Widget on Android
`dsn~android-widget~1`

`AgendaWidget` shows today's date as its title and a list that `AgendaWidgetService` fills through a controller of its own.
`CalendarTxt.ahead` gives the blocks of `calendar.txt` that have not ended, in the order of time; the list shows them under a heading per day, each with the text of its task and its times.
Without such a block, the list shows the open tasks of the filtered list.
It is placed at two cells by one and grows in both directions.
The widget is refreshed every half hour and when `MainActivity` stops; a click on it opens the application.
Its colors are those of the system theme from Android 12 on.

Covers:

* `req~android-widget~1`

Needs: impl, utest

### Notification of a block on Android
`dsn~android-block-notification~3`

`CalendarTxt.next` gives the first block that starts after now, and `scheduleBlockAlarm` sets an alarm for its start: when `MainActivity` stops, when the widget is refreshed, after the device started and after the application was updated.
The alarm is inexact, so that it needs no permission; the system may deliver it some minutes late.
`PlanReceiver` receives it and shows the block that `CalendarTxt.current` gives, if its task is open: the description as the title, the times as the text and three actions, carried out through a controller of its own:
*Start* starts the clock of the task, *Postpone* gives the task today as its threshold date and the end of the block as its time `after:`, see `dsn~not-before-time~1`, and plans again, and *Not today* gives the task tomorrow as its threshold date and plans again.
There is no *Done*, as a tap on it by mistake would complete the task; Android shows at most three actions.
*Start*, the most frequent, stands first.
After an action the notification leaves; after a failure it stays for another try, and the receiver works off the main thread, as planning may read calendars from the network.
A block of travel time and a block whose task was completed, deleted or edited since get no notification.
The notification leaves when its block ends, and each alarm sets the next one.
From Android 13 on, `MainActivity` asks for the permission to notify when the file has a plan.
Wear OS shows the notifications of the phone with their actions, so the watch needs no code for it.

Covers:

* `req~android-block-notification~3`

Needs: impl, utest

### Alarm for a block of priority A on Android
`dsn~android-alarm-of-priority-a~1`

`ConfigFile.alarmPriorities` gives the priorities under `priorities` below the key `alarm` of `koppter.yml`, the letters A to Z of the value; A if the file does not have the key, none if the value is empty.
When the next block belongs to a task with one of them, `scheduleBlockAlarm` sets an exact alarm clock for its start, for which the manifest asks for `USE_EXACT_ALARM`, and on Android 12 for `SCHEDULE_EXACT_ALARM`; where the system denies exact alarms, the alarm stays inexact.
`PlanReceiver` shows such a block in the channel *Plan, alarm*: of high importance, with the sound of the alarm clock as an alarm, with vibration and with the category of an alarm, which Do Not Disturb lets through unless the user forbade alarms.
The notification is insistent: it rings again until the user opens the notifications.
The user turns the channel off or changes its sound in the settings of the system; koppter has no setting of its own for it.

Covers:

* `req~android-alarm-of-priority-a~1`

Needs: impl, utest

### Snooze of an alarm on Android
`dsn~android-alarm-snooze~1`

In the notification of a block in the channel *Plan, alarm*, *Snooze* stands in place of *Postpone*, as Android shows at most three actions.
It opens `SnoozeActivity`, a menu over the lock screen with *Snooze 15 minutes*, *Snooze 30 minutes*, *Snooze 1 hour*, *Postpone* and *Dismiss*; backing out of it leaves the notification.
A snooze removes the notification and sets an exact alarm, where the system allows it, after which `PlanReceiver` shows the block again with the same name and times, if its task is still open; that notification does not leave when the block ends.
*Postpone* does what it does in the notification of other blocks, and *Dismiss* removes the notification.
The system drops the alarm of a snooze when the device restarts.

Covers:

* `req~android-alarm-snooze~1`

Needs: impl

### Alarm of a task on Android
`dsn~task-alarm~1`

The tag `alarm:` with any value, `on` as the dialog writes it, makes `TodoController.rings` true for the task, as a priority under `alarm` in `koppter.yml` does; `scheduleBlockAlarm` and `PlanReceiver` then treat its blocks as in `dsn~android-alarm-of-priority-a~1` and `dsn~android-alarm-snooze~1`.
The edit dialog shows the checkbox *Alarm on Android* below the field *Fixed time* while that field holds a text or the box is checked: a block without a fixed time starts whenever the plan puts it, which an alarm does not suit, and a checked box does not vanish when the time is cleared.
Checking it writes `alarm:on` on Save, and an unchecked box removes the tag; Cancel writes nothing.
The check of the tags knows the tag.

Covers:

* `req~task-alarm~1`
* `adr~task-alarm-tag~1`

Needs: impl, utest

### Home screen on Android
`dsn~android-home-screen~1`

The manifest has the alias `HomeScreen` of `MainActivity` with the categories `HOME` and `DEFAULT`, which is disabled: an enabled one would put koppter into the list of home apps of every device.
The settings dialog has the checkbox *Offer koppter as the home screen of this device* in a tab of its own, *Device*, which stands last, as it is set once for a device; the text below it says how the user leaves koppter and how the choice is undone.
Save passes a changed choice to `MainActivity`, which enables or disables the alias through the package manager; Cancel changes nothing.
The package manager keeps the state, which the dialog shows; the settings of koppter do not repeat it, so a backup that is restored on another device does not turn it on there.
After the alias was enabled, `MainActivity` opens the screen of the system for the home app, where the user chooses koppter; where the system has no such screen, it asks at the next press of the home button.
The application does not lock the device to itself: the notifications and the settings of the system stay in reach.

Covers:

* `req~android-home-screen~1`

Needs: impl, utest

### Applications of the device
`dsn~android-apps~1`

While koppter is the home screen, the buttons of the top bar have *Apps* before the settings, a word, as the user looks for the other applications; without it, there is no way to them but the settings of the system.
A device with another home screen does not show the button: there, the home button leads to the applications.
The top bar of a narrow window leaves out the name koppter while it has the button, for which a phone has no room beside it.
`AppsDialog` lists what `MainActivity` reads from the package manager: the activities that a home screen starts, without koppter, each with its icon and its name; the manifest declares that query, without which the system hides the other applications.
Below *Most used* stand the five applications that were started most often from the dialog, the most used first, in one row where the width gives each 120 dp; below *All* stand all applications, those five as well, by their names in the order of the alphabet, so that an application keeps its place whether it is used much or not.
Before the first start, the dialog has the list of all alone, without the headings.
The applications stand beside each other as far as the width holds them, each at least 160 dp wide, and *More apps below* says so while some are out of view.
A click starts the application in a task of its own, as a home screen does, and closes the dialog; the home button returns to koppter.
The setting `appStarts` of the device counts the starts, one line per application as `package/activity=number` (`appStarts`, `withStart`); an application that did not start is not counted.
The answers to the flow: starting an application is all that is done here, so the list stands below the title and scrolls alone, the title and Cancel stay in view; Cancel, Esc, a click beside the dialog and back close it and start nothing; an application that the system does not start is named with the cause in the color of an error above the list, which stays open; of what is chosen, the number of starts alone is kept; the list is read off the main thread, and the dialog says so until it is there.
An address, such as that of a page in the local network, is not started from here: a browser of the list shows it.

Covers:

* `req~android-apps~1`

Needs: impl, utest

### Update from the latest release
`dsn~android-update~1`

An APK of the release workflow, whose version name is the date of its release, asks GitHub whenever it comes to the foreground, and every six hours while it stays there, for the tag of the latest release, from the redirect of `/releases/latest`; a build with the version name `0`, as of a developer, does not ask.
If the tag is not that of the running version, the top bar shows the button *Update*, a word, as no icon tells that the application is replaced; the top bar of a narrow window leaves out the name koppter while it has the button, as with *Apps*; when the tag cannot be read, the log names the cause, the button stays as it was, and the application asks again after five minutes.
A click downloads `koppter-<date>.apk` of that release off the main thread into a session of the package installer, while the button says *Downloading update* and does nothing more.
The system then asks the user, the first time also for the permission to install applications from koppter, and installs the APK over the application, which has the same key and so keeps its data.
The answers to the flow: the update is rare and the button stands first in the top bar while there is one; Cancel in the dialog of the system leaves the application as it was and offers the update again; a download or an installation that fails is named with its cause in the message at the bottom of the window; nothing is kept in the settings.
The watch application is not updated this way: it has no top bar to offer it and is installed with `adb`.

Covers:

* `req~android-update~1`

Needs: impl, utest

### Agenda for the widget and the watch
`dsn~watch-agenda~1`

`TodoController.agenda` gives the lines that the widget and the watch show: the blocks that `CalendarTxt.ahead` gives under a line per day, or the open tasks of the filtered list.
A line of an open task carries the name that the plan has for the task, which tells tasks with the same text apart.
`TodoController.entryNamed` finds the open task of a name, so that a completion names its task by it: the line of the task may change in between, and a task that is completed already is not found and thus not reopened.

Covers:

* `req~watch-agenda~1`

Needs: impl, utest

### Watch through the Data Layer
`dsn~watch-data-layer~1`

The module `:wear` is an application for Wear OS with the application id of the phone application and its signature, without which the Data Layer does not connect the two.
The phone application stores the first 50 lines of the agenda as the item `/koppter/agenda`: a list `lines` of maps with `day`, or with `text` and optionally `times` and `name`.
It does so when `MainActivity` stops, when the widget is refreshed, when the alarm of a block arrives and after each message of the watch.
The watch application shows the item while it is open, days as headings and tasks as buttons, and sends `/koppter/refresh` when it comes to the front, as blocks may have ended since.
A tap on a task asks whether to complete it; the answer sends `/koppter/complete` with the name of the task, and `WatchListenerService` of the phone application completes it through a controller of its own and stores the agenda again.
The item carries the time at which it was stored, so that the watch is told of it also when the lines stayed the same.
A line without a name, whose task was completed, deleted or edited since, is shown and cannot be tapped.

Covers:

* `req~watch-agenda~1`
* `adr~watch-through-data-layer~1`

Needs: impl

### Tile of the watch application
`dsn~watch-tile~1`

`AgendaTileService` of `:wear` reads the item `/koppter/agenda` and shows the first day as the title and the first two tasks below it, each with its times if it has a block; a tap opens the application.
`AgendaListenerService` has the tile drawn again when the phone stored the agenda, which it does when a block starts as well.
The tile does not ask the phone, so it keeps a block that ended until the phone stores the agenda the next time.

Covers:

* `req~watch-tile~1`

Needs: impl
