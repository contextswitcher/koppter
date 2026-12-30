# Installing

The [latest release](https://github.com/contextswitcher/koppter/releases/latest) carries the application as files to install:

| File | System |
| --- | --- |
| `koppter-<date>.apk` | Android |
| `koppter-wear-<date>.apk` | [Watch](watch.md) with Wear OS 3 or later, next to the Android application of the same release on the phone |
| `koppter_<version>_amd64.deb` | Linux with Debian packages, such as Debian and Ubuntu |
| `koppter-<version>.msi` | Windows; installs for the current user |
| `koppter-<version>.dmg` | macOS on Apple Silicon |

There is one release per day on which something changed, named after that day.
The version of a desktop package is that day as `YY.M.D`, such as `26.11.14`.

The Android application shows *Update* in its top bar when there is a newer release, and installs it after the system asked.
A watch has neither a browser nor a file manager: its file is installed from a computer with `adb install koppter-wear-<date>.apk`, after *ADB debugging* and *Wireless debugging* were switched on in the developer options of the watch and the computer was paired with `adb pair` and connected with `adb connect`.

The desktop packages bring their own Java runtime.
They are not signed: Windows and macOS warn before they open them, and macOS opens the application only after it is allowed under *Privacy & Security* in the system settings.

## In the browser

The [web version](https://contextswitcher.github.io/koppter/app/) needs no installation and no account.
It keeps the tasks in the storage of the browser: they are there again at the next visit in the same browser, and nowhere else.
Clearing the data of the site deletes them.

*Download todo.txt* in the settings saves the `todo.txt` file alone.
*Download all as ZIP* saves it with its notes and the other files next to it; unpacked into a folder, the desktop application opens them with *Choose folder*.
*Choose file* copies a `todo.txt` file, or such a ZIP archive, into the browser and shows it; the file itself does not change.
The tasks that were there before are kept: an empty *Name of the list in this browser* in the settings shows them again, and the name of a list shows that list.

The web version has no synchronization, no shared lists and no images from the device, and it reads neither calendars by their address nor Outlook, OneNote and LaTeX documents.

### Exchange with TaskFlow

*Choose file* also takes the file that [TaskFlow](https://taskflow.pluto-han.workers.dev) saves with *Export workspace JSON*, and *Download for TaskFlow* saves one that TaskFlow imports.

| TaskFlow | koppter |
| --- | --- |
| Folder in a folder | [Project](format.md) with levels, such as `+Work>Report` |
| Description | Note |
| Priority high, medium, low | Priority A, B, C; on the way to TaskFlow, every lower priority is low |
| Estimate, start, due | `dur:`, `t:`, `due:` with `dueby:` |
| Time in the calendar | `at:`, if it is on the day on which the task is due or the task has no due date |
| Order of two tasks | `id:` and `p:` |
| Dropped, paused | `#dropped` on a completed task, `#paused` |

The begin of a due period, a time in the calendar on another day, and the icons and colors of folders are lost on the way to koppter.
Contexts, hashtags and other tags stay in the title of the task in TaskFlow.

## Settings

The settings after the installation, with the board columns by filter and the public SSH key for the git repository.

![Settings dialog](screenshots/settings.png)

## Running from the source

In a clone of the repository, `just run-loop` runs the desktop application from the checkout and keeps it current; it needs [just](https://just.systems), and `just loop` does the same.
It pulls, builds the application and starts it.
With [jbang](https://www.jbang.dev/) installed, it first shows the entries of the changelog that are new since the last start, with [changelog-news](https://github.com/koppor/changelog-news); *Cancel* there does not start the application.
On the first run, jbang asks whether to trust the source of changelog-news; without that trust, the application starts without the news.
The application then looks every half hour whether the repository has newer commits and, if so, shows *Restart to update* in its top bar.
A click ends it with the exit code 55, on which the loop pulls, builds and starts it again; closing the window ends the loop.
Without just, `scripts/run-loop.sh` or `scripts\run-loop.cmd` does the same.

On NixOS, `nix-shell` in the clone provides the JDK, just, jbang, and the libraries that the application needs to draw its window.
With [direnv](https://direnv.net), `direnv allow` enters that shell automatically.
