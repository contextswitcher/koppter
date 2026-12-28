# Integration with applications

## Tasks of Outlook

On Windows, the list shows the open items of the To-Do list of the classic Outlook next to the tasks of the file: the flagged mails and the tasks of all accounts.
They are read through [AnchorHub](https://github.com/contextswitcher/anchorhub), which has to be installed in `%LOCALAPPDATA%\Programs\AnchorHub`, and read again every two minutes while Outlook is running ([decision 0039](decisions/0039-outlook-through-anchorhub.md)).
The file stays as it is until an item is changed.
An AnchorHub that lacks a command which koppter needs is reported as too old where the action failed, such as in the plan dialog; its latest release replaces the file `ankd.exe` there.

* An item shows its subject, the hashtag `#outlook`, its due date and the label *Outlook*; a click on the label opens the item in Outlook.
  The hashtag stays in the line that is written for the item, so that a filter for `#outlook` shows the items and the tasks that came from them.
* An item has no context, so it stands in the [inbox](views.md#inbox) as well.
* Giving an item a context or a project, in the inbox, on the board or in the edit dialog, writes it to the file as a task with the tag `ol:`, which names the item; so does any other change, such as a due date.
  From then on, the line stands for the item.
* Completing an item, or a task whose tag `ol:` names one, marks the flag or the task done in Outlook.
* An item without a line has no place in the order of the file: it cannot be moved up or down within its group or deleted.

## Links to koppter

A link in another program, such as a page of OneNote, opens the application with the tasks of a project, a context or a hashtag ([decision 0033](decisions/0033-links-to-the-application-with-a-query.md)):

```text
koppter://filter?project=papers>survey
koppter://filter?context=phone
koppter://filter?hashtag=someday
koppter://filter?project=Fair&context=phone
```

* A right click on the label of a project, a context or a hashtag at a task offers *Copy link*.
  The copied link has signs such as `>` encoded, as `koppter://filter?project=papers%3Esurvey`, so that the other program takes the whole link.
* The link replaces the filter and shows the list.
* A link can name the rest of the filter as well: `not-hashtag=import` leaves tasks out, `priority=A` selects a priority, `text=mom` searches, `show=all` or `show=done` includes completed tasks, and `future=1` those before their start date.
  A project or a context includes those below it.
* If the application is open, its window shows the tasks and comes to the front; no second window opens.
* On Windows and Linux, the installed application registers the links for the current user when it starts, so it has to be started once before the first link works.
  On Linux, this is the hidden desktop entry `koppter-links.desktop` in `~/.local/share/applications`, made the handler of the scheme with `xdg-mime`.
* On macOS, the package declares the links, so they work once the application is installed.
* On Android, the installed application opens the links.

### Link to one task

A right click on a task, or a long press on a touch screen, offers *Copy link*, which copies a link to that task:

```text
koppter://task?text=Call%20the%20dentist
```

* The link opens the edit dialog of the task.
  You can also paste it into a session of Claude that uses the [skill for tasks](skills.md), to name the task that gets a note.
* The link names the task by its description, so it no longer finds the task once you edit the description.
* An open task goes before completed ones of the same description; when several open tasks have it, the list shows them.

## Links back from OneNote

On Windows with OneNote and [AnchorHub](#tasks-of-outlook), a page of OneNote that a task refers to with the tag `onenote:` shows at its top a link to the task ([decision 0057](decisions/0057-link-to-a-task-by-its-page-of-onenote-and-its-text.md)):

```text
koppter://task?onenote=666AC41B-1C96-448D-AF38-3DEF10279206&text=Call%20the%20dentist
```

* koppter sends the links at its start and after each synchronization; a changed description changes its link, a completed task, also one archived in `done.txt`, has its link struck through, and a deleted task loses its link.
* The link names the page by its `page-id` and the task by its description.
  It opens the edit dialog of the task; when the task was edited since and the page has several tasks, the list shows them.
* The todo.txt file gets no tag for it.
* An AnchorHub without the command is noted in the log, and the pages get no links.

## Links from a page of the web

The popup of AnchorHub in the browser lists the tasks whose line or note holds the address of the page, each with a link to the task:

```text
koppter://task?url=https%3A%2F%2Fgithub.com%2Fowner%2Frepo%2Fpull%2F1&text=Review%20the%20PR
```

* The link opens the edit dialog of the task whose line or note holds the address; a slash at its end does not count.
* When several tasks hold it and none has the text, the list shows them, with the address as the text of the filter.

## Create a task in ContextSwitcher

Collect what belongs to a task in koppter first, and create its task in [ContextSwitcher](https://github.com/contextswitcher/contextswitcher) when you start to work on it.
This needs ContextSwitcher on the same computer.

1. Open the task and select *Create* right of the field *ContextSwitcher task*.
2. Select the category. Categories whose `project:` is a project of the task stand first.

koppter creates the task in that category, saves your task with the tag `cs:`, and closes the dialog.
A click on the label of the tag switches to the new task.

* Links to OneNote and addresses in the description move to the task of ContextSwitcher.
* The link to an item of Outlook is copied and also stays in koppter, which needs it to complete the item in Outlook.
* The note stays in koppter.

## Filter shared with ContextSwitcher

On the desktop, koppter and [ContextSwitcher](https://github.com/contextswitcher/contextswitcher) can share the projects and contexts of their filters.
*Send the projects and contexts of the filter to ContextSwitcher* in the settings turns it on; ContextSwitcher needs `koppterSync: true` in its `settings.yaml`.

* Selecting a project or a context in the filter panel shows the categories of ContextSwitcher that name it.
* Switching to a task of a category with `project:` in ContextSwitcher, or a change of its context (the environment profile that the screens or the override chose), sets the projects and contexts of the filter of koppter; the other criteria, the view and the window stay as they are.
* A change that came from the other application is not sent back.
* Without a running koppter, the next start shows what ContextSwitcher sent last.
