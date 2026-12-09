---
status: accepted
date: 2026-12-09
decision-makers: Oliver Kopp
---

# Projects of a Context as a YAML List

`adr~context-projects-as-yaml-lists~1`

Needs: dsn

## Context and Problem Statement

The key `project-contexts` of `koppter.yml` mapped each project to its contexts in one string, such as `"+PROG1": "@Teaching"`.
A user who edits the file by hand groups the projects by context, writes the same context once per project, and types the signs `+` and `@` that the key already implies.
How does the configuration state which projects belong to a context?

## Considered Options

* A key `context-projects` that maps each context to a YAML list of its projects, without signs
* A key `contexts` with one map per context, whose entry `projects` holds the list
* A key `context-projects` that maps each context to its projects in one string, as `project-contexts` does

## Decision Outcome

Chosen option: "A key `context-projects` that maps each context to a YAML list of its projects", because the name of the key says what the lists hold, and the file reads as the user groups the projects anyway.
The list is read by the library kaml, as the reader of koppter takes one level only; the rest of the file keeps that reader, which writes back what it does not change.

### Consequences

* Good, because a context is written once and a name has no sign and needs no quotes.
* Good, because the file holds no string that koppter splits at blanks or commas.
* Bad, because the application depends on a YAML library for one key.
* Bad, because a further property of a context needs a key of its own.

## Pros and Cons of the Options

### A key `contexts` with one map per context, whose entry `projects` holds the list

* Good, because a context can take further properties below it.
* Bad, because each context needs a line `projects:` that says nothing as long as it is the only property.

### A key `context-projects` that maps each context to its projects in one string, as `project-contexts` does

* Good, because the reader of koppter takes it without a library.
* Bad, because the projects are split from a string, and a long string of projects is hard to edit by hand.
