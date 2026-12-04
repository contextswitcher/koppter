# Getting Things Done

The application covers the lists and steps of Getting Things Done (GTD), the method of David Allen, with the todo.txt format and its extensions.

| In the method | In the application |
| --- | --- |
| Capture | The line that adds a task, and [sharing](android.md#sharing-to-koppter-on-android) on Android: a task needs nothing but its text |
| Clarify the inbox | The [inbox](views.md#inbox) lists the open tasks without context; a few keys give each its context |
| Next actions by context | Contexts as `@phone`, and the option *Only the next action of each project* of the filter panel; the list in [groups](views.md#groups-in-the-list) by context, the [overview](views.md#overview-of-the-contexts) and the board column *Next* |
| Projects | Projects as `+Thesis`, with levels as `+papers>survey`; the list in groups by project |
| Waiting for | The context `@waiting` and the board column *Waiting* |
| Someday/maybe | The hashtag `#someday` and the board column *Someday* |
| Calendar | The dates `due:` and `deadline:` and the time `at:`; the [agenda and the week](planning.md#agenda-and-week) |
| Tickler file | The start date `t:`, which hides a task until its day, and [recurring tasks](format.md#recurring-tasks) |
| Reference material | The note of a task, a Markdown file next to the `todo.txt` file |
| Weekly review | A task on every Friday, which the editor of the [schedule](format.md#by-the-calendar-the-file-ice_recurtxt) suggests for a new `ice_recur.txt`; the overview by project names the projects without next action, and the [plan](planning.md) lists what does not fit |

The [board](views.md#board) by filter starts with the lists of the method, until other columns are entered in the settings:

```text
Today = due:<=today -@waiting
Next = -@waiting -#someday
Waiting = @waiting
Someday = #someday
```

Dragging a task to *Someday* adds `#someday`, and dragging it to *Next* removes `#someday` and `@waiting`.

The next action of a project is its first task in the [order of the list](views.md#order-of-the-list) that can be worked on ([decision 0032](decisions/0032-next-actions-derived-from-the-tasks.md)).
A task cannot be worked on if it has the context `@waiting`, the hashtag `#someday` or a start date in the future, or if it waits for another open task through `id:` and `p:`.

* *Only the next action of each project* in the filter panel shows one task per project, and each task without project.
  Together with a context in the filter, it shows what is next at the phone or at home.
* The overview by project marks a tile with *No next action* if the open tasks of the project all wait or are for someday.
  For a project below the one of the tile, it names the project: *No next action: survey*.
* A project whose tasks are all completed is no longer in the file as a project and is not marked.
