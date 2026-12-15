---
status: accepted
date: 2026-12-15
decision-makers: Oliver Kopp
---

# An Expired Recurring Task Moves On to Its Next Occurrence

`adr~expired-occurrence~1`

Needs: dsn

## Context and Problem Statement

Some recurring tasks are of no use after their day: the preparation of a lecture that was held stays overdue until the user skips it, week after week.
The tag `exp:` ([decision 0056](0056-tag-for-the-last-day-of-a-task.md)) removes such a task after its last day, but with it the tag `rec:`, so that the series ends.
When does a recurring task that was not done move on by itself, and what is left of the missed occurrence?

## Considered Options

* A task with `rec:` and `exp:` moves on after its last day
* Every task with `rec:` moves on when its due date has passed
* Every task with `rec:` moves on when its next occurrence is due

## Decision Outcome

Chosen option: "A task with `rec:` and `exp:` moves on after its last day", because only the user knows whether a task is still to be done late, and the tag already states that.

As for a skipped occurrence ([decision 0063](0063-a-skipped-occurrence-leaves-no-line.md)), no line is left of the missed one: the line becomes the next occurrence whose last day has not passed, and in a git repository the commit *Skip expired task* records it.

### Consequences

* Good, because a recurring task without the tag never moves on by itself.
* Good, because the next occurrence carries the tag, so that it is written once per series.
* Bad, because the user has to add the tag to each series.
* Bad, because without git nothing records that an occurrence was missed.

## Pros and Cons of the Options

### Every task with `rec:` moves on when its due date has passed

* Good, because it needs no tag.
* Bad, because a task that is still to be done late, such as one with `rec:3m`, disappears for months without a word.

### Every task with `rec:` moves on when its next occurrence is due

* Good, because it needs no tag, and at most one occurrence is open.
* Bad, because a weekly task that is of no use anymore stays overdue for a week.
* Bad, because a task that is completed late, such as paying a rent, loses the occurrence that was not done.
