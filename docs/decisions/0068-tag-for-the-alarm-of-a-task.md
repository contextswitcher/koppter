---
status: accepted
date: 2026-12-19
decision-makers: Oliver Kopp
---

# A Tag Lets the Block of a Task Ring Like an Alarm Clock

`adr~task-alarm-tag~1`

Needs: dsn

## Context and Problem Statement

On Android, the blocks of the priorities set in `koppter.yml` ring like an alarm clock, with *Snooze*; all other blocks get a quiet notification.
An appointment with a fixed time, such as a visit to the dentist at 14:00, is to ring as well, whatever its priority, while other tasks with a fixed time, such as lunch, are not.
How does a task state that its block rings?

## Considered Options

* A tag `alarm:on`, set by a checkbox next to the fixed time in the edit dialog
* Every task with a fixed time rings, with a key in `koppter.yml` to turn it off
* An alarm in the clock application of Android, set through its intent

## Decision Outcome

Chosen option: "A tag `alarm:on`, set by a checkbox next to the fixed time in the edit dialog", because the user decides for each task, and the alarm, its snooze and its sound stay those of the blocks of a priority.

### Consequences

* Good, because a task that recurs by `rec:` or by `ice_recur.txt` keeps the tag, and so its alarm, on later days.
* Good, because sound or vibration only is set for the channel *Plan, alarm* in the settings of Android, as for the priorities.
* Bad, because no other todo.txt program is known to read the tag.
* Bad, because the alarm rings at the start of the block of the task, not at the start of its travel time.

## Pros and Cons of the Options

### Every task with a fixed time rings, with a key in `koppter.yml` to turn it off

* Good, because nothing is added to the todo.txt format.
* Bad, because lunch and a training ring as loudly as an appointment that must not be missed.

### An alarm in the clock application of Android, set through its intent

* Good, because the clock application brings its own snooze and sound.
* Bad, because koppter cannot remove or move that alarm when the task is completed, edited or planned again.
* Bad, because such an alarm has a time of the day but no date.
