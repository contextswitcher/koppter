# koppter

![Logo of koppter: a K as the cabin of a helicopter](logo.svg)

koppter is a to-do list for your phone and your computer.
It fits your tasks into the free times of your week, around your appointments, so that you see what to do next.
It needs no account: your tasks stay in a file of your own.
It runs on Android, Windows, Linux and macOS; [Installing](installing.md) tells how to get it.
To try it without an installation, open the [web version](https://contextswitcher.github.io/koppter/app/); the browser keeps the tasks, see [In the browser](installing.md#in-the-browser).

Behind the scenes, that file is plain text with one task per line, such as:

```text
(A) Call the dentist @phone +Health due:2026-11-20
```

This line is a task of priority A with the context *phone*, the project *Health* and a due date.
The notation is the [todo.txt format](https://github.com/todotxt/todo.txt): the file is read and changed with any text editor, and other tools for the format work on the same file.

## Tasks

### Task list

The task list with the filter panel.
The field above the list searches the text of the tasks.
Projects, contexts, tags and the priority are labels at the right of each task: in the line of its description where both fit, above it otherwise.

An address of the web in the text of a task is a link that opens in the browser.
A long address is cut after 50 characters; the whole one appears when the pointer of the mouse rests on it, and the edit dialog shows it as well.
*Add title to link* at the end of the edit dialog replaces an address by a link with the title of its page.
The path of a folder or file, such as `C:\Users\me\Projects` or `/home/me/projects`, is a link as well, which opens it in the file manager on the desktop; a path ends at a blank.
A link of AnchorHub (`anchor://`), ContextSwitcher (`contextswitcher://`) or OneNote (`onenote:`) opens in its program; one of AnchorHub shows the title that it carries, such as the subject of a mail.

![Task list with the filter panel on the left](screenshots/list.png)

Details: [Views](views.md).

### Filter

The filter panel offers priorities, projects, contexts and hashtags as the labels that the tasks carry.
The field *Search…* at the end of the title of the projects, the contexts and the hashtags narrows the labels of all three kinds to those that contain the typed text.
The handle at the right edge of the panel changes its width.

A right click on a project, a context or a hashtag there, or a long press on a touch screen, offers *Hide these tasks*: the tasks with that label are left out, such as those of an import that carry `#import`, until the label, which then stands after *not*, is clicked.
*Rename…* in the same menu gives the label another name in all tasks, the completed ones and the scheduled tasks included; a project or a context below it follows, and so do the [links](configuration.md#links-of-projects-and-contexts) and the [contexts of projects](configuration.md#projects-of-contexts); the limits and board columns of `koppter.yml` are changed by hand.

The filter and the view are kept on the device: after a restart, the application shows what it showed before.
A click moves a label to the selected ones beside the title; here, the list shows the tasks of the projects *GarageSale* or *Work* that have the context *phone*.

![Task list filtered by two projects and a context](screenshots/filter.png)

### Board

The board with one column per priority, while a task is dragged from column B to column A.

![Board by priority with a task being dragged to another column](screenshots/board-priority.png)

The board with one column per project.

![Board with one column per project](screenshots/board-project.png)

The board with [columns defined by filters](views.md#board): *Now* is `due:<=today -@waiting`, *Waiting* is `@waiting`, *This week* is `due:<1w`, *Important* is `(>C)`.

![Board with the columns Now, Waiting, This week and Important](screenshots/board-filter.png)

Details: [Board](views.md#board).

### Overview of the contexts

The overview tells how each context is doing: red if a task is overdue, yellow if one is due today.

![Overview with one tile per context](screenshots/overview.png)

A click on a context shows its tasks, the most urgent first; the bar of a task fills from its start to its due date.

![Tasks of a context with bars that show their urgency](screenshots/overview-context.png)

Details: [Health of the contexts](overview.md).

### Narrow window

In a narrow window, as on a phone, the filter panel is a drawer.
At the end of a filtered list, and where no task matches the filter, *Clear filter* shows the open tasks again, and *Edit filter* opens the drawer.
On Android, the back gesture closes the drawer, then returns from another view to the list, and from the list warns first: a second back leaves the application.
The button with the plus opens the dialog of a new task, with the cursor in the description.

![Task list in a narrow window](screenshots/narrow.png)

Details: [Android](android.md).

## Planning

### Plan

*Plan* with the time maps, the time maps of contexts and the barriers; the calendar icons of the tasks tell the state of their plan.

![Plan dialog with time maps and barriers](screenshots/plan.png)

A click on a time map shows it on a week, with its name and dates: green times are for planning, yellow and red ones only for a task that would otherwise be late, black ones for the tasks of that map alone.

![Time map painted green, yellow and red](screenshots/time-map.png)

Details: [Planning](planning.md).

### Scheduled tasks

The editor of the scheduled tasks tells for each entry on which day it adds its task next.

![Editor of the scheduled tasks](screenshots/schedule.png)

Details: [Recurring tasks](format.md#recurring-tasks).

## Editing a task

### Edit dialog

The edit dialog: the description without metadata at the top, the metadata below, then the note, the resulting line of the `todo.txt` file, and the date the task was added according to the git history.
The line can be edited as text as well: the fields follow what is typed there.
A click with the mouse on an address, a path or one of the tags `ol:`, `onenote:`, `cs:` and `tex:` in the line opens it, as in the list.
The dialog offers all known projects, contexts and hashtags, and typing into *Add project* and the like narrows them.

With a mouse, the handle at its right edge makes the dialog wider or narrower; the width is kept.
The calendars of the deadline and the start date show the due date with a ring of its own color and have the button *Use due date*.
The link to a page that OneNote copies, pasted into the note, becomes a list of two Markdown links: *OneNote Desktop* and *OneNote Web*.
The links of the note are listed below it, where a click opens them.

![Edit dialog of a task](screenshots/edit.png)

Details: [The todo.txt format](format.md).

### Dates, times and durations

A date, a time, a duration and a recurrence are typed or chosen: the button of a field opens a calendar, a clock face, two wheels for hours and minutes, or two wheels for the amount and the unit of the interval.

![Clock face that chooses the due time](screenshots/time-picker.png)

![Wheels that choose the duration](screenshots/duration-picker.png)

![Wheels that choose the recurrence](screenshots/recurrence-picker.png)

Details: [Dates in words](format.md#dates-in-words).

## Themes

The colors are those of the palette [Nord](https://www.nordtheme.com/) or [Everforest](https://github.com/sainnhe/everforest), light or dark; the settings choose, and by default the application follows the system ([decision 0015](decisions/0015-colors-from-published-palettes.md)).
Further choices are the colors of the web application [TaskFlow](https://taskflow.pluto-han.workers.dev), light or dark, and three themes of tuxedo with one variant each.
The screenshots above show Nord in its light variant.

![Task list in the dark variant of Nord](screenshots/nord-dark.png)
