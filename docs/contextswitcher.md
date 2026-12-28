# ContextSwitcher

[ContextSwitcher](https://github.com/contextswitcher/contextswitcher) holds the working context of a task.
A task of koppter refers to a task there with the [tag `cs:`](format.md), and a click on its label switches to that task.

## Create a task

Collect what belongs to a task in koppter first, and create its task in ContextSwitcher when you start to work on it.
This needs ContextSwitcher on the same computer.

1. Open the task and select *Create* right of the field *ContextSwitcher task*.
2. Select the category. Categories whose `project:` is a project of the task stand first.

koppter creates the task in that category, saves your task with the tag `cs:`, and closes the dialog.
A click on the label of the tag switches to the new task.

* Links to OneNote and addresses in the description move to the task of ContextSwitcher.
* The link to an item of Outlook is copied and also stays in koppter, which needs it to complete the item in Outlook.
* The note stays in koppter.

## Shared filter

On the desktop, koppter and ContextSwitcher can share the projects and contexts of their filters.
*Send the projects and contexts of the filter to ContextSwitcher* in the settings turns it on; ContextSwitcher needs `koppterSync: true` in its `settings.yaml`.

* Selecting a project or a context in the filter panel shows the categories of ContextSwitcher that name it.
* Switching to a task of a category with `project:` in ContextSwitcher, or a change of its context (the environment profile that the screens or the override chose), sets the projects and contexts of the filter of koppter; the other criteria, the view and the window stay as they are.
* A change that came from the other application is not sent back.
* Without a running koppter, the next start shows what ContextSwitcher sent last.
