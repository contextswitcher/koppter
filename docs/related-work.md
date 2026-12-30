# Related work

This document states the idea koppter started from and compares koppter with other applications: those that manage tasks in plain text files, and those that plan tasks into a calendar.
It is filled one application at a time.
The applications that served as models for parts of koppter are listed in the [README](https://github.com/contextswitcher/koppter/blob/main/README.md#inspirations).

## Idea and roadmap

Many applications bring tasks and a calendar together, and [Mitra](https://github.com/a11delavar/mitra), a calendar for events and tasks to host oneself, shows that the interest continues.
[SkedPal](https://www.skedpal.com/) has a data model and a planning algorithm that work well, but what it plans is hard to follow: the tool just does it, and the data lie in its own store.
The [todo.txt format](https://github.com/todotxt/todo.txt), in turn, is a text file that a person reads and that a language model handles well, and its tools do not plan.
The idea of koppter is to bring the two together: tasks in todo.txt, planned into the free times of a calendar, with a plan that is a text file as well.

The roadmap that followed from the idea, with its state:

| Step | State |
| --- | --- |
| 1. Survey of the planning applications, as a table of features by tools | Begun: [SkedPal](#skedpal) feature by feature; [Planning applications](#planning-applications) lists the other tools, and [organizing.md](organizing.md#coming-from-skedpal) maps the terms of SkedPal |
| 2. Survey of the todo.txt format: its variants and its tools | Begun: the [README](https://github.com/contextswitcher/koppter/blob/main/README.md#inspirations), the comparisons below and [Applications still to compare](#applications-still-to-compare) |
| 3. What the todo.txt format offers for the features of step 1 | Done feature by feature, in the context of each [decision](decisions/README.md) on a tag; not as one table |
| 4. Extensions of the format where needed | Done as tags and as files next to the `todo.txt` file; see [Extensions of the todo.txt format](format.md#extensions-of-the-todotxt-format) |
| 5. Planning with calendars | Done; see [Planning](planning.md) and [Calendars](planning.md#calendars) |
| 6. Optional: import of existing tasks | Tasks of Outlook only; see [Tasks of Outlook](outlook.md#tasks) |
| 7. Evaluation: the table of step 1 with a column for koppter | Begun: the tables of [SkedPal](#skedpal) have that column, and [What koppter lacks](#what-koppter-lacks) follows from them |

## SkedPal

[SkedPal](https://www.skedpal.com/) is the application whose planning koppter started from.
The comparison follows its [product pages](https://www.skedpal.com/) and its [knowledge base](https://docs.skedpal.com) of November 2026: the column for SkedPal states what these pages say, and *not documented* marks what they do not mention.
The answers to the questions on the product pages are left out, as these pages show them only in a browser.
[organizing.md](organizing.md#coming-from-skedpal) maps the terms of SkedPal to those of koppter.

### Data and platforms

| Aspect | SkedPal, according to its pages | koppter |
| --- | --- | --- |
| Platforms | A web application, in which the planning is done; applications for Android and iOS; the Status Tracker as a desktop application for Windows, macOS and Linux | Android, Wear OS, and Windows, Linux and macOS desktops, the phone and the desktop with all views; no iOS and no web application |
| Price | A subscription in the plans Core and Pro, about 10 and 15 US dollars a month when billed by the year; 14 days of trial | Free and open source |
| Data | The store of the service, behind an account | The `todo.txt` file and the files next to it |
| Export | None yet: the titles of the tasks are copied and pasted elsewhere | The files are the export |
| Work without a connection | Not documented | Yes |
| Synchronization | Through the service | git, a folder of the device, or a storage service through the platform |

### Tasks

| Aspect | SkedPal, according to its pages | koppter |
| --- | --- | --- |
| Outline | Lines over any number of levels: a line with lines below it is a project, and its plan, time map, zone and priority hold for them | No task below a task; projects and contexts have levels, and the time map, limit and barrier of one hold for those below it; the note of a task holds a checklist |
| Order within a project | In parallel, in sequence, or one task at a time | The order of the list; a task waits for another one through `id:` and `p:`, which are set task by task |
| Capture | *Quick Add* from every view; a mail to the address of the account; a list pasted with its indentation; Zapier; speech on a phone | The line and the dialog that add a task; on Android, sharing with [share actions](android.md#sharing-to-koppter-on-android) and the widget; the link `koppter://new`; any program that writes the file; no address for mails and no speech |
| Inbox | A line of the outline that takes what is captured | The open tasks without context |
| Dates in words | Phrases in the title of a task, such as `next week` or `by Wed`; no recurrence | The same phrases, see [Dates in words](format.md#dates-in-words); no recurrence either |
| Properties from a tag | A smart tag gives a task its duration, time maps, plan, zone and priority | A context gives its time map, limits and barrier; a project brings its contexts; a new task and a shared one start with set values; no label gives a duration |
| Notes | Formatted text with images and a checklist; files as attachments | One Markdown file per task, with a checklist and images; no other attachments |
| Templates | A branch of the outline that is duplicated | `task-templates.md`: the tasks of a template are added with one due date |
| Favorites | Lines marked with a star, listed in the left pane | None; a link `koppter://filter?…` in another program opens a project or a context |
| Search | The titles; a search by many criteria, such as the state of the plan, the time map and the dates, which is kept as a filter with a name | The text of the lines; the filter panel; filter expressions for the columns of the board; the last filter is kept, and none has a name |
| Several tasks at once | Marked together, then given properties, moved, copied or duplicated | None |
| Keyboard | Keys complete, delete, move and indent a line and open its details | Keys open the views, the search, the plan dialog and the dialog of a new task, and give contexts in the inbox; none acts on a task of the list |
| Completed tasks | Archived after seven days; brought back per project | In the file for a week, or the days set in `koppter.yml`, then in `done.txt`, which the application does not show |

### Planning

| Aspect | SkedPal, according to its pages | koppter |
| --- | --- | --- |
| Start of planning | *Update Schedule*; in the plan Pro, by itself a few seconds after a change of today | *Plan*; by itself when a task with a block of today is completed, and when a block is postponed on Android |
| How far ahead | A window of days: 21 in the plan Core, 60 in Pro | Up to the barrier: the week, the month, the quarter, which is the default, the year or a date, set in general, per project and per context |
| Order | The relative priority, set on a board with up to nine columns; a task whose time frame ends soon comes before a flexible one of a higher priority | Priority, then due date, then the order in the file; a task that would be done after its due date is moved before the higher priorities |
| Time frame of a task | A plan with a start, an end or both, or a flexible one; several plans for one task, such as 20 hours in each of two months | `t:` and `due:`, with `after:` and `dueby:` for the times on these days; one of each per task |
| Deadline | A date for reference next to the plan, which planning does not read | `deadline:` next to `due:`: the days between them are a buffer, and a plan that ends in it is marked yellow |
| Fixed time | A plan with a time, such as `tomorrow 3pm` | `at:` |
| Duration | Per task; a project shows the sum of its tasks | `dur:`, half an hour without it; `spent:` leaves the rest to plan; no sums |
| Time maps | Times of the week in green, yellow, red and black; changed for single weeks; repeated every one, two or three weeks; several for one task | The same four kinds of times; other times on given dates; a map restricted to another one; one map per task, its own (`map:`) or that of its context; no weeks that alternate |
| Preferred times of one task | Painted for the task on the calendar | None beside `map:` |
| Time map from a calendar | An event titled `[morning]` adds its time to that time map; a whole calendar serves as a time map | None |
| Holidays | A calendar of holidays, which a time map follows or ignores | *Add holidays* writes the public holidays of a German state as dates of the first time map |
| Shortest part of a task | Minimum block length | Limit `block` |
| Buffer | A share of the duration or a fixed time after each task; 5 to 120 minutes before and after each appointment of a calendar | None: a task follows the one before it without a gap, and after an event it starts on a quarter of an hour; `tt:` keeps the way to and from a task free |
| Budget | At most so many hours a day or a week for a zone or a line, and for the tasks without zone | Limit `max` for a project, a context or all tasks |
| Minimum | None as a rule: the knowledge base names the highest priority and bundles with times of their own | Limit `min`, per week |
| Short tasks | Bundled into one block, which lists them | Every task has a block of its own |
| Dependencies | Before or after another task; right before, right after or during an event of a calendar, with a gap | `id:` and `p:` between tasks; none to an event |
| On hold | A switch at the task, which also stops what depends on it | A threshold date `t:`; `@waiting` marks a task for the lists and does not keep it out of the plan |
| Recurrence | Daily, weekly, monthly, yearly, or after completion; so many times a week or a month on any day; an end after a number of times or on a date; paused or skipped for a time | `rec:` after completion; `ice_recur.txt` by the calendar, with a start and an end; no number of times a week on days that the plan chooses; a schedule pauses while its line is a comment |
| What does not fit | *Suggestions* propose a later time frame, and *triage* orders the tasks that compete; if wanted, a missed time frame is moved by itself, and time maps, budgets, the block length and buffers give way | The yellow and red times of the time maps give way; the tasks that do not fit before their barrier are listed, and the icon of such a task is red; no proposal, and no date is moved |
| Why a task has no time | The icon of the plan names the reason | Not told per task |
| Moving a block by hand | Dragged in the calendar, which pins it | Not in the calendar: `at:` with a due date fixes the time |
| State of the plan | An icon per task: green, yellow or red by the slack before the end of its time frame | An icon per task: green, yellow or red by the end of the plan against the due date and the deadline |
| The plan as data | In the store of the service | `calendar.txt`, one line per day, and in a git repository one commit per plan |

### Calendar

| Aspect | SkedPal, according to its pages | koppter |
| --- | --- | --- |
| Calendars read | Accounts of Google, Office 365 and iCloud; subscribed calendars are not supported | Calendars published as iCalendar files, by their address; the calendars of a CalDAV server; on Windows, the main calendar of the classic Outlook |
| Plan written | Into a calendar named SkedPal of the account, or into a chosen one; with or without titles, as free or busy | `calendar.ics` for import; on Windows, into the calendar of Outlook as private and tentative appointments; into a calendar of a CalDAV server |
| Events left out of the busy times | *Sideline* per event; free events and those of whole days | The sideline per event, per word of the title, or as a category in Outlook; free, canceled and whole-day events |
| Events | Created in the application; added to the outline as a task | Not created: a task with `at:` has its time; an event is not coupled to a task |
| Views | Day, week, month and a number of days; views kept under a name; colors by task, by zone, or by slack | *Today*, *Week*, *Agenda* for seven days and *Family*; no month; appointments of Outlook in the colors of their categories |
| Lists of the days | *Today* and *Next 7 Days*, with defer and skip | *Today* and *Agenda*; the menu of the due date moves a task; *Postpone* and *Not today* in the notification on Android |

### Through the day

| Aspect | SkedPal, according to its pages | koppter |
| --- | --- | --- |
| Clock | The Status Tracker starts, stops, defers and skips tasks; a small window that stays on top, the menu bar or the taskbar; on iOS, the lock screen | *Start* and *Stop* at a task of today, *Away*, and a bar above every view; no window of its own and no entry in a menu bar |
| Time spent | Tracked per task, with the past activities on the calendar | `spent:` per task, and `timelog.txt` with a line per stretch of work |
| Hours per area | The board shows the hours scheduled and completed per zone | *Today* sums the planned time of the day; no sum per project or context |
| Notifications | On desktop and phone, in the plan Pro | On Android and on a connected watch, when a block starts; none on the desktop |
| Widget and watch | Not documented | A widget on Android; an application and a tile for Wear OS |

### Other programs and other people

| Aspect | SkedPal, according to its pages | koppter |
| --- | --- | --- |
| Other task managers | Asana in both directions, for the tasks assigned to the user; Zapier | The To-Do list of the classic Outlook on Windows, with its flagged mails; other todo.txt tools work on the same file |
| Links | A link to a line and to a filter | Links `koppter://` to a filter and to a new task; tags that lead to a task of ContextSwitcher, an item of Outlook and a page of OneNote |
| Assistants | *Skyler*, the assistant of the service, which adds a task by speech | A [skill](skills.md) that tells an agent how to write tasks into the file, and a [check of the file](files.md#checking-a-file) on the command line |
| Several people | Each for themselves; shared work is planned in Asana | Shared lists as repositories; the [family view](family-calendar.md) with a column, tasks and stars per member |

### What koppter lacks

What SkedPal has and koppter does not, in the order of its use to someone who plans with koppter already:

1. A buffer after a task, and before and after an appointment.
2. A proposal for a task that does not fit, and the reason why a task has no time.
3. Tasks below a task, and a project whose tasks follow each other without `id:` and `p:` set by hand.
4. A block that is moved by hand in the calendar and stays there.
5. A recurrence of so many times a week, on days that the plan chooses.
6. A plan that follows every change by itself.
7. Notifications on the desktop, and a small window that shows the running task.
8. The plan in a calendar of Google or iCloud, and their accounts in place of published addresses.
9. Short tasks bundled into one block.
10. The hours planned and spent per project or context.
11. Applications for iOS and for the web.
12. Changes to several tasks at once, keys that act on a task, and filters with a name, which the comparison with [tuxedo](#tuxedo) names as well.
13. A mail that becomes a task.
14. A calendar of a month.

None of these is planned yet.

What koppter has and the pages of SkedPal do not mention: data in text files that other tools read, work without a connection, the history of the tasks and of the plan in git, a travel time, a buffer between the due date and the deadline, a minimum per week, the tasks of Outlook, a widget and a watch, and the family view.

## Beorg

Beorg is a task manager for iOS that keeps its data in plain text files.
The comparison follows the review [Beorg may well be the best free iOS plain text task manager](https://ellanew.com/2025/07/21/ptpl-166-beorg-best-free-ios-plain-text-task-manager) by Ellane W of July 2025: the column for Beorg states what the review says, and Beorg itself has not been tried for this document.

| Aspect | Beorg, according to the review | koppter |
| --- | --- | --- |
| Platforms | iOS; the same files on a Mac with EasyOrg or Emacs | Android, Windows and Linux; no iOS |
| Price | Free; extensions are paid | Free and open source |
| Data | Plain text files of Org mode, which comes from Emacs | One plain text file in the todo.txt format, next to it files for notes, schedules and the plan |
| Work without a connection | Yes | Yes |
| Synchronization of the files | Not covered by the review | git, a folder of the device, or a storage service such as OneDrive through the platform |
| Agenda | Agenda view for scheduled and repeating tasks | *Agenda* and *Week* show the plan, which is computed from the durations of the tasks, the time maps and the fixed times |
| Repeating tasks | Yes | `rec:` after completion, `ice_recur.txt` by the calendar |
| Overdue tasks | Appear on the following day | Stay in the list and are marked; the overview shows the contexts that have overdue tasks |
| Calendar | Tasks are synchronized to Apple Calendar and Reminders; tasks created in Reminders are shown and cannot be edited | Reads calendars published as iCalendar files and plans around their events; writes the plan to `calendar.ics` for import; writes nothing into a calendar |
| Alerts | Alerts of the system through Reminders | None |
| Widgets | Several widgets, each with its own search | None |
| Subtasks | Any number | None; a task can wait for other tasks (`id:`, `p:`), and contexts have levels |
| Notes | Any number of notes per task | One note file per task (`note:`) |
| Attachments | None; links to files | None |
| Filtering | Less than the Tasks plugin of Obsidian offers: no complex boolean logic, date queries and tag combinations | Filter panel for priorities, projects, contexts and hashtags; board columns by filter expressions with dates and negation |
| Planning of the day | Not covered by the review | *Plan* gives each task times according to its duration, time map, limits and dependencies |
| Collaboration | None | None; the git repository serves the devices of one person |

What the review counts as the strength of Beorg, tasks in the calendar of the system with its alerts, and widgets, is what koppter does not have.
koppter in turn plans the tasks into the free times of the day, which the review does not report for Beorg.

## tuxedo

[tuxedo](https://github.com/webstonehq/tuxedo) is a task manager for the terminal that reads and writes a todo.txt file.
It is written in Rust and is operated with the keys of the editor Vim.
The comparison follows its README of November 2026: the column for tuxedo states what the README says, and tuxedo itself has not been tried for this document.

| Aspect | tuxedo, according to its README | koppter |
| --- | --- | --- |
| Platforms | A terminal on Linux, macOS and Windows | Android, Wear OS, and Windows and Linux desktops; no terminal |
| Operation | The keyboard alone: `j` and `k` move the marked task, `x` completes it, `dd` deletes it, `p` changes its priority; the keys are set in a file | Mouse and touch; keys open the views, the search and the dialog of a new task, and none acts on a task of the list |
| Command line | The commands of the todo.txt command line, such as `add`, `do`, `pri` and `list`, with the output as JSON if wanted | The check of a file only |
| Completed tasks | *Archive* moves them to `done.txt`; a view shows that file by the day of completion, puts a task back and deletes one | Stay in the `todo.txt` file, below *Done*; those completed more than a week ago are moved to `done.txt` once a day, and the application does not show that file |
| Undo | 50 steps | The completion of a task, for ten seconds; in a git repository, the history holds each change |
| Several tasks at once | A visual mode marks tasks, which are then completed, deleted or copied together | None |
| Copying | The line of a task, or its text without metadata, to the clipboard | The link to a label; the line is selected by hand in the edit dialog |
| Search | A text, with a range of due dates such as `due:+1w`; a search is saved under a name and chosen again | A text, and a panel for priorities, projects, contexts and hashtags; filter expressions with dates and negation define the board columns; the last filter is kept, and none has a name |
| Order | By priority, by due date or as in the file | By priority, then due date, then as in the file; a task is moved by dragging |
| Groups | By range of the due date | By priority, project, context, hashtag or range of the due date |
| Recurring tasks | `rec:` after completion or strictly by the due date, with business days | The same `rec:`, and `ice_recur.txt` by the calendar |
| Start date | `t:` | `t:` |
| Dates in words | Dates, recurrence, the start before the due date, priority, project and context | Dates and times; no recurrence |
| Notes | `note:` names a file in a directory of notes, which the editor of the user opens | `note:` names a file in `notes` next to the `todo.txt` file, which the edit dialog edits |
| Tags that are not shown | A setting lists the tags to leave out of the rows | None |
| Appearance | Five themes and those of files of the user; three densities; line numbers | The palettes Nord and Everforest, the colors of TaskFlow and three of the themes of tuxedo |
| Capture on a phone | A page that the phone opens from a QR code writes to `inbox.txt`, which is merged into the `todo.txt` file | The Android application, to which other applications share a text |
| Synchronization | None; left to other tools | git, a folder of the device, or a storage service through the platform |
| Changes by other programs | Read within a quarter of a second | Read within two seconds |
| Board, plan, agenda, overview, dependencies, hashtags, levels of projects and contexts | None | Yes |

What koppter does not have and tuxedo has is, in the order of its use to someone who has koppter already: work on the list with the keyboard alone, undo of every change, a view of the archived tasks, changes to several tasks at once, searches with a name, the commands of the todo.txt command line, and recurrence in words.
None of these is planned yet.

An interface for the terminal is not planned either.
`TodoController` needs only the runtime of Compose, so that a library such as [Mosaic](https://github.com/JakeWharton/mosaic), which is Compose for the terminal, could show its state; the list, the filter, the inbox and the agenda fit a terminal, the board and the editor of time maps do not.
Against it stand a second interface to keep in step and the start of a Java virtual machine, which takes about a second.
Keys that act on a marked task of the list, and undo of every change, would give the desktop application most of what tuxedo offers at the keyboard.

## Super Productivity

[Super Productivity](https://github.com/super-productivity/super-productivity) is a task manager, time tracker and planner of the day under the MIT license, for the desktop, the phones and the browser.
Its data lie in its own store, not in a text file, and it plans the tasks of a day into the free time around fixed events, in a simpler way than koppter.
The comparison follows its README and the pages of its documentation in the repository of December 2026: the column for Super Productivity states what these pages say, and Super Productivity itself has not been tried for this document.

| Aspect | Super Productivity, according to its pages | koppter |
| --- | --- | --- |
| Platforms | Linux, macOS, Windows, Android, iOS and the browser | Android, Wear OS, and Windows, Linux and macOS desktops, and the browser without synchronization; no iOS |
| Price | Free and open source | Free and open source |
| Data | The store of the application on the device; an export and the automatic backups are files of JSON that restore the whole state | The `todo.txt` file and the files next to it |
| Synchronization | SuperSync, its own service, which can be hosted, Dropbox, WebDAV, Nextcloud, OneDrive (experimental) or a local file (deprecated); changes of two devices are merged field by field, else the newer one wins | git, a folder of the device, or a storage service through the platform; lines are merged three ways |
| Capture | The line that adds a task, with `#tag`, `+project`, an estimate such as `1h`, `@` for a date or a recurrence, `!` for a deadline and `p1` to `p3`; links `superproductivity://`; a share extension | The line and the dialog that add a task, with the notation of todo.txt and dates in words; links `koppter://new`; sharing on Android |
| Outline | Tasks below a task, projects and tags | No task below a task; projects and contexts have levels; the note of a task holds a checklist |
| Plan of the day | Today's tasks are chosen in the planner; on the schedule, a task without a time flows in the order of the list into the free time of the work hours, around tasks with a time, events, the lunch break and repeating tasks, for up to 30 days | *Plan* gives each task times by priority, due date, duration, time map, limits, barrier and dependencies, up to the barrier |
| Times of the week | One work day with a start, an end and a lunch break | Time maps with four kinds of times, per project, context or task |
| Deadline | A day by which a task is finished, marked on the schedule; the schedule does not plan towards it | `deadline:` next to `due:`, read by the plan and by the state icon |
| Recurrence | Daily, weekly, monthly or yearly, or after completion; dates skipped; a pause; the tasks below it as a template | `rec:` after completion; `ice_recur.txt` by the calendar; a schedule pauses while its line is a comment |
| Calendar | Events from iCalendar addresses, Google Calendar and CalDAV; the to-dos of CalDAV as tasks, in both directions if wanted | Calendars published as iCalendar files, those of a CalDAV server and the calendar of Outlook; writes the plan to `calendar.ics`, CalDAV and Outlook |
| Time spent | Tracked per task and per day; time sheets, work summaries and work logs sent to Jira, GitLab, OpenProject or Redmine | `spent:` per task, and `timelog.txt` with a line per stretch of work |
| Focus | Pomodoro, Flowtime and countdown sessions, a break reminder, a reminder when idle, and a small window with the running task on the desktop | *Start* and *Stop*, *Away*, and a bar above every view |
| Issue trackers | Jira, GitHub, GitLab, Gitea, OpenProject, Linear, ClickUp, Redmine, Trello, Nextcloud Deck and Azure DevOps import the issues assigned to the user | None; tags lead to a task of ContextSwitcher, an item of Outlook and a page of OneNote |
| Boards | Kanban and Eisenhower matrix built in, by the tags `in-progress`, `urgent` and `important`; others defined by the user with rules on tags, dates, estimates, projects and more | Columns by an attribute or by filter expressions; the [Eisenhower matrix](views.md#board) by priority and due date; one set of columns by filter |
| Completed tasks | Moved to an archive in the store | In the file for a week, then in `done.txt` |
| Undo | A deleted task is restored for 30 days | The completion of a task, for ten seconds; in a git repository, the history holds each change |
| Assistants | A local MCP endpoint of the desktop application reads and adds tasks; SuperSync takes tasks from assistants in the cloud | A [skill](skills.md) that tells an agent how to write tasks into the file |
| Extensions | Plugins and themes | None |
| Widget and watch | A widget on Android with the inbox | A widget on Android; an application and a tile for Wear OS |

The two applications plan a day in a similar way: tasks with a time stay, the others fill the free time in order of the list.
Super Productivity stops there and leaves the choice and the order of the tasks to the user, while koppter chooses and orders them by priority, due date, time maps and limits over weeks.
What koppter does not have and Super Productivity has is, in the order of its use to someone who has koppter already: undo of a deletion, tasks below a task, a focus timer with break reminders, the issues of the issue trackers as tasks, time sheets from the time spent, a small window with the running task on the desktop, several boards with a name, plugins, and an application for iOS.
Undo, tasks below a task and the small window are named by the comparisons with [SkedPal](#what-koppter-lacks) and [tuxedo](#tuxedo) as well.
None of these is planned yet.

## Remember The Milk

[Remember The Milk](https://www.rememberthemilk.com/) is a commercial task manager with a free tier and a paid tier, Pro.
Its data lie on its service, and it does not plan tasks into time.
The comparison follows its pages on Pro, on its applications and its help of December 2026: the column for Remember The Milk states what these pages say, and Remember The Milk itself has not been tried for this document.

| Aspect | Remember The Milk, according to its pages | koppter |
| --- | --- | --- |
| Platforms | The browser, macOS, Windows, Linux, iPhone, iPad, Android and Apple Watch | Android, Wear OS, and Windows, Linux and macOS desktops, and the browser without synchronization; no iOS |
| Price | Free; Pro costs 49.99 US dollars a year | Free and open source |
| Data | Its service; an export as JSON or as iCalendar | The `todo.txt` file and the files next to it |
| Work without a connection | In the web application, with Pro | Yes |
| Capture | Smart Add: the date after the name or after `^`, `!1` to `!3` for the priority, `#` for a list or tag, `@` for a place, `~` for the start, `*` for a recurrence, `=` for an estimate, `+` to give the task to someone, `//` for a note; by mail, Siri and Alexa | The line and the dialog that add a task, with the notation of todo.txt and dates in words; links `koppter://new`; sharing on Android |
| Priorities | Three and none | The letters `A` to `Z` of todo.txt |
| Outline | Lists and tags; tasks below a task, with Pro | No task below a task; projects and contexts have levels; the note of a task holds a checklist |
| Recurrence | *Every* by the calendar, *After* after completion | `rec:` after completion, `ice_recur.txt` by the calendar |
| Start date and estimate | A start date; an estimate such as `1 hr 30 min` | `t:`; `dur:`, which the plan reads |
| Search | Smart Lists: saved searches with operators such as `due:`, `dueWithin:`, `tag:`, `location:` and `timeEstimate:`, joined by `AND`, `OR`, `NOT` and parentheses | A text, and a panel for priorities, projects, contexts and hashtags; filter expressions with dates and negation define the board columns; none has a name |
| Reminders | By mail, text message and instant message, on the desktop, and on the phone with Pro; at a place on the phone | None |
| Sharing | Lists shared with two others, with any number with Pro; tasks given to others | None; the git repository serves the devices of one person |
| Calendar | Tasks as an iCalendar feed, which Google Calendar shows read-only | Reads calendars published as iCalendar files, those of a CalDAV server and the calendar of Outlook; writes the plan to `calendar.ics`, CalDAV and Outlook |
| Planning | None found on its pages | *Plan* gives each task times by priority, due date, duration, time map, limits, barrier and dependencies |
| Completed tasks | Archived; those of the last seven days are kept, all with Pro | In the file for a week, then in `done.txt` |
| Undo | A changed priority, from the status message | The completion of a task, for ten seconds; in a git repository, the history holds each change |
| Attachments | Files of Dropbox or Google Drive, with Pro | None; `note:` for a file of notes |
| Other programs | Gmail, Evernote, Outlook (with Pro), IFTTT and Zapier (with Pro), scripts in MilkScript, an API, and an MCP endpoint in beta | Outlook; tags lead to a task of ContextSwitcher and a page of OneNote; a [skill](skills.md) for agents |
| Widget and watch | Widgets and the Apple Watch, with Pro | A widget on Android; an application and a tile for Wear OS |

Remember The Milk keeps lists of tasks with dates, reminders and saved searches, and leaves the choice of the hour to the user; koppter plans the tasks into the free times of the calendar.
What koppter does not have and Remember The Milk has is, in the order of its use to someone who has koppter already: reminders, saved searches with a name, tasks below a task, sharing a list with other people, a web application and one for iOS, and attachments.
Tasks below a task and saved searches are named by the comparisons with [Super Productivity](#super-productivity) and [tuxedo](#tuxedo) as well.
None of these is planned yet.

## Dæly

[Dæly](https://daely-shop.com/) is a family calendar on a touch screen of 15.6 inches for the wall, made by Clarity Computer Solutions in Graz, with a companion app for iOS and Android.
It is the commercial counterpart of the [family view](family-calendar.md) of koppter: a screen in the hallway with the appointments and the tasks of each member, and points for the tasks of children.
The comparison follows the start page and the FAQ of its shop and its page in the App Store of Austria of December 2026: the column for Dæly states what these pages say, and Dæly itself has not been tried for this document.

| Aspect | Dæly, according to its pages | koppter |
| --- | --- | --- |
| Platforms | A device of its own with a touch screen, on the wall or on a stand, powered by a socket; an app for iOS and Android that manages it | Android, Wear OS, and Windows, Linux and macOS desktops, such as a tablet in the hallway; no device of its own |
| Price | The device is bought once, without a subscription; 120 days of return | Free and open source |
| Data | Servers of the vendor in Germany; synchronized calendars are not stored there | The `todo.txt` file and the files next to it, a directory per member |
| Work without a connection | Saved appointments and tasks stay visible; synchronization and entries from the app need a wireless network | Yes |
| Calendars | Google, Apple, Outlook and others, read and written, in real time; appointments are created and edited on the device and in the app | Calendars published as iCalendar files, read; a member's events become `Absent` blocks, with titles if wanted; no appointment is created |
| Members | A color, a name and a photo per person; an event of several people in several colors | A column per member with the day as a calendar and the tasks below it |
| Tasks | Chores and routines given to members, recurring, ticked off on the device; a general task list | The tasks of each member's `todo.txt`; a task of several members is done for all when one ticks it off |
| Rewards | Points for tasks, redeemed for rewards the family sets | Stars per task (`stars:`) and a ranking for the day, the week, the month, the quarter or the year; no rewards to redeem |
| Planning | None found on its pages | The open tasks of a member are planned into the times set for them, around the other blocks of the day |
| Meals and lists | A meal planner with recipes, linked to the shopping list; any number of lists, such as for shopping and packing; hidden gift lists | None |
| Reminders | Alarms and reminders on the device with sound, and notifications on the phone | Notifications on Android and on a watch when a block starts |
| Other | A timetable for school, public holidays per German state, a child lock, a photo frame in standby, widgets for the phone | Public holidays of a German state as dates of a time map; a widget on Android |

Dæly is a device for the household that shows what is in the online calendars of the family and keeps its chores, meals and lists; koppter keeps the tasks of the members in text files and plans them into the free times of each.
What koppter does not have and Dæly has is, in the order of its use to a family that has koppter already: appointments created in the view and written into the online calendars, a shopping list and other lists, a meal planner, rewards for the stars, reminders on the screen of the family, a photo in standby, and a child lock.
Reminders are named by the comparison with [Remember The Milk](#remember-the-milk) as well.
None of these is planned yet.

## TaskFlow

[TaskFlow](https://taskflow.hancongzhang.com) is a web application for tasks that depend on each other, under the MIT license; its source code is at [github.com/pluto-han/TaskFlow](https://github.com/pluto-han/TaskFlow).
koppter offers its colors and [exchanges tasks with it](installing.md#exchange-with-taskflow).
The comparison follows its README and its source code of December 2026: the column for TaskFlow states what these say, and TaskFlow itself has not been tried for this document.

| Aspect | TaskFlow, according to its README and source code | koppter |
| --- | --- | --- |
| Platforms | The browser | Android, Wear OS, and Windows, Linux and macOS desktops, and the browser without synchronization |
| Price | Free and open source; the server can be hosted by the user | Free and open source |
| Data | A PostgreSQL database on the server, or the storage of the browser without an account; an export as JSON | The `todo.txt` file and the files next to it |
| Synchronization | Through the server, in real time; none with the storage of the browser | git, a folder of the device, or a storage service through the platform |
| Capture | A line with `@folder`, `@due:`, `@priority:`, an estimate such as `1h30m`, and dates such as `tomorrow` or `next fri` | The line and the dialog that add a task, with the notation of todo.txt and dates in words; links `koppter://new`; sharing on Android |
| Outline | Folders in folders; no task below a task | Projects and contexts with levels; no task below a task |
| Priorities | High, medium, low and none | The letters `A` to `Z` of todo.txt |
| Dependencies | Shown as rails beside the list and as a graph, in which tasks are linked; a cycle is detected; a list shows the tasks that are ready and what follows them | `id:` and `p:`, chosen in the edit dialog and read by the plan; the filter shows [only the next action of each project](getting-things-done.md); no graph |
| Planning | By hand: a task is dragged onto the hours of a day; when it then overlaps tasks that depend on it, TaskFlow offers to move these | *Plan* gives each task times by priority, due date, duration, time map, limits, barrier and dependencies |
| Calendar | Month, week and year with its own tasks; no calendar of another application found | Reads calendars published as iCalendar files, those of a CalDAV server and the calendar of Outlook; writes the plan to `calendar.ics`, CalDAV and Outlook |
| Recurrence | Named in the README and offered by the server; not found in the source code of the current web interface | `rec:` after completion, `ice_recur.txt` by the calendar |
| Reminders | Messages in a Discord channel | Notifications on Android and on a watch when a block starts |
| Sharing | Projects with invited members, named in the README and offered by the server; not found in the source code of the current web interface | [Shared lists](synchronization.md) as git repositories |
| Completed tasks | A log with a heat map of twelve weeks | In the file for a week, then in `done.txt` |
| Undo | Changes, from a list of them | The completion of a task, for ten seconds; in a git repository, the history holds each change |
| Keyboard | `j` and `k` move the marked task, Space completes it, Enter opens it; a command palette finds tasks, folders and commands | Keys open the views, the search and the dialog of a new task; none acts on a task of the list |
| Assistants | An MCP endpoint of the server that reads and changes tasks, folders and dependencies, with a token per assistant | A [skill](skills.md) that tells an agent how to write tasks into the file |
| Import | The exports of Todoist, and its own | A `todo.txt` file, a ZIP archive of it with its notes, and the export of TaskFlow, in the web version |

TaskFlow shows which task can be done next according to the dependencies and leaves the choice of the hour to the user; koppter reads the dependencies as one of several conditions of its plan.
What koppter does not have and TaskFlow has is, in the order of its use to someone who has koppter already: undo of every change, a graph of the dependencies, the tasks that follow a task shown below it, keys that act on a task, a command palette, a log of the completed tasks, and an MCP endpoint.
Undo of every change and keys that act on a task are named by the comparison with [tuxedo](#tuxedo) as well.
None of these is planned yet.

## Planning applications

These applications put tasks into a calendar.
Each line states what the linked page says; none of them except SkedPal has been tried for this document, and only [SkedPal](#skedpal) is compared feature by feature.

| Application | Tasks | Planning | Calendar |
| --- | --- | --- | --- |
| [SkedPal](https://www.skedpal.com/) | Its own store; an integration with Asana | Automatic, from goals, preferences and constraints | Synchronizes with the calendars of Microsoft, Google and iCloud |
| [Mitra](https://github.com/a11delavar/mitra) | Its own database on the server of the user; AGPL-3.0 | By hand: a task with a due date and an estimate is dragged into the week | Its own, or synchronized in both directions with CalDAV, Google Calendar, Apple Calendar, Notion, Todoist and Tempo |
| [TimeFinder](https://www.heise.de/tests/Planungshelfer-TimeFinder-fuer-Mac-iPhone-und-iPad-im-Test-11310515.html) for Mac, iPhone and iPad, according to the open part of the review by heise of June 2026 | A list beside the day | By hand: a task dragged onto the day becomes an appointment; a longer appointment moves the later tasks of the day | The appointments of the day are shown next to the tasks |
| [Super Productivity](https://github.com/super-productivity/super-productivity) | Its own store on the device; MIT; see [above](#super-productivity) | Semi-automatic: today's tasks are chosen by hand and flow in the order of the list into the free time of the work hours | iCalendar addresses, Google Calendar and CalDAV, read |
| [TaskFlow](https://github.com/pluto-han/TaskFlow) | Its own database on a server, or the storage of the browser; MIT; see [above](#taskflow) | By hand: a task is dragged onto the hours of a day; tasks that depend on it are moved on request | Its own |
| [Taskline](https://alternativeto.net/software/taskline/about/) for Windows, according to AlternativeTo; commercial | The tasks of Outlook | Automatic | The calendar of Outlook |
| koppter | The `todo.txt` file | Automatic, from priority, duration, time maps, barriers, limits and dependencies | Reads calendars published as iCalendar files, those of a CalDAV server and the calendar of Outlook; writes the plan to `calendar.txt` and `calendar.ics` and into a calendar of a CalDAV server or, on Windows, of Outlook |

[Timefold](https://timefold.ai) is not an application for tasks but a constraint solver, with an open source edition, for timetables and routes.
The planner of koppter is a greedy one: it gives each task in the order of the list the earliest free times, and plans again with a task at the front that would otherwise be done after its due date.
A solver would be the way to go if the plan were to be optimized, for example to give such a task the latest times that keep its due date instead of the earliest ones, which the [limits of planning](planning.md#limits-of-planning) name.

## Links to the context of a task

Most applications for tasks do not link a task to what it is about: the mail, the document, the place in a PDF.
[Hookmark](https://hookproductivity.com/help/general/features/) for macOS does that for any pair of items: links in both directions between items of different applications, links to a mail and to a selection in a PDF, and links to files that hold when the file is renamed or moved.

koppter links a task to its context with tags: `note:` for a file of notes, a tag for the task of ContextSwitcher ([decision 0016](decisions/0016-tag-for-the-task-of-contextswitcher.md)), for an item of Outlook ([decision 0040](decisions/0040-tag-for-an-item-of-outlook-with-its-entryid-in-base64.md)) and for a page of OneNote ([decision 0055](decisions/0055-tag-for-a-page-of-onenote-with-its-link-as-copied.md)), and an address in the text of the task is opened by a click.
There is one tag per kind of target, and the link leads from the task to the target only.

## Other formats

* [vtodo](https://github.com/chyyynh/vtodo) keeps the tasks of a software project in `.vtodo/todos.json` with a status, tags, a checklist and an expected duration, and shows them as a board; it is made for work with coding agents.
  It has no dates and no calendar, and, despite the name, the page states no relation to the `VTODO` of iCalendar.

## Applications still to compare

* [Other Todo.txt Projects](https://github.com/todotxt/todo.txt-cli/wiki/Other-Todo.txt-Projects), the list of applications for the todo.txt format in the wiki of the todo.txt command line.
* The other applications that the review names: NotePlan and the Tasks plugin of Obsidian.
* The applications and tools for the todo.txt format that [AlternativeTo](https://alternativeto.net/software/todotxt/about/) lists as alternatives.
* [topydo](https://github.com/topydo/topydo) and [Sleek](https://github.com/ransome1/sleek), which the README names as models, in full.
