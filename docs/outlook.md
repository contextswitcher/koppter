# Outlook

koppter works with the classic Outlook on Windows: it shows the items of the To-Do list as tasks and plans with the calendar.

## Tasks

On Windows, the list shows the open items of the To-Do list of the classic Outlook next to the tasks of the file: the flagged mails and the tasks of all accounts.
They are read through [AnchorHub](integrations.md#anchorhub), and read again every two minutes while Outlook is running ([decision 0039](decisions/0039-outlook-through-anchorhub.md)).
The file stays as it is until an item is changed.

* An item shows its subject, the hashtag `#outlook`, its due date and the label *Outlook*; a click on the label opens the item in Outlook.
  The hashtag stays in the line that is written for the item, so that a filter for `#outlook` shows the items and the tasks that came from them.
* An item has no context, so it stands in the [inbox](views.md#inbox) as well.
* Giving an item a context or a project, in the inbox, on the board or in the edit dialog, writes it to the file as a task with the tag `ol:`, which names the item; so does any other change, such as a due date.
  From then on, the line stands for the item.
* Completing an item, or a task whose tag `ol:` names one, marks the flag or the task done in Outlook.
* An item without a line has no place in the order of the file: it cannot be moved up or down within its group or deleted.

## Calendar

On Windows with the classic Outlook and [AnchorHub](integrations.md#anchorhub), [planning](planning.md) also works with the main calendar of an Outlook account ([decision 0041](decisions/0041-plan-in-the-main-calendar-of-outlook.md)):

* Its appointments are busy times, as those of the [calendars that koppter reads](planning.md#calendars); whole-day appointments and those marked as free do not count.
* *Week* and *Today* show its appointments next to the blocks of the plan, in the colors of their categories in Outlook; whole-day appointments are not shown.
  A click on an appointment, or a click with the right mouse button, opens it in Outlook or puts it on the sideline: it stays in the calendar, but tasks are planned into its time, as with a word of *Sideline* in the plan dialog.
  The menu also has *Sideline everything titled "…"*, as for the events of those calendars.
  The sideline is the category `Sideline` of the appointment in Outlook, for a recurring appointment of its whole series, so it can also be set in Outlook itself.
* The plan of the next three weeks goes into it as appointments that are private and tentative, without reminder, whose subject ends with `[koppter]`.
  Colleagues see the time as tentatively taken, not the task.
* Each plan replaces the appointments that koppter wrote before; a block that is still in the plan stays as it is.
* *Account of the calendar* in the settings names the account as Outlook shows it, such as its email address; empty for the default account.
  *Weeks of the plan in Outlook* sets the three weeks; 0 writes nothing.
* *Remove koppter's blocks from Outlook* in the settings shows the number of the appointments that koppter wrote and deletes them after a confirmation.
  They go to the deleted items of Outlook.

An appointment counts as koppter's only if AnchorHub created it: it carries a hidden property and the category `koppter`, which AnchorHub sets.
An appointment of the user is never changed or deleted, whatever its subject says, and neither is a recurring appointment or a meeting.

Do not enter the published address of the same calendar under *Calendars with busy times*: the published file has the blocks without their marks, so that the next plan would avoid them as busy times.
