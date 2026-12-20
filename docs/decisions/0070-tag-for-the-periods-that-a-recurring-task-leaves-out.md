---
status: accepted
date: 2026-12-20
decision-makers: Oliver Kopp
---

# Tag for the Periods That a Recurring Task Leaves Out

`adr~recurrence-except~1`

Needs: dsn

## Context and Problem Statement

The preparation of a weekly lecture recurs with `rec:+1w`, but not in the lecture-free times around Christmas or Pentecost, and not after the last day of the lectures.
Several tasks share these times, one for each lecture of a week.
How does a recurring task leave out such days and end its series?

## Considered Options

* A tag `except:` that names periods defined in `koppter.yml`
* A tag with the days themselves, such as `except:2026-12-24..2027-01-06`
* A tag `until:` with the last day of the series
* Entries of `ice_recur.txt`, one per span of lectures, with a start and an end

## Decision Outcome

Chosen option: "A tag `except:` that names periods defined in `koppter.yml`", because the times of a semester are written once for all its tasks, and the task keeps `rec:`, so that it is shown ahead of its day and `exp:` moves with it.
A period without its last day ends a series, so that no tag `until:` is needed.

### Consequences

* Good, because a change of the lecture-free times is one line of `koppter.yml`.
* Good, because the tag names what is left out in words that the user chose.
* Bad, because other todo.txt tools do not know the tag, and add the occurrences in the periods as well.
* Bad, because a name that `koppter.yml` does not define leaves out nothing; the check of the file reports it.

## Pros and Cons of the Options

### A tag with the days themselves, such as `except:2026-12-24..2027-01-06`

* Good, because the task holds all it needs.
* Bad, because the same days are repeated in every task of a semester and have to be changed in all of them.

### A tag `until:` with the last day of the series

* Good, because the end of a series is plain to read.
* Bad, because it leaves out no break in the middle.

### Entries of `ice_recur.txt`, one per span of lectures, with a start and an end

* Good, because the format of the add-on has a start and an end already.
* Bad, because an entry adds its task only on its day and with fixed dates, so that the task is not shown ahead of its day and `exp:` cannot move with it.
