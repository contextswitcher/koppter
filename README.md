# koppter

![Logo of koppter: a K as the cabin of a helicopter](docs/logo.svg)

koppter is a to-do list for your phone and your computer.
It fits your tasks into the free times of your week, around your appointments, so that you see what to do next.
It needs no account: your tasks stay in a file of your own.
It runs on Android, Windows, Linux and macOS, and in the [browser](https://contextswitcher.github.io/koppter/app/).

Behind the scenes, that file is plain text with one task per line, such as:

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

### [Task list](https://contextswitcher.github.io/koppter/#task-list)

![Task list with the filter panel on the left](docs/screenshots/list.png)

### [Agenda](https://contextswitcher.github.io/koppter/planning/#agenda-and-week)

![Agenda with the blocks of the next days](docs/screenshots/agenda.png)

### [Health of the contexts](https://contextswitcher.github.io/koppter/overview/)

![Overview with one tile per context and a dot that tells how it is doing](docs/screenshots/overview.png)

### [Family calendar](https://contextswitcher.github.io/koppter/family-calendar/)

![Family view with the calendar of the day in a column per member, and the tasks of the members beside it](docs/screenshots/family.png)

### [On a phone](https://contextswitcher.github.io/koppter/android/)

![Task list in a narrow window](docs/screenshots/narrow.png)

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
./gradlew :app:run                 # desktop application
just run-loop                      # desktop application that updates itself from git
./gradlew :app:wasmJsBrowserDevelopmentRun   # web version, in the browser
./gradlew :android:assembleDebug   # android/build/outputs/apk/debug/android-debug.apk
./gradlew :wear:assembleDebug      # wear/build/outputs/apk/debug/wear-debug.apk
```

The phone and the watch talk to each other only if both are debug builds of the same computer or both come from a release.
[Files](https://contextswitcher.github.io/koppter/files/#file-location-on-the-desktop) describes the file location and the log; [Installing](https://contextswitcher.github.io/koppter/installing/#running-from-the-source) describes `just run-loop`.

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

## Inspirations

These projects served as models; [docs/related-work.md](docs/related-work.md) compares koppter with further applications.

* [todo.txt-cli](https://github.com/todotxt/todo.txt-cli): `todo.sh`, the command line of the format.
  Its [add-on directory](https://github.com/todotxt/todo.txt-cli/wiki/Todo.sh-Add-on-Directory) is the source of `note`, `top` and `ice_recur` and lists more that this application does not cover, such as [gimme](https://github.com/todotxt/todo.txt-cli/wiki/Todo.sh-Add-on-Directory#gimme-select-a-task-at-random-based-on-criteria), which selects a task at random.
* [Sleek](https://github.com/ransome1/sleek): desktop todo.txt manager; model for the label style and the edit dialog.
* [mindstream](https://github.com/xuhcc/mindstream): model for the label placement in the list.
* [Web Todo.txt](https://github.com/EpocDotFr/webtodotxt): model for the filter panel.
* [Simpletask](https://github.com/cdelahousse/simpletask-android): Android todo.txt app with file-based synchronization.
* [topydo](https://github.com/topydo/topydo): model for the Kanban columns.
* [tuxedo](https://github.com/webstonehq/tuxedo): todo.txt manager for the terminal; source of the colors Muted Slate, Dawn and Matrix.

## License

[MIT](LICENSE)
