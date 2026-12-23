---
status: accepted
date: 2026-12-23
decision-makers: Oliver Kopp
---

# Tasks of ContextSwitcher Are Created as Files

`adr~context-switcher-task-files~1`

Needs: dsn

## Context and Problem Statement

The user creates a task of ContextSwitcher from a task of koppter, in a category to choose.
How does koppter learn the categories and create the task?

## Considered Options

* Read and write the files of ContextSwitcher
* A new link `contextswitcher://create`

## Decision Outcome

Chosen option: "Read and write the files of ContextSwitcher", because ContextSwitcher documents its files as the way for other programs to create a task, and koppter knows the id of the new task at once.

### Consequences

* Good, because it works without a change of ContextSwitcher and while it is not running.
* Good, because a failure to write is known before the links leave the task of koppter.
* Bad, because koppter depends on the format of the files and on the way ContextSwitcher names them.

## Pros and Cons of the Options

### A new link `contextswitcher://create`

* Good, because the format of the files stays inside ContextSwitcher.
* Bad, because a link gives no answer: koppter would neither know the categories nor the id of the new task, nor whether it was created.
