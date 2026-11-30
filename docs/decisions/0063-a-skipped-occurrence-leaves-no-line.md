---
status: accepted
date: 2026-11-30
decision-makers: Oliver Kopp
---

# A Skipped Occurrence Leaves No Line

`adr~skipped-occurrence~1`

Needs: dsn

## Context and Problem Statement

An occurrence of a recurring task is sometimes not done on purpose: the cleaning falls out this week, the review of a day without work is not needed.
Completing it gives stars to a member of a family and counts it as done; deleting a task with `rec:` ends its series, as the next occurrence is added only on completion.
todo.txt knows two states, open and completed with a leading `x`; other lists, such as the checklists of JabRef, have more, such as `[/]` for "not applicable".
How does koppter record that an occurrence is skipped?

## Considered Options

* No line: the task with `rec:` becomes its next occurrence, the task of `ice_recur.txt` is removed
* A completed line with a tag, such as `x 2026-11-30 Sweep the floor skipped:1`
* A mark of its own at the start of the line, such as `/ Sweep the floor`

## Decision Outcome

Chosen option: "No line", because the file stays readable for every todo.txt tool, the task comes back as it would after completion, and in a git repository the commit *Skip task* records what was skipped.

### Consequences

* Good, because no tool counts a skipped occurrence as done.
* Good, because the archive of completed tasks holds only what was done.
* Bad, because without git nothing records that an occurrence was skipped.

## Pros and Cons of the Options

### A completed line with a tag, such as `x 2026-11-30 Sweep the floor skipped:1`

* Good, because the line records the skip in the file.
* Bad, because every other todo.txt tool counts it as done, and koppter would have to leave it out of the stars, the ranking and the statistics.

### A mark of its own at the start of the line, such as `/ Sweep the floor`

* Good, because it states a third state as JabRef does.
* Bad, because todo.txt has no such state: other tools read `/` as the start of the text of an open task, which then stays open.
