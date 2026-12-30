# Views

The switches above the tasks tell in parentheses how many tasks their view shows with the current filter.
*Week* counts the current week.

## Order of the list

The list shows the open tasks first, and among them the overdue ones: those whose due date has passed.
Without groups, the overdue tasks stand below the heading *Overdue*, those due today below *Due today*, those due in the three days after below *Due within 3 days*, the other open ones below *Later* and the completed ones below *Done*; within a group, a line separates the overdue tasks from the others.
Each of these parts is ordered by priority, then by due date and due time, then by the position of the lines in the file.

A task is moved by dragging it with the mouse, or with the finger after a long press, or one step at a time with the two arrows at its right.
A line shows where a dragged task would be put.

* Next to a task of the same priority and due date, the line of the task is moved there in the file.
  This orders the tasks that are equally important and due on the same day, such as those of a weekend.
* Next to a task of another priority, the task takes that priority: `(B)` becomes `(A)`.
  With an arrow, the first step at such a border changes the priority, and the next one passes the task above.
* Within a priority, the due date keeps its order: a task cannot pass one that is due on another day.
  Its arrow is disabled, and dragging shows no line there.
* If the task and the one it is put next to are due on different days, it takes the priority and the due date decides its place.
* No task crosses the line below the overdue tasks: the due date decides on which side a task stands.

After a task is ticked off in any view, a message at the bottom offers *Undo* for ten seconds, which puts the task back as it was and removes the next occurrence of a recurring task.
Later, the box of the completed task reopens it.

A click with the right mouse button on a task, or a click on the label of its due date, opens a menu that moves the due date to today, tomorrow, this weekend, in three days, next weekend, in two weeks or in a month, or removes it; a weekend stands for its Sunday.
The task is highlighted while its menu is open.
*Edit date…* in the menu opens a calendar for any other day, and *Edit…* opens the edit dialog of the task.
*Copy link* copies a [link to the task](links.md#link-to-one-task).
For a recurring task, the menu ends with [*Skip this time*](format.md#skipping-an-occurrence).

To move several tasks at once, such as overdue reading, hold Shift and drag the mouse from the first task to the last one: the selected tasks are highlighted.
A click with Shift extends the selection to the clicked task; a click without Shift or Esc ends it.
The menu of a selected task then acts on all selected tasks: it moves their due date, removes it, or archives them when all are completed, in one change of the file.
A click with the right mouse button on another task ends the selection and opens the menu of that task alone.
A phone has no Shift key and selects no tasks.

The edit dialog offers the same days as chips above the due date, which is the way to them on a phone for a task without a due date.
A weekend and a week end on their Sunday.
An overdue task that is moved this way leaves the upper part of the list.

![Menu that moves the due date of a task](screenshots/due-menu.png)

On the [board](#board), a card is dragged to a place in its column in the same way.
Dragged to another column, it changes what the column stands for and keeps its priority otherwise, so that it gets its place only among the cards of that priority.
The list and the columns of the board scroll while a task is held at their upper or lower edge, and the board scrolls sideways while a card is held at its left or right edge.

## Groups in the list

The switches below the views divide the list into groups: by priority, project, context, hashtag or due date range.
The ranges of the due date are those of its menu: overdue, today, tomorrow, this weekend, in three days, next weekend, in two weeks, in a month and later.
The list shows the tasks due today first and the overdue ones after them, so that a long backlog does not hide what is due today; the board keeps the order of the days.
Each group stands below a heading with its title and the number of its tasks, a priority with its colored label, and a second click on the switch shows the list without groups again.
Without groups, a text next to the switches names the [order of the list](#order-of-the-list).
A task with two projects stands in the groups of both.

![Task list divided into groups by project](screenshots/list-project.png)

Within a group, the tasks have the [order of the list](#order-of-the-list), and a task is moved within its group only.
The [board](#board) shows the same groups side by side and gives a task another project, context or priority by dragging.

## Names for priorities

The todo.txt format has the priorities `(A)` to `(Z)`, of which A is the highest.
For another scale, such as numbers, *Names of the priorities* in the settings takes one priority per line as `letter = name`:

```text
A = 1
B = 2
C = 3
D = 5
E = 8
```

The buttons below the field fill in a scale: the letters, the numbers 1 to 5, or five or eight steps of the Fibonacci sequence.

* The labels of the tasks, the filter panel, the board by priority and the edit dialog then show 1, 2, 3, 5 and 8.
* The edit dialog offers the priorities that have a name, here five; without names, it offers A to F.
* The file keeps the letters, so that other todo.txt tools read the priorities and order by them ([decision 0024](decisions/0024-names-for-priorities-kept-in-the-configuration-file.md)).
* The order is that of the letters: the name of A is the highest priority, so `A = 8` to `E = 1` makes 8 the highest.

The names are kept in `koppter.yml` and are therefore the same on every device that synchronizes the file.
A filter of a board column names a priority by its name or by its letter: with the names above, `(>3)` and `(>C)` both select the priorities 1 and 2.
The comparison reads *a higher priority than*, not *a greater number than*.
The line of the edit dialog and `ice_recur.txt` use the letters.

## Overview of the contexts

The switch *Overview* above the tasks shows one tile per context, project or hashtag, with a dot that tells whether its tasks are overdue, due today, or neither.
[Health of the contexts](overview.md) describes this view.

## Inbox

*Inbox* above the tasks lists the open tasks without context.
Each task shows the contexts of the file; a click on one gives it to the task, which then leaves the inbox.

With the keyboard, one task is marked.
Typing narrows the contexts of the marked task, and Enter gives it the first one shown: `rea` and Enter for `@research>reading`.
If no context contains the typed text, Enter gives the text as a new context.
The arrow keys up and down mark another task, to leave one where it is.

![Inbox with the contexts to choose from](screenshots/inbox.png)

## Board

The board shows one column per priority, project, context, hashtag or due date range.
Dragging a task to another column changes that attribute of the task; the column of a due date range sets its day, such as the Sunday for *This weekend*.

*Eisenhower* shows the Eisenhower matrix, four quadrants instead of columns: *Urgent and important*, *Important*, *Urgent* and *Neither*.
A task is important with the priority A or B, and urgent if its due date or its deadline is at most three days away or has passed ([decision 0075](decisions/0075-eisenhower-matrix-from-priority-and-due-date.md)).
Dragging a task to another quadrant changes only what is needed: the priority becomes B or C, and the due date moves to three days from today, or to four days from today when the task leaves the urgent ones.
A task whose deadline is near stays urgent.

![Eisenhower matrix with four quadrants](screenshots/board-matrix.png)

Columns can also be defined by filters, one per line as `title = filter`.
They are entered in the settings and kept in `koppter.yml` next to the `todo.txt` file, so that they are synchronized with the tasks ([decision 0012](decisions/0012-board-columns-by-filter-in-a-file.md)):

```text
Now = due:<=today -@waiting
Waiting = @waiting
This week = due:<1w
Important = (>C)
```

Until columns are entered, there are the four columns of [Getting Things Done](getting-things-done.md); an emptied field in the settings means no columns by filter.

| Term | Matches a task |
| --- | --- |
| `+project`, `@context`, `#hashtag` | with this project, context or hashtag |
| `(A)`, `(>B)`, `(<=C)` | with this priority, a higher one, this or a lower one; a priority is named by its letter or by its [name](#names-for-priorities) |
| `due:today`, `due:<1w`, `t:>=2026-12-01`, `status:doing` | whose tag has this value or compares so to it; dates are ISO dates, `today`, `tomorrow`, `yesterday` or an interval from today |
| `-term` | that does not match the term |
| any other word | whose line contains it |

Dragging a task to such a column changes the task as little as possible so that it matches the filter ([decision 0013](decisions/0013-smallest-change-on-drop-on-a-filter-column.md)): projects, contexts and tags are added or, for negated terms, removed, and a priority or date is set to the nearest value that matches.
Nothing else is removed, so the task stays in its former column as well unless the filter of the new column excludes that.
A column whose filter contains a word or a negated comparison does not take tasks.

In `koppter.yml`, a filter that contains a hashtag has to be quoted (`Doing: "#doing"`), as YAML reads an unquoted `#` as the start of a comment.
The application writes all filters quoted.

## Completion while typing

The fields of the edit dialog that add a project, a context or a hashtag narrow the known names to those that contain what is typed, so that `rea` offers `@research>reading` and `survey` offers `+papers>survey`.
A click takes one of them.

## Keyboard

| Keys | Effect |
| --- | --- |
| Ctrl+N, Ctrl+Shift+A | New task in the edit dialog |
| Ctrl+Enter | In the edit dialog: save |
| Esc | Close a dialog; if it holds changes, it asks first and offers to return to it |
| Ctrl+E | Search all tasks: reset the filters, show the list with completed tasks and those before their start date, go to the text of the filter |
| Ctrl+F, Ctrl+Shift+F | Go to the text of the filter and keep the other filters |
| Ctrl+1 to Ctrl+8 | Today, list, agenda, week, board, inbox, overview, family |
| Ctrl+Shift+O, Ctrl+Shift+Y, Ctrl+Shift+C | List, agenda, week, as in SkedPal outline, today list and calendar |
| Ctrl+Shift+L | Plan dialog |

After a search with Ctrl+E, *Clear filter* in the filter panel shows the open tasks again.
On macOS, the command key takes the place of Ctrl.
There is no key yet that acts on a task of the list, such as completing or deleting it: the list has no marked task.
