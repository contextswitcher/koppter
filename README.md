# koppter

![Logo of koppter: a K as the cabin of a helicopter](docs/logo.svg)

koppter manages tasks in a plain text file with one task per line and plans them into the free times of the week.
It is an application for Android and for Windows, Linux and macOS desktops.

```text
(A) Call the dentist @phone +Health due:2026-11-20
```

This line is a task of priority A with the context *phone*, the project *Health* and a due date.
The notation is the [todo.txt format](https://github.com/todotxt/todo.txt): the file is read and changed with any text editor, and other tools for the format work on the same file.

The **[documentation](https://contextswitcher.github.io/koppter/)** describes how to use the application.
The [latest release](https://github.com/contextswitcher/koppter/releases/latest) carries the files to [install](https://contextswitcher.github.io/koppter/installing/).

## Goals

* The `todo.txt` file is the only data store, and it stays a file that other todo.txt tools can read and write.
* One code base for phone and desktop: Kotlin Multiplatform with Compose Multiplatform ([decision 0001](docs/decisions/0001-kotlin-multiplatform-with-compose-multiplatform.md)).
* Synchronization through git, with one commit per added and per completed task.
  The dates a task was added and completed are then read from the history instead of being written into the file.
* Synchronization through a local folder and through OneDrive.
* A task list that shows projects, contexts, hashtags, due date and priority as labels at the right of each task, divided into groups by one of them if wanted.
* An edit dialog that separates the description from the metadata and shows the resulting todo.txt line.
* A filter panel for completion state, text, priorities, projects, contexts and hashtags.
* A Kanban board.
* Support for the [extensions](https://contextswitcher.github.io/koppter/format/#extensions-of-the-todotxt-format) `note`, `top` and `ice_recur`, for the `rec:` and `t:` tags, and for hashtags.

## Screens

### [Task list](https://contextswitcher.github.io/koppter/#overview)

![Task list with the filter panel on the left](docs/screenshots/list.png)

### [Filter by projects and contexts](https://contextswitcher.github.io/koppter/#overview)

![Task list filtered by two projects and a context](docs/screenshots/filter.png)

### [Board](https://contextswitcher.github.io/koppter/views/#board) by priority, by project, or by filter

![Board by priority with a task being dragged to another column](docs/screenshots/board-priority.png)

![Board with the columns Now, Waiting, This week and Important](docs/screenshots/board-filter.png)

### [Overview of the contexts](https://contextswitcher.github.io/koppter/views/#overview-of-the-contexts)

![Overview with one tile per context](docs/screenshots/overview.png)

### [Planning](https://contextswitcher.github.io/koppter/planning/) with time maps and barriers

![Plan dialog with time maps and barriers](docs/screenshots/plan.png)

![Time map painted green, yellow and red](docs/screenshots/time-map.png)

### [Agenda and week](https://contextswitcher.github.io/koppter/planning/#agenda-and-week)

![Agenda with the blocks of the next days](docs/screenshots/agenda.png)

![Plan of a week as a calendar](docs/screenshots/week.png)

### [Family calendar](https://contextswitcher.github.io/koppter/family-calendar/)

![Family view with the calendar of the day in a column per member, and the tasks of the members beside it](docs/screenshots/family.png)

### [Edit dialog](https://contextswitcher.github.io/koppter/#overview)

![Edit dialog of a task](docs/screenshots/edit.png)

### [On a phone](https://contextswitcher.github.io/koppter/android/)

![Task list in a narrow window](docs/screenshots/narrow.png)

### [Dark colors](https://contextswitcher.github.io/koppter/#overview)

![Task list in the dark variant of Nord](docs/screenshots/nord-dark.png)

## Building

Requirements: a JDK that starts Gradle (17 or newer) and the Android SDK (`ANDROID_HOME`, or `sdk.dir` in `local.properties`).
The build itself runs on JDK 25 and compiles for it.
The Gradle wrapper downloads everything else, including that JDK and the Android platform the build needs.

```shell
./gradlew build traceRequirements
```

`build` compiles and runs the unit tests and the user interface tests.
`traceRequirements` checks that every requirement and decision is covered ([OpenFastTrace](https://github.com/itsallcode/openfasttrace)); the report is written to `build/reports/tracing.txt`.

## Running

```shell
./gradlew :app:run
```

starts the desktop application.
It reads the file that is set in the settings, which may also be given as the address of a git repository, see [Files](https://contextswitcher.github.io/koppter/files/).
Without one, it reads `todo.txt` in the home directory if that file exists, and otherwise `todo.txt` in its data directory: `%APPDATA%\koppter` on Windows, `~/.local/share/koppter` on Linux ([decision 0025](docs/decisions/0025-locations-on-the-desktop-from-appdirs.md)).
The directory `logs` in the data directory holds the log of the application, with what failed, such as a synchronization, and the messages of the git library: `koppter-0.log` and following, the highest number being the newest, at most three files of one megabyte.
On Android, the log is in `Android/data/io.github.koppor.koppter/files/logs` of the shared storage, which a computer connected by USB shows, and warnings and errors go to logcat as well.
*Share log* in the settings passes the end of the newest log file as text to another application, such as a mail program.
A log can name the address of the git repository: look at it before passing it on.

```shell
just run-loop
```

runs the desktop application from the checkout and keeps it current; it needs [just](https://just.systems), and `just loop` does the same.
It pulls, builds the application and starts it.
The application then looks every half hour whether the repository has newer commits and, if so, shows *Restart to update* in its top bar.
A click ends it with the exit code 55, on which the loop pulls, builds and starts it again; closing the window ends the loop.
Without just, `scripts/run-loop.sh` or `scripts\run-loop.cmd` does the same.

```shell
./gradlew :android:assembleDebug
```

builds the Android application as `android/build/outputs/apk/debug/android-debug.apk`.
`./gradlew :wear:assembleDebug` builds the watch application as `wear/build/outputs/apk/debug/wear-debug.apk`; the two talk to each other only if both are debug builds of the same computer or both come from a release, as they need the same signature.
The workflows build the release variant, signed with a key that is a secret of the repository ([decision 0010](docs/decisions/0010-signing-key-as-repository-secret.md)): the build workflow publishes it as the artifact `koppter-android`, together with the watch application, and the daily release workflow attaches both to the release.

## Project documents

| Document | Content |
| --- | --- |
| [CHANGELOG.md](CHANGELOG.md) | User-visible changes, [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) format, [CalVer](https://calver.org/) releases |
| [docs/organizing.md](docs/organizing.md) | A way to organize many tasks with contexts, projects, dates and the plan |
| [docs/related-work.md](docs/related-work.md) | The idea koppter started from, its roadmap, and the comparison with other applications for tasks and for planning, [SkedPal](docs/related-work.md#skedpal) feature by feature |
| [docs/marketing](docs/marketing/README.md) | How koppter is presented to people who do not know it yet, and the [homepage](docs/marketing/index.html) |
| [docs/requirements](docs/requirements/README.md) | Features, requirements and design, traced to code |
| [docs/decisions](docs/decisions/README.md) | Architectural decisions as [MADR](https://adr.github.io/madr/) |
| [CLAUDE.md](CLAUDE.md) | Conventions for development sessions with Claude Code |

## Related work

These projects served as models; [docs/related-work.md](docs/related-work.md) compares koppter with further applications.

* [todo.txt-cli](https://github.com/todotxt/todo.txt-cli) — `todo.sh`, the command line of the format.
  Its [add-on directory](https://github.com/todotxt/todo.txt-cli/wiki/Todo.sh-Add-on-Directory) is the source of `note`, `top` and `ice_recur` and lists more that this application does not cover, such as [gimme](https://github.com/todotxt/todo.txt-cli/wiki/Todo.sh-Add-on-Directory#gimme-select-a-task-at-random-based-on-criteria), which selects a task at random.
* [Sleek](https://github.com/ransome1/sleek) — desktop todo.txt manager; model for the label style and the edit dialog.
* [mindstream](https://github.com/xuhcc/mindstream) — model for the label placement in the list.
* [Web Todo.txt](https://github.com/EpocDotFr/webtodotxt) — model for the filter panel.
* [Simpletask](https://github.com/cdelahousse/simpletask-android) — Android todo.txt app with file-based synchronization.
* [topydo](https://github.com/topydo/topydo) — model for the Kanban columns.
* [tuxedo](https://github.com/webstonehq/tuxedo) — todo.txt manager for the terminal; source of the colors Muted Slate, Dawn and Matrix.

## License

[MIT](LICENSE)
