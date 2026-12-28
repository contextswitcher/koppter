---
status: accepted
date: 2026-12-27
decision-makers: Oliver Kopp
---

# The Checkbox of OneNote Makes a Paragraph a Task

`adr~onenote-checkbox~1`

## Context and Problem Statement

The user keeps lists of open points in OneNote and wants to see them next to the tasks of the file, and to give them deadlines and priorities there, as for the items of Outlook ([decision 0039](0039-outlook-through-anchorhub.md)).
The lists are not uniform: a bullet of the first level is a task on one page and only a heading, such as *READ*, on another; the bullets below it are steps of one task or tasks of their own.
About 75 pages of the user are named as such lists and have about 2400 bullets of the first level, of which about 50 paragraphs carry a checkbox.
Which paragraphs of OneNote are tasks?

## Considered Options

* Each paragraph with the checkbox of OneNote, the tag *To Do*, at any level
* Each bullet of the first level
* Each bullet at any level
* One task per page

## Decision Outcome

Chosen option: "Each paragraph with the checkbox of OneNote, the tag *To Do*, at any level", because only the user knows which bullets are tasks, and the checkbox says it where the bullet stands.

A large project is one task: its bullet gets the checkbox, and the bullets below it stay notes in OneNote.

### Consequences

* Good, because the list of koppter grows only by what the user marks.
* Good, because the checkbox holds whether the task is done, so completing works in both directions.
* Good, because koppter does not have to change the pages to mark the tasks.
* Bad, because the user has to mark the bullets, with Ctrl+1 for a selection of them.
* Bad, because many a checkbox in old notes was never ticked off: a sample of 1063 of 4513 pages had 98 open ones, so the user has to select the notebooks that koppter reads.

## Pros and Cons of the Options

### Each bullet of the first level

* Good, because the lists appear without any preparation.
* Bad, because headings become tasks and the tasks below them do not.
* Bad, because one page alone brings 248 tasks.

### Each bullet at any level

* Good, because no task is missed.
* Bad, because remarks and links below a task become tasks, and that page brings more than 500.

### One task per page

* Good, because the tag `onenote:` ([decision 0055](0055-tag-for-a-page-of-onenote-with-its-link-as-copied.md)) already does this.
* Bad, because a single point of a list cannot get a deadline.
