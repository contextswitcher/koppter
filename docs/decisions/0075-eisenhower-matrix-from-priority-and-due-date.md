---
status: accepted
date: 2026-12-30
decision-makers: Oliver Kopp
---

# The Eisenhower Matrix Is Derived from the Priority and the Due Date

`adr~matrix-from-priority-and-due-date~1`

Needs: dsn

## Context and Problem Statement

The board is to show the Eisenhower matrix, as Super Productivity does: tasks by whether they are important and whether they are urgent.
The todo.txt format states neither.
What makes a task important, and what makes it urgent?

## Considered Options

* The priority and the due date
* The hashtags `#important` and `#urgent`
* Four columns by filter in `koppter.yml`

## Decision Outcome

Chosen option: "The priority and the due date", because existing files then fill the matrix without a new notation, as for the most important tasks ([decision 0009](0009-no-notation-for-most-important-tasks.md)).

The priorities A and B are important, as a new task has the priority C by default.
A task is urgent if its due date or its deadline is at most three days away or has passed, which is where the list marks a due date as near.

### Consequences

* Good, because a task becomes urgent by itself as its due date comes closer.
* Good, because a move in the matrix changes a priority or a date that every other view and the plan use as well.
* Bad, because a task without due date is never urgent.
* Bad, because the border between B and C is fixed, also for a file that uses the priorities in another way.

## Pros and Cons of the Options

### The hashtags `#important` and `#urgent`

* Good, because the user decides about each task, and Super Productivity works that way.
* Bad, because the hashtags repeat what the priority and the due date say and may contradict them.
* Bad, because nobody removes or adds `#urgent` when time passes.

### Four columns by filter in `koppter.yml`

* Good, because the user chooses the borders.
* Bad, because a filter has no *or*: a task without due date, or one without priority, would need a negated comparison, and a column with one takes no tasks.
* Bad, because the one set of columns by filter would be used up by the matrix.
