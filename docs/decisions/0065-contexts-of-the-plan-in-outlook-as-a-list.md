---
status: accepted
date: 2026-12-02
decision-makers: Oliver Kopp
---

# Contexts of the Plan in Outlook as a List

`adr~outlook-plan-contexts~1`

Needs: dsn

## Context and Problem Statement

A computer at the office and one at home each write the plan to their own Outlook.
The blocks of office work belong to the calendar of the office, those of chores to that of home.
How does the configuration say which blocks go to which Outlook?

## Considered Options

* A list of contexts, each with the contexts below it
* Glob patterns over the contexts, such as `@off*`
* Regular expressions over the contexts
* A filter expression, as the columns of the board have it

## Decision Outcome

Chosen option: "A list of contexts", because contexts are hierarchical, so `@office` already takes `@office>meetings`, and a list reads as the contexts that the user assigns anyway.

### Consequences

* Good, because it matches contexts as the filter does.
* Bad, because a task without a context goes to no calendar that has a list.

## Pros and Cons of the Options

### Glob patterns over the contexts, such as `@off*`

* Good, because one pattern takes contexts of similar names.
* Bad, because the hierarchy already groups what belongs together, and a pattern takes unrelated contexts by accident.

### Regular expressions over the contexts

* Bad, because they are hard to read in a configuration file and give nothing a list with hierarchy does not.

### A filter expression, as the columns of the board have it

* Good, because the syntax is known from the board.
* Bad, because its terms all have to match, so it cannot say "one of these contexts".
