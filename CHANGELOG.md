# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Calendar Versioning](https://calver.org/) with the scheme `YYYY-0M-0D`.

## [2026-12-31]

### Fixed

- On Android, changes are saved to the git repository and synchronized again after the system stopped koppter in the middle of a commit. Before, each change and each synchronization failed with "Exception caught during execution of add command".

## [2026-12-30]

### Added

- The board shows the tasks as an Eisenhower matrix with the four quadrants *Urgent and important*, *Important*, *Urgent* and *Neither*. The priorities A and B are important, a due date or deadline within three days is urgent, and dragging a task to another quadrant changes its priority or due date.
- koppter works with the calendars of a CalDAV server such as Nextcloud, Radicale, Fastmail or iCloud, on the desktop and on Android: the events of the chosen calendars are busy times and appear in *Today* and *Week*, and one calendar can take the plan. The account is entered in *Settings → Integrations*.

## [2026-12-29]

### Added

- *Edit…* in the context menu of a task opens its edit dialog, as a click on the task does.
- koppter runs in the browser at <https://contextswitcher.github.io/koppter/app/>, without an installation. The browser keeps the tasks; *Choose file* in the settings takes in a `todo.txt` file, a ZIP archive of it with its notes and the other files next to it, or an export of the web application TaskFlow; three buttons download the same.
- The settings offer the colors of the web application TaskFlow, light or dark.

### Changed

- The entry of the context menu of a task that opens the calendar of the due date is now called *Edit date…*.

### Fixed

- A date in words, such as `tomorrow`, replaces the default due date of a new task. Before, the words disappeared and the default stayed.

## [2026-12-28]

### Added

- The addresses, the paths and the tags `ol:`, `onenote:`, `cs:` and `tex:` in the line at the end of the edit dialog are links: a click with the mouse opens them, such as an item in Outlook or a page in OneNote.

## [2026-12-27]

### Added

- *Copy link* in the context menu of a task copies a link `koppter://task?text=…` that opens the task, for example to tell Claude which task gets a note.

### Fixed

- The Android application looks for a newer release whenever it comes to the foreground, and again after five minutes when GitHub was not reached. Before, *Update* could stay away for days when the application was kept in the background.

## [2026-12-26]

### Fixed

- The filter panel no longer opens by itself when a wide window is made narrow, and the mouse still works when a window with an open filter panel is made wide.

## [2026-12-24]

### Added

- The calendar and the context menu of the start date have the button *Use due date*, as the calendar of the deadline does.
- The calendars of the start date and the deadline show the due date with a ring in another color than that of today.

### Changed

- The buttons *1 week before due* and *3 days before due* of the start date are now called *1 week before* and *3 days before*, so that all three fit in one row on a phone.

### Fixed

- `just run-loop` no longer hangs at the start of the build when a network drive is unreachable, and no Gradle daemon stays in memory while koppter runs.

## [2026-12-23]

### Changed

- The plan dialog still shows the tasks that do not fit before their barrier when it is opened again, until koppter is closed. They stand above the settings under *Not planned*, with a text that says why and what helps, and a click on one opens the task.

## [2026-12-22]

### Added

- *Create* right of the field *ContextSwitcher task* in the edit dialog asks for a category, creates the task there and saves the task with its `cs:` tag. The links to OneNote and the web move to the task of ContextSwitcher; the link to an item of Outlook is copied, as koppter needs it to complete the item.
- The edit dialog lists the links of the note below it, where a click opens them.

### Changed

- A task is highlighted while its menu is open, so that it shows which task the menu belongs to; the menu of a selected task keeps the selection, and a click with the right mouse button on another task ends it.

### Fixed

- The title of a link is that of the page that a redirect leads to, no longer *301 Moved Permanently*, where a site redirects from `http` to `https`. Calendars follow such redirects as well.
- Links of AnchorHub (`anchor://`), ContextSwitcher (`contextswitcher://`) and OneNote (`onenote:`) in a note or a description can be clicked. A link of AnchorHub shows its title, such as the subject of a mail, instead of its long address.

## [2026-12-21]

### Added

- After a task is ticked off, a message at the bottom offers *Undo* for ten seconds; it also removes the next occurrence of a recurring task again.
- *Add title to link* left of *Delete* in the edit dialog replaces a bare address in the description by a link with the title of its page before the task is saved, and says why if a page gives none.
- The overview has a page of its own on the documentation website, *Health of the contexts*, which also tells how it suits recurring chores, and a section on the homepage.

### Changed

- In the overview, the bar of a recurring task without start and creation date covers one interval of its `rec:` tag instead of two weeks, so that a weekly chore starts with an empty bar.

## [2026-12-20]

### Added

- A recurring task with the tag `except:` leaves out the days of the periods that the key `periods` of `koppter.yml` names, such as `"lecture-free": "2026-12-24..2027-01-06 2027-01-16.."`; a period without end ends the series.
- In the list, a drag with Shift held selects the tasks from the first to the last one passed, and a Shift click extends the selection; the menu of the right mouse button on a selected task then moves the due date of all selected tasks, or removes it, in one change.
- The settings and the check `jbang lint@contextswitcher/koppter` point out a share action whose priority does not stand at the start, such as `{} (B)`, where it becomes text of the task.
- In the dialog of a task, a project that is added marks the contexts that its other tasks carry most often, at most three, also where *Projects of contexts* names none for it.

### Changed

- *Show tasks before their start date* in the filter panel says how many tasks it would add, for example *(+1)*, so that a filter for a project whose tasks all start later no longer shows an empty list without a reason.
- A search text no longer shows the tasks before their start date in the list and the inbox by itself; the option of the filter panel decides, and the line below the search field names them, for example *0 shown here, 1 before its start date, 1 match in the file*.

### Fixed

- A share action that consists of a priority only, such as `(B)`, gives the task that priority instead of adding it to the text.
- The note of a task no longer opens over the menu of the right mouse button.

## [2026-12-19]

### Added

- *Alarm on Android* below *Fixed time* in the edit dialog lets a task ring like an alarm clock on Android, with *Snooze*, whatever its priority; it writes the tag `alarm:on`.

### Fixed

- `jbang lint@contextswitcher/koppter` compiles again: it stopped with an error since koppter reads `koppter.yml` with a YAML library.

## [2026-12-17]

### Added

- The end of a filtered list, and the list, the board and the overview where no task matches the filter, offer *Clear filter* and, in a narrow window, *Edit filter*.

### Changed

- The button *Clear all* of the filter panel is named *Clear filter*.

## [2026-12-14]

### Added

- A recurring task with the tag `exp:` that is still open after its last day moves on to its next occurrence.

### Changed

- The list without groups shows the tasks due today in a group *Due today* between *Overdue* and *Due within 3 days*.

### Fixed

- A task with `exp:` and `rec:` no longer loses its later occurrences when its last day has passed.

## [2026-12-11]

### Changed

- *Today* and *Agenda* list the tasks without a block that are due today before the overdue ones.

## [2026-12-10]

### Added

- A link `koppter://task?url=…` opens the task whose line or note holds the address; AnchorHub offers it in its browser popup for the page that is open.
- The limits of planning also count per month and per quarter: `max 10h/month`, `min 40h/quarter`.
- When the synchronization cannot merge the changes of a device, it pushes them to a branch `koppter-<device>` of the repository, and deletes that branch after it was merged.
- On NixOS, `nix-shell` provides what is needed to run the desktop application from the source.

### Changed

- The switches of *Today*, *List*, *Agenda*, *Week* and *Board* show the number of their tasks, as that of the inbox does.
- The fields of the dialog *Plan* have headings, and an empty field shows an example.
- In the filter panel, text typed into the field *Search…* of the projects, the contexts or the hashtags narrows all three kinds at once, as in the dialog of a task; the button *Search there too* is gone.

### Fixed

- The window with the news of the changelog that `just run-loop` opens has the icon of koppter.
- The synchronization no longer fails permanently with *Push rejected twice* after the application was stopped in the middle of a change or a synchronization.

## [2026-12-08]

### Added

- A project named in the settings (links, contexts or LaTeX file) is offered for completion before any task carries it, so that it can be created there.

### Changed

- Divided by due date, the list and *Today* show the tasks due today above the overdue ones, so that many overdue tasks no longer push them out of view; the board keeps the order of the days.
- `koppter.yml` keeps the contexts of projects under the key `context-projects`, each context with a list of its projects and without the signs `@` and `+`; *Projects of contexts* in the settings takes one context per line as `@context = +project +project`.

### Deprecated

- The key `project-contexts` of `koppter.yml` is still read; saving the contexts of projects replaces it by `context-projects`.

## [2026-12-07]

### Added

- *Zoom in* and *Zoom out* zoom the calendars of *Today* and *Week* in and out, so that the text of short blocks becomes readable on a phone.
- A scrolled day of a calendar names the number of entries above and below the part in view, such as *1 hidden ↑*; a tap scrolls to the nearest one.

## [2026-12-06]

### Added

- `just run-loop` shows the entries of the changelog that are new since the last start before it starts koppter, if jbang is installed.

### Changed

- On the documentation website, *Getting Things Done* and *Organizing many tasks* stand under *Guide* instead of a tab of their own, and the footer links the listing of koppter on [AlternativeTo](https://alternativeto.net/software/koppter/).

### Fixed

- koppter starts again on Android; version 2026-12-04 stopped right away while loading the task templates.

## [2026-12-04] - 2026-12-04

### Added

- The documentation is a website at <https://contextswitcher.github.io/koppter/>; the README shows the screens and links there.
- In `task-templates.md`, `{due}` stands for the chosen due date and `{today}` for today, moved by weeks or days as in `{today+1w}` or `{due-2d}`; the example has a task that starts and is due on the chosen day.
- On Android, the notification of a block that rings like an alarm clock has *Snooze*: a menu that rings it again in 15 minutes, 30 minutes or an hour, postpones the task, or dismisses the notification.
- The path of a folder or file in a task or a note, such as `C:\Users\me\Projects` or `/home/me/projects`, is a link that opens it in the file manager on the desktop.

### Changed

- In the list without groups, the open tasks that are not due within three days stand below *Later* instead of *Next*, which read as sooner than *Due within 3 days*.
- On a phone, *Week* opens with today in view instead of Monday, and shows the week and the place where it was left when the user comes back from another view.
- `templates.txt` is now `task-templates.md`, so that an editor shows it as Markdown; an existing file has to be renamed by hand.

## [2026-12-03]

### Added

- On Android, the start of a planned block of a task with the priority A rings like an alarm clock, on time and also during Do Not Disturb, until the notification is looked at; `alarm: priorities:` in `koppter.yml` sets other priorities, or none with an empty value.

### Fixed

- Sharing text to koppter on Android adds the task again instead of crashing the share.
- A deleted task no longer appears again for a moment on Android when the document provider still returns the old file.

## [2026-12-02]

### Added

- The settings offer the priority scale -2, -1, 0, 1, 2, 3, 5, 8, 13, 21, 34 next to the Fibonacci steps.
- A task shared to koppter on Android has the priority D; a share action that starts with a priority, such as `(B) {}`, gives that one.
- The accounts of Outlook are kept in `koppter.yml` for each computer by its name, so that the computers at the office and at home each plan with their own Outlook; the settings of a computer count until they are saved there once more.
- Each computer copies the appointments of Outlook into `calendar-outlook-<computer>.txt`, so that the copies of the office and of home do not replace each other; a computer with Outlook plans around the copies of the others as well.
- `koppter.yml` gives the items of the To-Do list of Outlook a context per computer (`outlook-context`), and writes only the blocks of tasks with the listed contexts, or contexts below them, to the Outlook of a computer (`outlook-plan-contexts`).
- The plan dialog says whether the appointments of Outlook count as busy, and on a phone without the copied appointments, which computers read Outlook and which setting copies them.

### Changed

- Completed tasks are moved to `done.txt` after a week instead of after the month that follows their own; `archive: days:` in `koppter.yml` sets another number of days.

### Fixed

- A change of the filter, such as clearing it, shows the list from its top instead of somewhere in its middle.

## [2026-11-30]

### Added

- A link shared to koppter on Android without a title gets the title of its page, as the edit dialog does it; a title that the sharing application sends for the preview of the share sheet is taken as well.
- A list without groups shows the open tasks due within three days in a group *Due within 3 days* between *Overdue* and *Next*, whatever their priority.
- A task whose due date is at most three days away, or has passed, has a red border, the stronger the nearer the date is, so that a task of a low priority is not overlooked.
- The menu of a completed task, opened by a right click or a long press, has *Archive to done.txt*, which moves the task to `done.txt` at once instead of at the start of the month after next. The heading of a group whose tasks are all completed, such as *Done*, opens a menu that archives all of them.
- The menu of the due date, opened by a click on its label, has *Edit…*, which opens the calendar of the dialog of a task to set any other day.
- *Today* and *Agenda* mark a block of the plan whose task was completed, edited or deleted after planning with *changed since planning*, and a line above the days counts these blocks and offers *Plan again*.

### Changed

- The plan of a device that belongs to a member of a family, as chosen under *This device belongs to* in the settings, leaves out the tasks that are those of other members alone. That choice stands above the calendars of the members, with a shorter text.
- In the dialog of a task, text typed into the field of projects, contexts or hashtags finds the known names of all three kinds, so that a name of the other kind is in view before a new one is created; the chip of a new name stays in the list that was typed into.

### Fixed

- In the calendar of *Today*, the line of the current minute ran over the text of a block, which looked struck through. It now runs behind the blocks, with a dot at its start in front of them.

## [2026-11-29]

### Added

- *Skip this time* in the menu of a recurring task leaves out this occurrence without completing it, so that it earns no stars: a task with `rec:` is replaced by its next occurrence, a task of `ice_recur.txt` is removed until the schedule adds it again.
- The tag `tt:` takes the way there and the way back each, such as `tt:1h30m/0` for the first of two tasks at one place and `tt:0/1h30m` for the last.
- A task with `at:end`, such as `Prepare the next day at:end dur:15m`, takes the end of the green times of its time map on its day, before a meeting that takes the end of the day; the other tasks are planned around it, so that a full day moves them into the yellow times and not that task. If the green times leave no room for it, it takes the end of the yellow times, and then of the red ones.
- On Android, the repository of a shared list has an SSH key of its own, which a button below its address in the settings copies; for a repository of GitHub, GitLab or Codeberg, the button opens the page that adds it as a deploy key. GitHub accepts a deploy key for one repository only, so the key of the device, registered for the repository of the tasks, did not open a second one: the clone failed with *Repository not found*. A clone or a check of a shared list that fails now asks whether that key is registered.
- In the dialog of a task, text typed into the field of projects, contexts or hashtags shows the new name as the last chip after the found ones; Enter or a click adds it, and text that differs from a known name only in case adds the known one. Shift+Tab from the field moves through these chips from the right.
- The dialog of a task marks the offered projects that belong to a context of the task in the color of a context, and the contexts of its projects that it lacks in the color of a project, as *Contexts of projects* in the settings states them. A list that would hide a marked name behind *More…* starts open.

### Changed

- The search fields are as high as the field that adds a project in the dialog of a task.
- On a phone, the search button has the accent color while a filter narrows the list.
- A task with a note has the label *Note* instead of the name of the file of the note. A tap or a click on it, or on the progress of the checklist, shows the note with links that can be followed and a checklist that can be ticked off, which a phone could not reach before.
- A long press on a task opens its menu in the list and on the board as well, once the finger is lifted; a finger that moves instead drags the task.
- *Focus in Outlook* and the click on the label *Outlook* are offered only where Outlook can be reached, not on Android.
- *More…* in the dialog of a task shows the other projects, contexts and hashtags wrapped below each other instead of in one row that scrolls sideways.
- The menu of an event or an Outlook appointment in the calendar opens where it was clicked, not below the whole entry.

### Fixed

- On the desktop, koppter could stop reacting to every click and key after a dialog closed: the dialog stayed as an invisible layer over the window. Dialogs now appear and close without fading.
- One notch of the mouse wheel moves a wheel of the dialogs for a duration and a recurrence by one value; before, it only moved the wheel a little and let it snap back.

## [2026-11-28]

### Added

- On Android, the dialog *From a template* without `templates.txt` has *Add example*, which writes the file with two templates and lists them at once.
- A task with the contexts of several members of a family, such as `Tidy the hallway @Anna @Ben`, stands with each of them in the family view, with *With* and the others below its text, and is done for all when one ticks it off. It is kept as one line in the `todo.txt` of the family instead of in the list of the first member, and its stars go to the member in whose column it is ticked off, whom the tag `doneby:` names.
- Resting the mouse on a task with a note shows the note rendered below the mouse, with links that can be followed and a checklist that can be ticked off.

### Changed

- The button of the templates shows an icon, a plus on a stack of pages, in place of the text *++*.

### Fixed

- A long press on a task in *Today* opens the menu of its due date on a touch screen.
- In *Today*, the cards of the tasks end at the same edge, whatever the length of their block, after *spent* was pressed, and for a task without a block.

## [2026-11-27]

### Changed

- The settings take the height of the window, so that the dialog keeps its size when another tab is shown.

## [2026-11-26]

### Added

- A click on an event of a calendar with busy times in *Week* and *Today* opens a menu that puts the event, for a repeating one all its occurrences, on the sideline or takes it off; the choice is kept in `calendar-sideline.txt` next to todo.txt.
- The menus of the events of the calendars and of the appointments of Outlook have *Sideline everything titled "…"*, which adds the title to the words of *Sideline* in the plan dialog, and for an entry that a word sidelines, an item that removes that word.
- The menu of an appointment of Outlook opens on a click with the right mouse button as well.
- On the desktop, the dialog *From a template* without `templates.txt` has *Create templates.txt and edit it*, which writes the file with the rules and two examples and opens it in the editor of the system; with git, a change of the templates is committed at the next synchronization.
- A task whose note has a checklist shows its progress, such as `checklist: 1/3`, on its card in place of the name of the note.
- Templates of tasks: the button *++* beside *+* adds all tasks of a template from `templates.txt` next to todo.txt, with one due date and time. The file is Markdown that markdownlint passes: a title `# Templates`, each section `## name` a template, its list items the tasks, and the lines indented below a task its note, such as a checklist; `---` may separate two templates.
- The edit dialog shows the items `- [ ]` of a note as a checklist below the description, where an item is ticked off with a click.

### Changed

- The dialogs with Cancel and Save in their headings have one width and stand at the top of the window, so that their buttons are at the same place in each; the settings are no longer as wide as the window.
- The buttons that close the settings, the plan dialog, the editor of a time map, the editor of the schedule and the list of the applications, where it is now called *Close*, stand in their headings, as in the edit dialog, and stay in view while the content scrolls.

### Fixed

- Grouped by due date, completed tasks no longer stand under *Overdue* but in a group *Done* at the end.
- Grouped by due date, the group up to the Sunday after next is titled *Next week* instead of *Next weekend*.
- Clearing the search text after *Show all* returns the list to the open tasks instead of keeping the completed ones.
- In the edit dialog, *Less* stands after the expanded names of projects, contexts and hashtags instead of between them.

## [2026-11-25]

### Added

- On a phone, *Today* shows the day as a calendar by the switch *Tasks* | *Calendar*.
- The menu *Calendars* of *Week* and *Today* has the switch *Planned tasks*, so that the calendars show the appointments alone.
- Links `koppter://…` open the application on Linux and macOS as well: on Linux, the installed application registers them for the user at its start; on macOS, the package declares them.
- The settings of Outlook have the field *Further accounts with busy times*: the main calendars of these accounts count as busy when planning and are shown in Today and Week, and the plan is not written to them.
- *Copy the appointments for the devices without Outlook* in the Outlook settings of the desktop writes the times and subjects of the busy appointments of Outlook next to todo.txt when planning; a device without Outlook, such as a phone, shows them read-only in *Week* and *Today* and plans around them.
- In *Calendars with busy times* of the plan dialog, a `#` at the start of a line or after a blank starts a comment, such as `# calendar of Alina` above or after an address.
- On Windows with AnchorHub, a page of OneNote that a task refers to with `onenote:` shows a link back to the task, which opens the task in koppter: the links follow at each synchronization, and those of completed tasks are struck through.
- The tag `exp:` states the last day of a task: an open task is removed from the todo.txt file the day after, and until then it is planned and shown as due on that day, unless it has a due date of its own.
- *Week* and *Today* show the events of the calendars with busy times; *Calendars* in *Week* hides a calendar in the views, while planning still keeps its times free.

### Changed

- The tasks in *Today* stand in the order of their blocks without the times, which the calendar beside them shows.
- *Cancel* and *Save* of the edit dialog stand in its heading and stay in view while the fields scroll; *Delete* stands at the end of the fields.
- The calendar of a date field in the edit dialog names the field and, for the start date and the deadline, the due date; without a date it opens on the month of the due date.
- The notification of a block on Android offers *Start*, *Postpone* and *Not today* in place of *Done*, which was easy to tap by mistake: *Postpone* plans the task again after the end of the block with the new tag `after:`, which holds a time of its threshold date before which the task is not planned, *Not today* sets the threshold date of the task to tomorrow and plans again.
- A TODO of a LaTeX document, and a task that refers to one, can no longer be ticked off: the icon of a document stands in the place of its checkbox, and a tap on it says that the TODO is done when it is removed from the document.
- In Today, the handle between the agenda and the calendar shows a line and has more room on both sides, and the calendar can be dragged wider: the agenda keeps 400 dp instead of 600 dp.
- Entries of a day in *Week* and *Today* that take the same time stand side by side.

### Fixed

- The switches *Open* and *Done* of the filter panel stay in view below the criteria, which scroll, instead of lying below the end of a window of common height.
- The inbox shows the label *Outlook* at an item of Outlook, which opens the item in Outlook as it does in the list.

## [2026-11-24]

### Added

- Completing a task that has a block today plans again, so that the freed time goes to the tasks that are due without a block today.
- *Restart to update* on the desktop shows the number of changes that the update brings and, when clicked, first shows *What's new*: the entries of this changelog that the update brings, with *Restart* and *Later*.
- In the editor of a time map, the mouse over a painted block shows its day and its begin and end time, such as *Sat 09:00-11:00*.
- The button *+1h spent* of a block in Today explains in a tooltip that it adds the length of the block to the time spent on the task.
- A link to a page of OneNote, as *Copy Link to Page* copies it, is kept as the tag `onenote:` and shown as a label with the name of the page, which opens the page; the address for the browser that OneNote copies with it is dropped.

### Changed

- The default share action *reading* adds `@research>reading` instead of `+research @reading`: research is the area, as context, and reading the context below it.

### Fixed

- With a filter, the calendars of Today and Week keep the blocks of the tasks that do not match it, in gray, instead of dropping them while the appointments of Outlook stay.
- Painting in the editor of a time map no longer makes the dialog jump: the field of the definition and the line below it keep their height.
- *Save* in the editor of a time map writes the time map at once, so that it is kept when the plan dialog is closed without planning.
- An AnchorHub that is too old for the calendar of Outlook or for the sideline is reported as such, instead of as JSON input that ended early or as a pipe that has been ended.

## [2026-11-23]

### Added

- A task that is saved in the edit dialog with an address of the web shows the title of the page instead of the address, once the page is read; the file keeps it as the Markdown link `[title](address)`, and the address appears when the pointer of the mouse rests on the title.
- When the search text finds tasks that the current view does not show, a line below the search field says so, for example *2 matches in the file, 0 shown here*, and its button *Show in List* shows all of them in the list.
- The field *Start date* in the edit dialog takes a distance before the due date, such as `7d` or `1w`, and shows the other form below it; its calendar and its context menu offer *1 week before due* and *3 days before due*. The file gets the date, and a recurrence keeps the distance.
- The context menu of the field *Deadline* in the edit dialog offers *in 2 weeks*, *in 4 weeks*, *in 8 weeks* and the ends of the three quarters after the next one, such as *Q2 2027*.
- *Busy times from the plan* in the settings names the member of a family whose plan the device keeps. The device writes the times of the plan as blocks named `Busy` into the `calendar.txt` of the list of the member, where the family view of every device shows them; a task of the list of the member is named, and what the other tasks are stays on that device.
- A calendar of a member of a family can be marked in the settings so that the family sees what its events are: the family view then shows the events of that calendar with their titles instead of as `Absent`.
- *Times* beside the name of a member in the family view sets the times of the week at which the member does their tasks. The open tasks of the member are planned into these times and stand in the calendar of the member.

### Changed

- In the filter panel, the projects, the contexts and the hashtags each have a field *Search…* at the end of their title that narrows the labels of that kind; it replaces the field *Search labels* at the top of the panel.
- Where the text of such a field also finds labels of another kind, the line below it names them, and its button *Search there too* searches them there as well; the line also says how many labels the search finds.
- The button *Clear all* of the filter panel stands in its heading, so that it is in view without scrolling.
- In the filter panel, a selected label is framed in the accent color, the word *any* follows the title of a criterion without a selection, and the heading *Filter* is bold.
- Projects and contexts without any below them share lines in the filter panel instead of taking one line each.
- On a touch screen, the labels of the filter panel react to a tap in a higher area.
- A handle between the filter panel and the list changes the width of the panel; the width is kept.
- The settings dialog takes the width of the window.
- A selected chip, such as the current view or a choice in the settings, has the accent color, so that it stands out from the others.
- In a wide window, the button for a new task stands at the top right, first among the buttons beside the views, instead of floating above the list.
- In the narrow columns of the family view on a phone, a block names its title first and its start and end on the line below.

## [2026-11-22]

### Added

- Esc cancels dragging a task in the list or a card on the board.
- At the start of a month, the tasks that were completed before the last month are moved from todo.txt to `done.txt` next to it, each with the day on which it was completed. The tasks completed lately stay in todo.txt.
- *Today* offers the switches *by priority*, *by project*, *by context*, *by hashtag* and *by due date* of the list and divides the blocks of the day into groups. The choice applies to the list as well.
- The settings offer the colors Muted Slate, Dawn and Matrix of the task manager tuxedo. Each exists in one variant only, which its name in the settings states, and the choice of light or dark is hidden while one of them is chosen.

### Changed

- The menu of a task opens at the mouse pointer. For a task from Outlook, it offers *Focus in Outlook*.
- On a phone, a block of *Today* and *Agenda* takes one row: its time and buttons stand beside the card. The rows of the switches fade at the edge behind which more switches lie.
- The buttons for a new task and for the search slide away while the list is scrolled down, so that they cover no task, and return when it is scrolled up or at its end.
- The editor of a time map paints half hours instead of quarters of an hour, and a press on the chosen color erases it. A button in the field of its dates picks a date from a calendar and puts it in at the cursor.
- In the dialog of a task, the fields to add a project, a context or a hashtag stand one below the other at the right, and the search fields of *Waits for* and *Before* start at the same place.
- The icon of the button that synchronizes shows whether the file is synchronized, being synchronized or not synchronized; words remain only for a failure, with its cause. The name of the application is no longer broken into two lines on a phone.
- While a synchronization runs, the arrows of the button turn. Its tooltip names the minute of the last synchronization that succeeded.
- The cause of a failed synchronization stands on a line of its own below the views, so that it is not cut on a phone and the buttons stay in their place.
- The line between the overdue tasks and the others in a group of the list has a tooltip that says what it separates.

## [2026-11-21]

### Added

- Each stopped clock of a task adds the time to `timelog.txt` next to todo.txt, such as `2026-11-21 16:50-17:20 Write the report +Work`. *Away*, in the bar of the clock or at the top of *Today*, stops the clock and logs the time away until *Back* or the start of a task.
- On a narrow screen, the filter shows the number of tasks that match its text, and a button *Go to results* closes it.
- On Android, *Offer koppter as the home screen of this device* in the tab *Device* of the settings lets the user choose koppter as the home app, so that a device such as a tablet starts into koppter.
- The Android application from a release on GitHub shows *Update* in the top bar when there is a newer release, and a click downloads and installs it.
- On an Android device whose home screen is koppter, *Apps* next to the settings lists the other applications of the device with their icons, the five most used first, and starts the one that is chosen.
- The view *Family* shows a day with a column per member of a family, each a list: a calendar with the tasks that have a time and with the blocks of the `calendar.txt` of the list, and the tasks of the day to tick off, below the calendar or, in a window that is wider than high, beside it. The view is there once the file has such lists.
- Completing a task gives its member stars: one, or the number of the tag `stars:`, as in `Mow the lawn stars:3`. The family view shows the place and the stars of each member for the day, the week, the month, the quarter or the year.
- *Calendars of the members* in the settings takes the addresses of published calendars of the members of a family. The device writes the times of their events as blocks named `Absent` into the `calendar.txt` of the list of the member, where the family view of every device shows them; what the events are stays on that device.
- For a repository on GitLab or Codeberg, as for one on GitHub, the settings take the address of a page of the repository and turn it into the address for SSH, and a button copies the key of the device and opens the page of the repository that adds it as a deploy key.
- A directory next to a todo.txt file that has a todo.txt file of its own is a list as well, shown with the context named after the directory, such as `@anna` for `anna/todo.txt`. The members of a family keep their lists in one repository that way, which a device clones once.

### Changed

- The dialog of a task offers the three most used projects, contexts and hashtags as chips; the others are behind *More…* in a row that scrolls sideways, and typing into the field searches all of them.
- In a wide window, the bar with the name koppter is gone: synchronization, *Plan*, the scheduled tasks and the settings stand at the end of the row of the views, which leaves the tasks a line more.
- On a phone, the agenda shows the time and the buttons of a block above its card, which takes the whole width.
- On macOS, the title bar of the window follows the light or dark variant of the colors, as on Windows.
- *Cancel* in the dialog of a new task keeps what was entered as a draft, with which the next new task starts; *Discard*, after Esc or the back button, removes it.
- The button for a new task has the size of the search button next to it.
- *Start* beside a task is a play button; the button *Plan* of the top bar is a word instead of the play icon.
- An interval of weeks in `ice_recur.txt`, such as `weekly 2`, counts weeks from Monday to Sunday instead of from Sunday to Saturday: with an interval above one, the Sundays of an entry move by a week.

### Fixed

- The buttons that float at the bottom right no longer cover the evening hours of *Today* and *Week* or the end of *Inbox* and *Overview*.

## [2026-11-20]

### Added

- An application for watches with Wear OS, such as the Galaxy Watch, shows the plan from now on, or the open tasks, and completes a task; the release carries it as `koppter-wear-<date>.apk`.
- The watch application has a tile with the next two tasks.
- On Android, a notification tells that a block of the plan starts; *Done* in it completes the task, and a connected watch shows it with that action.
- The Android widget has a *+* button that opens the dialog for a new task, as does the link `koppter://new`.
- The Android widget is placed at two cells by one and pulled larger for more of the plan.
- The edit dialog has the rows *Waits for* and *Before*: typing part of the description of another task offers it, and *Save* writes the tags `id:` and `p:` into both tasks.
- The fields of the settings that name projects and contexts, such as *Contexts of projects*, offer the projects and contexts of the file while `+` or `@` is typed.

### Changed

- On Android, *Share log* passes the entries of the last hour only, instead of the end of the log whatever its age.
- The labels *Outlook*, *LaTeX* and `cs:`, which open the item in another program, are shown in the color of links instead of that of projects.
- The settings are grouped in tabs: *File*, *Tasks*, *Colors* and, where the platform offers them, *Integrations*.
  The title, the tabs and *Save* stay in view while a tab scrolls.
- The plan dialog lists the time maps instead of showing them as text; *Edit* or a click on a map opens the painter, which now also edits the name and dates of the map, takes a typed definition and deletes the map, and *Add time map* adds one.
- The calendar in which a date of a task is chosen starts its weeks on Monday, as the other views do, instead of on the first day of the locale of the system.

### Fixed

- On Android, text shared to koppter right after its start is committed instead of failing with `NetworkOnMainThreadException`.
- A synchronization no longer fails with *Checkout conflict* when the todo.txt file changes while it fetches.

## [2026-11-19]

### Added

- A task can name its own time map with `map:`, such as `map:Evenings`; the plan takes it before the time map of its context.
- *Week* and *Today* show the appointments of the calendar of Outlook beside the blocks of the plan, in the colors of their categories in Outlook. A click on one opens it in Outlook or puts it on the sideline, as SkedPal does: it stays in the calendar, and tasks are planned into its time. The sideline is the category `Sideline` in Outlook, for a recurring appointment of the whole series.
- *Add holidays* in the plan dialog adds the public holidays of a German state to the first time map, so that no tasks are planned on them.
- On the desktop, *Send the projects and contexts of the filter to ContextSwitcher* in the settings lets koppter and ContextSwitcher share the projects and contexts of their filters: a change in one changes the filter of the other.
- A time map can have its own times on dates, such as `General 2026-12-24..2027-01-06 = 10:00-12:00` for a vacation or `General 2026-12-25 2026-12-26 = none` for holidays; on these dates they replace the times of the map.
- *Start* beside a task of today in the agenda and in *Today* starts a clock on it, written as `started:` into the task; a bar above every view shows the task and the time since its start, and *Stop* adds that time to `spent:`.
- *Today* shows the agenda of today beside the day as a calendar with a line at the current time and the sum of the planned time; Ctrl+7 opens it.
- The settings show the shared lists as rows with their context, *Check* for the connection of a repository and *Remove*; *Add folder* adds a folder on the desktop.
- The `ice_recur.txt` of a shared list schedules tasks into that list.
- *Edit…* in the menu of a project label edits its link, the contexts of its tasks and the main file of a LaTeX document.
- On the desktop, the TODOs of the LaTeX document of a project, from the main file and the files it takes in with `\input` and `\include`, are shown as tasks of the project with the hashtag `#latex`, without writing them to the file.
  `\todo` of `todonotes` and the commands of `fixme`, `zebra`, `snaptodo`, `fixmetodonotes` and `pdfcomment` count.
  Giving a TODO a priority or another change writes it to the file with the tag `tex:`; completing it in koppter hides it; the document is not changed.
- *Add image* attaches several images chosen at once, and on Android several images shared together become one task with all of them in its note.
- When the text of a TODO of a LaTeX document changes a little, its task in the file follows it with the new text and keeps its priority, labels and dates.
- The label *LaTeX* of a task opens its TODO, with the program that *Program that opens a TODO* in the settings names, such as `code --goto {file}:{line}`, or with the program of the system.
- A file in a git repository is synchronized every five minutes as well, so that an application left open receives the changes of other devices before a task is edited there.

### Changed

- The filter applies to *Today*, *Agenda* and *Week* as well: they show the planned blocks and due tasks that match it, and typing a search text there no longer switches to *List*.
- The switches of the views are in the order *Today*, *List*, *Agenda*, *Week*, *Board*, *Inbox*, *Overview*; Ctrl+1 to Ctrl+7 follow that order.
- The calendar of *Today* is 400 dp wide instead of 260 dp, and a handle between the agenda and the calendar changes its width, which is kept.
- On Windows, the title bar of the window follows the light or dark variant of the colors.
- The note of a task that moves between the main list and a shared list moves with its images and is deleted where it was.
- The settings keep the address of a cloned shared list and clone it again when the clone is gone; a list that cannot be read no longer keeps the other tasks from being shown.
- On Android, commits without a configured name are made in the name of the device and with the email address `koppter@android<version>`, such as `koppter@android14`, instead of `koppter` and `koppter@localhost`.

### Fixed

- After an image is attached, the note of the task has the focus with the cursor behind the image, instead of where a tap into the note puts it.
- The agenda lists the due items of the To-Do list of Outlook below today, as the list and the inbox do.

## [2026-11-18]

### Added

- *Sideline* in the plan dialog names words: an event of the calendars with busy times whose title contains one of them, such as a regular appointment of someone else, stays in the calendar, but tasks are planned into its time; a repeating event with all its occurrences.
- *Clone* below *Shared lists* in the settings clones the repository of a shared list, also on Android, and adds its todo.txt file to the shared lists; a clone of another repository of the same name is kept and the new one gets a number.
- *Shared lists* in the settings names further todo.txt files, such as clones of repositories shared with a household or a shared flat. Their tasks are shown with the name of their directory as context, such as `@household`; a task with that context is written into that file together with its note, any other task into the main file.
- The times of a time map can be green, yellow, red or black, as in SkedPal: tasks are planned in green times; yellow and then red times are taken only for a task that would otherwise be done after its due date or not before its barrier; black times are left to the tasks of their own map. *Paint* in the plan dialog paints a time map on the days of a week.
- On Windows with AnchorHub installed, the list shows the open items of the To-Do list of the classic Outlook, flagged mails and tasks of all accounts, without writing them to the file. An item carries the hashtag `#outlook`, and its label *Outlook* opens it in Outlook. Giving an item a context or a project, or another change, writes it to the file with the hashtag and the tag `ol:`; completing it in koppter marks it done in Outlook.
- Planning writes the blocks of the next three weeks into the main calendar of Outlook as private, tentative appointments whose subject ends with `[koppter]`, replaces them with each plan and takes the other appointments of that calendar as busy times; the settings name the account and the weeks. *Remove koppter's blocks from Outlook* in the settings deletes them after a confirmation of their number and leaves every other appointment alone.
- The last line of the settings shows the version and the commit of the build; a long press on it copies the hash of the commit.
- A widget for the Android home screen shows the plan from now on by day, or the open tasks of the list if nothing is planned.
- *Name of the commits* and *Email address of the commits* in the git section of the settings set the committer of the commits of this device; empty, the git configuration applies, and without one `koppter` and `koppter@localhost`, which the fields name.

### Changed

- The tail rotor in the icon shows its crossed blades instead of a single line.
- On a narrow screen, as on a phone, the field for the text of the filter lies in the filter panel; a search button to the left of the button for a new task opens the panel with the field ready for typing.
- A search in the list or the inbox also finds the tasks before their start date.
- The agenda shows tomorrow and the day after it also when nothing is planned on them.
- The switches of the views are in the order *Overview*, *Agenda*, *Week*, *Board*, *List*, *Inbox*; Ctrl+1 to Ctrl+6 follow that order.
- The tasks of a tile of the overview and the tasks of the inbox have a box that completes them.
- Planning moves a task that would be done after its due date before the tasks with a higher priority, the one due first first; the agenda and the week show it at its earlier times. A low priority thus counts until the due date comes close.
- The inbox shows the hashtags of a task next to its text and puts *Give it:* before the contexts to choose from, so that they no longer look like contexts of the task.
- The empty fields *Name of the commits* and *Email address of the commits* in the settings show their default in gray, also while they do not have the focus; their titles stand above them.
- The search fields are lower, and the field that searches labels in the filter panel stands at its top instead of below *Clear all filters*, where it was out of view.
- *Choose file* and *Choose folder* in the settings close the settings and show the tasks of the chosen file, as *Clone* does; what was typed into the settings before is not written.
- `just run-loop` prints `Running koppter...` when it starts the application and `koppter finished` when the loop ends.
- The Windows task manager names the desktop application *koppter* instead of *Tasks in a todo.txt file*.

### Fixed

- The settings keep the address of a cloned repository instead of the location of its clone, and a clone that is gone, as after a new installation, is cloned again at the start; a missing clone or a repository without a todo.txt file is reported instead of showing no tasks.
- The content of the desktop window fills it again after a change of the display scale, such as when a laptop leaves its docking station.

## [2026-11-17]

### Added

- The dialog of a task has a heading, *New task* or *Edit task*, and a handle at its right edge that makes it wider or narrower with the mouse; the width is kept.
- The calendar of the deadline in the dialog of a task has the button *Use due date*.
- *Add image* in the dialog of a task attaches an image to its note, and on Android *Take photo* does so with the camera; the dialog shows the images of the note. The image is scaled down and kept as a file next to the note.
- On Android, an image that another application shares to koppter becomes a task with that image in its note.
- *Contexts of projects* in the settings states the contexts of a project, as `+project = @context`; a project that is added to a task in its dialog brings them along.
- *Rename…* in the menu of a project, a context or a hashtag of the filter panel gives it another name in all tasks and scheduled tasks, in the links and in the contexts of projects.
- *Check connection* in the settings, next to *Choose folder*, tells whether the server of the git repository in the field of the file is reached and lets the device in, without cloning.
- `just run-loop` runs the desktop application from a checkout of the sources; the application then shows *Restart to update* when the repository has newer commits, and a click pulls, builds and starts it again.

### Changed

- The heading of a group of the list, such as *Next (33)*, stays at the top while its tasks are scrolled.
- *Clone* in the settings stands below the address, next to *Check connection*, and no longer takes the place of *Save*; after the clone, the settings close and the tasks of the repository show, and nothing that stood in the settings is written.
- A clone that fails is reported with the cause below the message, and it is recorded in the log, which *Share log* passes on.
- The repository moved to `contextswitcher/koppter`: a file is checked with `jbang lint@contextswitcher/koppter todo.txt`.
- A new task starts with the priority C and the due date of the next weekend; *New task* in the settings states another priority and day, or none.
- The dialog of a task offers all known projects, contexts and hashtags, not only the first eight.
- The search text of the filter stands above the list, in a narrow window as well, where the line that added a task stood; the other criteria stay in the filter panel.
- Ctrl+Shift+A opens the dialog of a new task.

### Removed

- *Copy link* in the menu of a label of the filter panel; the label of a task still offers it.
- The line above the list that added a task as it was typed, with its completion of projects, contexts and hashtags and its names of priorities at the start of a line; a task is added in its dialog, which the button with the plus and Ctrl+N open.

### Fixed

- On Android, a clone over SSH no longer fails for the lack of a home folder of the user, which the SSH library asks for; every attempt ended with "remote hung up unexpectedly".

## [2026-11-16]

### Added

- The filter panel of a narrow window, as on a phone, has a button that closes it.
- The fields of the dialog of a task for the dates, the times and the recurrence show a short help while the pointer rests on them.
- The application starts with the view that was shown last, and with the groups of the list, the columns of the board and the tiles of the overview that were chosen.
- In the dialog of a task, the due time and the fixed time are chosen on a clock face, and the duration, the travel time and the time spent on two wheels for hours and minutes; the fields still take typed text.
- A list without groups tells next to the switches of the groups how it is ordered: by priority, then by due date.
- Ctrl+F goes to the search text of the filter, and the field has a button that empties it.
- In the dialog of a task, the recurrence is chosen on two wheels for the amount and the unit, with the choice whether it counts from the completion or from the due date; the field still takes typed text.
- The filter panel has the field *Search labels*, which narrows the projects, contexts and hashtags that it offers to those that contain the typed text.
- The link to a page that OneNote copies, pasted into the note of a task, becomes a list of the two Markdown links *OneNote Desktop* and *OneNote Web*.
- The menu of the due date and the dialog of a task offer *in three days*.
- A hashtag may start with a currency sign: `#$$$`.
- The description in the dialog of a task reads dates in words, such as `tomorrow` or `by Fri`, as the line above the list does, and marks the words that become dates.
- *Choose folder* in the settings opens the `todo.txt` file of a folder. On Android, such a folder has the notes, the scheduled tasks, the configuration and the plan next to the file, which a single chosen file has not. On the desktop, the file need not exist yet.
- For a repository of GitHub, a button in the settings copies the public SSH key and opens the page of the repository that adds it as a deploy key.
- The settings tell that the files next to the `todo.txt` file belong to it, and on Android that a file chosen with *Choose file* comes without them.

### Changed

- On Android, the back gesture closes the filter panel and returns from another view to the list; from the list, it warns, and a second back leaves the application.
- The week shows all its hours without scrolling, also on a phone that is held upright.
- The heading of a group of a priority shows the colored label of the priority, so that a priority named by a number is not read as a count.
- The dialog of a task is wider, and its description starts with the cursor at the end.
- The switch of the inbox shows the number of its tasks in parentheses: *Inbox (4)*.
- A list without groups has the headings *Overdue*, *Next* and *Done* with the number of their tasks, in place of the line below the overdue tasks.
- The description of a task stands in one line with its labels, at the height of its checkbox, where both fit next to each other.
- The groups by due date are those of the menu of the due date, from *Today* to *In a month*, with *Overdue* before them and *Later* after them; a column of the board sets its day.
- The date of the tag `t:` is called the start date instead of the threshold date: the field of the dialog of a task is *Start date*, and the option of the filter panel *Show tasks before their start date*. The tag stays `t:`.
- The day that the menu of the due date and the dialog of a task called *next week* is called *next weekend*, as it is the Sunday of the next week.
- The dialogs that choose a file come from the library FileKit: on the desktop, they are those of the operating system, and on Linux that of the desktop portal.
- A device without a keyboard has no line for a new task above the list, and the dialog of a new task starts with the cursor in the description.
- A click on the public SSH key in the settings copies it.
- A clone that fails is reported in red, the settings scroll to the message, and on a device with a key of its own it asks whether the key is registered with the server.
- The address of a page of a repository of GitHub that is pasted into the settings becomes the address for SSH of that repository.

### Fixed

- On Windows, *Choose file* in the settings no longer ends with two error messages while the file dialog is open.

## [2026-11-15]

### Added

- A project, a context or a hashtag gets a link in the settings, such as one to the section of a notebook or to a category of ContextSwitcher; the menu of its label offers *Open link*.
- A task states the time that was worked on it in the tag `spent:`, and the plan gives it the rest of its duration; the edit dialog has a field for it, and a block of today in the agenda adds its length with one click.
- The check of a `todo.txt` file warns about a tag behind a `+`, `@` or `#`: `+rec:+1w` is a project, not a recurrence.
- The filter panel hides the tasks of a project, a context or a hashtag: a right click or a long press on its label offers *Hide these tasks*, and the list, the board, the overview and the inbox then leave them out.
- A link such as `koppter://filter?project=papers>survey`, `koppter://filter?context=phone` or `koppter://filter?hashtag=someday` in another program opens the application with these tasks, on Windows and Android; an open window shows them instead of a second one. A right click on the label of a project, a context or a hashtag offers *Copy link*, as does a long press on the label in the filter panel on a touch screen.
- While there is no `ice_recur.txt`, the editor of the scheduled tasks suggests a weekly review on every Friday; saving writes the entry to the file.
- *Only the next action of each project* in the filter panel shows of each project the first task that can be worked on: one that neither has `@waiting` or `#someday` nor a threshold date in the future nor waits for another task. The overview by project names the projects without such a task.
- The tag `deadline:` states the day that others set for a task next to its due date: the task is overdue, and its plan late, only after the deadline, and a task without a due date is due on its deadline. A deadline may state a time, as `deadline:2026-11-30T12:00`, and its offset from UTC, as `deadline:2026-11-30T23:59-12:00`, which is shown as the day and the time of the device.
- `jbang lint@koppor/koppter todo.txt` checks a todo.txt file, and the notes, schedules and configuration next to it, for what the application does not read as it was probably meant; `--output-format` writes the findings for an editor, for GitHub Actions or as a table of comma-separated values.
- The overview shows its tiles by project or by hashtag as well as by context.
- On Android, *Share log* in the settings passes the end of the log as text to another application.
- The Android application writes a log as the desktop application does, to the directory `logs` of the application in the shared storage of the device and to logcat.
- The desktop application writes a log to the directory `logs` of its data directory, at most three files of one megabyte; it holds what failed, such as a synchronization or the writing of the file, and the messages of the git library.
- A click on the project label of a task shows the tasks of that project, as a click on a context label does for its context.
- A project lies below another project, written as `+papers>survey`: the label shows the last level, a filter, a barrier and a limit for `+papers` include the projects below it, and the filter panel shows the projects as a tree.
- The line that adds a task completes a project, a context or a hashtag while it is typed: Tab takes the first known name offered.
- An address of the web in the text of a task is a link that opens in the browser; a long address is cut, and the whole one appears when the pointer of the mouse rests on it.
- The list is divided into groups with headings by priority, project, context, hashtag or due date range, with the switches below the views.
- A click with the right mouse button on a task, or a click on the label of its due date, opens a menu that moves the due date to today, tomorrow, this weekend, next week, in two weeks or in a month, or removes it; the edit dialog offers the same days as chips.

### Changed

- The texts have two sizes instead of nine: one for texts, fields, buttons and titles, and a smaller one for labels and remarks; a title is told apart by its weight.
- The filter of the task list is kept on the device and is there again after a restart; another `todo.txt` file starts without it.
- The time by which a task is due on its due date is written `dueby:14:00`; the former `by:14:00` is not read anymore and has to be renamed in a file that has it.
- The guide to organizing many tasks and the skill for agents describe projects as the outline of areas and outcomes, and contexts as the kinds of work and the places; the guide compares this with areas as contexts, and the skill follows the way that the file uses.
- The edit dialog suggests a known project, context or hashtag by any part of its name, so that `rea` finds `research>reading`.
- The settings open a chosen file and a cloned repository at once and then show the configuration that comes with it, so that it is not overwritten by the one of the file that was open before; the button reads *Clone* while the field holds an address, and *Cancel* returns to the file from before.
- Without columns by filter and share actions of the user, the columns *Today*, *Next*, *Waiting* and *Someday*, which are lists of Getting Things Done, and the share actions *inbox*, which takes the shared text as it is, and *reading*, which adds `+research @reading`, are in effect, and the settings show them; an emptied field means none.
- The settings tell below the field for the file what holds for a file in a git repository.
- Synchronization through git merges `ice_recur.txt` line by line as it does `todo.txt`, and of two plans made on two devices it takes the one made last, instead of stopping at a conflict.
- The views are one row of switches of which one is always selected, the list among them, and they stand above the field that adds a task.
- *Top* is the option *Only the first 10 tasks* of the filter panel, and *Clear all filters* turns it off.
- *Plan* is a button of the top bar, and the buttons of the top bar show what they do while the pointer rests on them.
- The projects, contexts and hashtags of a task have the same colors in the edit dialog as in the list.
- Overdue tasks stand first in the list whatever their priority is, above a line that separates them from the other tasks, and they are planned first.

### Fixed

- Open tasks with the same text, such as two occurrences of a recurring task, have their own times and their own state in the plan: the plan names them with their due date, or with a number.
- The desktop application no longer starts with warnings of Java about the loading of native libraries.
- The desktop application no longer starts with a complaint of SLF4J, and warnings of the git library appear on the console.
- An order of the tasks changed on one device is no longer lost in the synchronization through git when another device changed another file meanwhile.

## [2026-11-14]

### Added

- The field for the file in the settings takes the address of a git repository, also on the desktop: the application clones it into its data directory and uses its `todo.txt` file.
- Examples in the empty fields for board columns, names of priorities and share actions in the settings.
- Packages of the desktop application for Linux (deb), Windows (msi) and macOS (dmg) with the release of a day.

### Changed

- Colors chosen in the settings apply at once.
- Without a file in the settings and without `todo.txt` in the home directory, the desktop application keeps `todo.txt` in its data directory.

- Texts are a tenth smaller, and a field keeps its height when its first character is typed.
- The filter panel has the heading *Filter*, and its text field shows *Search text* instead of the label *Text*.
- The week stretches over the height of the window.

## [2026-11-13]

### Added

- Names for priorities, such as 1, 2, 3, 5 and 8 instead of A to E: the settings take them or fill in a scale at a click, the application shows and offers them, filters accept them, and the file keeps the letters.
- Source of each extension of the todo.txt format in the README.
- Comparison with other applications for tasks in plain text files in `docs/related-work.md`, starting with Beorg.
- Order by hand: a task is dragged to its place in the list or in its column of the board, or moved one step with the arrows at its right; among tasks of the same priority and due date this orders the lines in the file, and next to a task of another priority the task takes that priority.
- Labels of the plan dialog that say that its fields are optional, in a smaller size, and the times and the barrier that hold without an entry.
- Dates in words in the line typed above the list, such as `tomorrow`, `next week`, `by Wed` or `tomorrow 3pm`: the application shows and writes the tags they stand for.

## [2026-11-12]

### Added

- Desktop application that shows the tasks of a todo.txt file with projects, contexts, tags and priority as labels at the top right of each task.
- Adding a task by typing a line in todo.txt syntax.
- Edit dialog with the description separate from the metadata and a preview of the resulting todo.txt line.
- Filter panel for completion state, text, priorities, projects, contexts and threshold date; priorities, projects and contexts are selected as the labels that the tasks carry, and the completion state with the switches *Open* and *Done*.
- Setting for the location of the todo.txt file and for writing creation and completion dates, which are not written by default.
- Android application with the same screens; the todo.txt file is kept in the storage of the application or chosen with the document picker of the system.
- Button in the settings that opens the file dialog of the platform to choose the todo.txt file.
- Synchronization through git for a todo.txt file that lies in a git repository: one commit per added, completed, reopened, edited and deleted task, merge of remote changes without conflicts, and push.
- The Android application built by the continuous integration is signed with a fixed key, so that a newer build installs over an older one.
- On Android, the settings show the public SSH key of the device and clone a git repository whose todo.txt file is then used.
- Synchronization status and a button to synchronize in the top bar.
- The edit dialog shows when a task was added and completed, derived from the git history.
- Completing a task with a recurrence tag (`rec:`, such as `rec:2w`, `rec:m` or `rec:+1y`) adds its next occurrence.
- Notes for tasks, kept as Markdown files in the directory `notes` next to the todo.txt file and named by the tag `note:`.
- Tasks scheduled in `ice_recur.txt` next to the todo.txt file are added on their days; days on which the application was not open are caught up.
- Editor for the schedule of `ice_recur.txt`, which shows for each entry the next day on which it adds its task and marks lines that are not understood.
- Colors of the palettes Nord and Everforest, each light and dark; the settings choose the palette and whether the application follows the system.
- The tag `cs:` names a task of ContextSwitcher; its label switches to that task, a pasted link of ContextSwitcher becomes the tag, and the edit dialog has a field for it.
- Application icon, a K as the cabin of a helicopter in the colors of Nord, for the window on the desktop and the launcher on Android.
- *Top* switch that restricts the list to the first tasks; their number is a setting.
- Hashtags (`#tag`) as a third kind of label next to projects and contexts: shown on the task, offered in the filter panel, the edit dialog and the filters of board columns.
- Contexts below contexts, written as `@research>reading`: the label shows the last level, a click on it shows the tasks of the context, and a filter for a context includes the contexts below it.
- The tag `dur:` holds the time a task is expected to take, such as `dur:1h30m`; the edit dialog has a field for it.
- On Android, text shared from another application becomes a task without a dialog; share actions in the settings state the context, dates and duration it gets, and each action is a target of its own in the share sheet.
- Overview with one tile per context that tells whether tasks of the context are overdue or due today; a click on a tile lists the tasks of the context by urgency, each with a bar that fills up to its due date.
- Planning: *Plan* gives each open task the earliest free times of its time map and writes the plan to `calendar.txt` and, with tentative events, to `calendar.ics`; time maps may be restricted to other time maps and are given to contexts, a barrier keeps tasks from being planned behind the end of the quarter or another date, and a calendar icon on each task tells whether its plan meets its due date.
- Limits for planning per project or context: a budget per day and per week (`max 5h/week`), a minimum per week that is planned first (`min 1h/week`), and the shortest part a task is cut into (`block 2h`, an hour by default).
- Planning gives a task that waits for others its times after them; the tags `id:` and `p:` of topydo state the dependencies.
- Planning leaves out a task whose threshold date lies behind its barrier, instead of listing it as not fitting.
- Guide on organizing many tasks in `docs/organizing.md`.
- Skill `koppter-tasks` for agents that add tasks to the todo.txt file, with guidance on recurring tasks.
- A planned block starts on a quarter of an hour after an event of a calendar.
- Planning leaves out the times of the events of calendars that are named by the address of their iCalendar file, as Outlook and Google Calendar publish it.
- *Agenda* shows the planned blocks of today and the six days after it with the tasks that are due but not planned for today, and *Week* shows the plan of a week as a calendar.
- A task states the time that the way to it takes with the tag `tt:30m`; planning keeps that time free before and after the task.
- The line that the edit dialog shows can be edited as text; the fields follow what is typed.
- A task states the time of its due date by which it has to be done with the tag `by:14:00`; the task list orders by it, and the state of the plan tells whether the task is done by then.
- A task states the time of the day at which it takes place with the tag `at:12:00`; planning gives it that time, also on the later days of an entry of `ice_recur.txt`, and plans the other tasks around it.
- *Inbox* lists the tasks without context; a click on a context gives it to the task.
- Keyboard shortcuts: Ctrl+N for a new task, Ctrl+Enter to save the edit dialog, Ctrl+1 to Ctrl+6 for the views, Ctrl+Shift+A for the line that adds a task, Ctrl+E for a search through all tasks, Ctrl+Shift+F for the text of the filter, and Ctrl+Shift+L for the plan dialog.
- A dialog with changes asks before Esc, a click beside it or the back button closes it, and offers to return to it.
- In the inbox, typing narrows the contexts and Enter gives the first one to the marked task, or the typed text as a new context.
- Board view with one column per priority, project, context, hashtag or due date range.
- Board columns defined by filter expressions in the syntax of topydo, such as `Today = due:<=today -@waiting`; they are entered in the settings and kept in `koppter.yml` next to the todo.txt file.
- On the board, dragging a task to another column changes its priority, project, context or due date accordingly; for a column defined by a filter, the task is changed as little as possible so that it matches the filter.
- Changes that other programs make to the todo.txt file are picked up while the application runs.
- The release of a day on GitHub carries the signed Android application as an APK file.
- Project infrastructure: Gradle build with a Kotlin Multiplatform `core` module, requirements tracing, decision records and continuous integration.

[2026-12-31]: https://github.com/contextswitcher/koppter/compare/v2026-12-30...v2026-12-31
[2026-12-30]: https://github.com/contextswitcher/koppter/compare/v2026-12-29...v2026-12-30
[2026-12-29]: https://github.com/contextswitcher/koppter/compare/v2026-12-28...v2026-12-29
[2026-12-28]: https://github.com/contextswitcher/koppter/compare/v2026-12-27...v2026-12-28
[2026-12-27]: https://github.com/contextswitcher/koppter/compare/v2026-12-26...v2026-12-27
[2026-12-26]: https://github.com/contextswitcher/koppter/compare/v2026-12-24...v2026-12-26
[2026-12-24]: https://github.com/contextswitcher/koppter/compare/v2026-12-23...v2026-12-24
[2026-12-23]: https://github.com/contextswitcher/koppter/compare/v2026-12-22...v2026-12-23
[2026-12-22]: https://github.com/contextswitcher/koppter/compare/v2026-12-21...v2026-12-22
[2026-12-21]: https://github.com/contextswitcher/koppter/compare/v2026-12-20...v2026-12-21
[2026-12-20]: https://github.com/contextswitcher/koppter/compare/v2026-12-19...v2026-12-20
[2026-12-19]: https://github.com/contextswitcher/koppter/compare/v2026-12-17...v2026-12-19
[2026-12-17]: https://github.com/contextswitcher/koppter/compare/v2026-12-14...v2026-12-17
[2026-12-14]: https://github.com/contextswitcher/koppter/compare/v2026-12-11...v2026-12-14
[2026-12-11]: https://github.com/contextswitcher/koppter/compare/v2026-12-10...v2026-12-11
[2026-12-10]: https://github.com/contextswitcher/koppter/compare/v2026-12-08...v2026-12-10
[2026-12-08]: https://github.com/contextswitcher/koppter/compare/v2026-12-07...v2026-12-08
[2026-12-07]: https://github.com/contextswitcher/koppter/compare/v2026-12-06...v2026-12-07
[2026-12-06]: https://github.com/contextswitcher/koppter/compare/v2026-12-04...v2026-12-06
[2026-12-04]: https://github.com/contextswitcher/koppter/compare/v2026-12-03...v2026-12-04
[2026-12-03]: https://github.com/contextswitcher/koppter/compare/v2026-12-02...v2026-12-03
[2026-12-02]: https://github.com/contextswitcher/koppter/compare/v2026-11-30...v2026-12-02
[2026-11-30]: https://github.com/contextswitcher/koppter/compare/v2026-11-29...v2026-11-30
[2026-11-29]: https://github.com/contextswitcher/koppter/compare/v2026-11-28...v2026-11-29
[2026-11-28]: https://github.com/contextswitcher/koppter/compare/v2026-11-27...v2026-11-28
[2026-11-27]: https://github.com/contextswitcher/koppter/compare/v2026-11-26...v2026-11-27
[2026-11-26]: https://github.com/contextswitcher/koppter/compare/v2026-11-25...v2026-11-26
[2026-11-25]: https://github.com/contextswitcher/koppter/compare/v2026-11-24...v2026-11-25
[2026-11-24]: https://github.com/contextswitcher/koppter/compare/v2026-11-23...v2026-11-24
[2026-11-23]: https://github.com/contextswitcher/koppter/compare/v2026-11-22...v2026-11-23
[2026-11-22]: https://github.com/contextswitcher/koppter/compare/v2026-11-21...v2026-11-22
[2026-11-21]: https://github.com/contextswitcher/koppter/compare/v2026-11-20...v2026-11-21
[2026-11-20]: https://github.com/contextswitcher/koppter/compare/v2026-11-19...v2026-11-20
[2026-11-19]: https://github.com/contextswitcher/koppter/compare/v2026-11-18...v2026-11-19
[2026-11-18]: https://github.com/contextswitcher/koppter/compare/v2026-11-17...v2026-11-18
[2026-11-17]: https://github.com/contextswitcher/koppter/compare/v2026-11-16...v2026-11-17
[2026-11-16]: https://github.com/contextswitcher/koppter/compare/v2026-11-15...v2026-11-16
[2026-11-15]: https://github.com/contextswitcher/koppter/compare/v2026-11-14...v2026-11-15
[2026-11-14]: https://github.com/contextswitcher/koppter/compare/v2026-11-13...v2026-11-14
[2026-11-13]: https://github.com/contextswitcher/koppter/compare/v2026-11-12...v2026-11-13
[2026-11-12]: https://github.com/contextswitcher/koppter/releases/tag/v2026-11-12
