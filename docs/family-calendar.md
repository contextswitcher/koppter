# Family calendar

A family uses koppter together, such as on a tablet in the hallway: the view *Family* shows the day of each member in a column of its own.

![Family view with the calendar of the day in a column per member, and the tasks of the members beside it](screenshots/family.png)

* A member is a list.
  The repository of the family has a directory per member with a `todo.txt` file, such as `Anna/todo.txt` and `Ben/todo.txt` next to its own `todo.txt`; koppter reads each of them as a list and shows its tasks with the context `@Anna` or `@Ben` ([decision 0051](decisions/0051-lists-of-members-as-directories-of-one-repository.md)).
  A repository named as a shared list in the settings is a member as well.
* The view is there once the file has such lists; a directory that is added shows after the next start.
* A column shows the day of its member as a calendar.
  A task with a time, such as `Football due:2026-11-21 at:17:00 dur:90m`, stands at its time, and so do the blocks of the `calendar.txt` in the directory of the member, such as `2026-11-21 w47 Sat  08:00-13:00 School`.
* Below the calendar stand the tasks of the member for the day: those due on it, and today also the overdue ones and those without a due date.
  In a window that is wider than high, such as a tablet or a phone held across, they stand beside the calendar instead.
  Ticking a task off gives the member its stars: one, or the number of the tag `stars:`, as in `Mow the lawn stars:3` ([decision 0052](decisions/0052-tag-for-the-stars-of-a-task.md)).
* Above the columns stands the ranking: the place and the stars of each member for the day, the week, the month, the quarter or the year.
  The stars are counted from the completed tasks, which have to stay in the file for that time.
* A member who has calendars elsewhere, such as that of an employer, enters their addresses under *Calendars of the members* in the tab *File* of the settings, on a device of their own; the address is the one for the [calendars with busy times](planning.md#calendars).
  That device writes the times of the events, for four weeks ahead, as blocks named `Absent` into the `calendar.txt` of the member, every half an hour while it runs; the other devices show them and learn neither the address nor what the events are ([decision 0053](decisions/0053-absences-of-a-member-as-blocks-in-the-calendar-txt-of-the-list.md)).
  Events of whole days are left out.
  With *Show the family what the events of this calendar are, instead of Absent* below an address, such as that of the calendar of a club, the events are written with their titles, as in `16:00-17:30 Absent: Training`, and the family view shows the titles.
* A member who plans tasks on a device of their own chooses themselves under *This device belongs to* in the same tab.
  That device writes the times of its [plan](planning.md), for four weeks ahead, into the `calendar.txt` of the member as blocks named `Busy`.
  A task of the list of the member is named, as in `Busy: Repair the fence`; what the tasks of the own file are stays on that device.
  So a task whose content the family may see is given the context of the member, which moves it into that list.
  Choosing *Nobody* takes the blocks back.
  The plan of that device holds the tasks of the list of the member next to those of the own file, and leaves out the tasks that are those of other members alone.
* *Times* beside a name sets the times of the week at which that member does their tasks, such as the afternoons of a child, painted as a [time map](planning.md).
  The open tasks of the member, those without a due date included, are then planned into these times around the other blocks of the calendar and stand in the column of the member; every device of the family does so, and the times are kept in the `koppter.yml` in the directory of the member.
* The button *+* beside a name adds a task of that member, and the arrows show the days before and after.
* A task with the contexts of several members, such as `Tidy the hallway @Anna @Ben`, is a task of them together: it is kept as one line in the `todo.txt` of the family, stands with each of them with *With* and the others below its text, and is done for all when one ticks it off.
  The stars go to the member in whose column it is ticked off; ticked off in another view, they go to each of its members ([decision 0060](decisions/0060-task-of-several-members-as-one-line-in-the-file-of-the-family.md)).
* The filter does not apply to this view.
