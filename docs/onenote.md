# OneNote

A task can refer to a page of OneNote, and the page shows a link back to the task.

## Link to a page

1. In OneNote, right-click the page and select *Copy Link to Page*.
2. Paste the link into the description of the task.

The task gets the tag `onenote:` with the link ([decision 0055](decisions/0055-tag-for-a-page-of-onenote-with-its-link-as-copied.md)).
It shows a label with the name of the page instead of the long link, and a click on the label opens the page in OneNote.

## Links back to the tasks

On Windows with OneNote and [AnchorHub](integrations.md#anchorhub), a page of OneNote that a task refers to with the tag `onenote:` shows at its top a link to the task ([decision 0057](decisions/0057-link-to-a-task-by-its-page-of-onenote-and-its-text.md)):

```text
koppter://task?onenote=666AC41B-1C96-448D-AF38-3DEF10279206&text=Call%20the%20dentist
```

* koppter sends the links at its start and after each synchronization; a changed description changes its link, a completed task, also one archived in `done.txt`, has its link struck through, and a deleted task loses its link.
* The link names the page by its `page-id` and the task by its description.
  It opens the edit dialog of the task; when the task was edited since and the page has several tasks, the list shows them.
* The todo.txt file gets no tag for it.
* An AnchorHub without the command is noted in the log, and the pages get no links.
