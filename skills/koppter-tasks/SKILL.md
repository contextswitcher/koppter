---
name: koppter-tasks
description: Add or change tasks in a todo.txt file that is used with koppter - todo.txt with projects in levels, contexts, durations, dependencies, notes, recurrence and ice_recur.txt. Use this skill whenever the user wants something remembered, noted or scheduled as a task ("add a todo", "remind me to", "put this on my list", "neue Aufgabe", "Aufgabe eintragen"), and whenever a task is to recur ("every Monday", "jeden Monat", "again two weeks after I did it"), even if koppter or todo.txt is not named but the user keeps their tasks in a todo.txt file.
---

# Tasks for koppter

koppter shows, filters and plans the tasks of a todo.txt file.
The file is the only data store, and the user also reads it in a text editor and in the history of a git repository.
A task that is written well lands in the right area, shows up on the right day and gets a sensible time in the plan; a task that is written carelessly ends up as one of hundreds that nobody finds again.

## Find the file

1. A file the user names, or a `todo.txt` in the working directory, is the one.
2. Otherwise read `todoFile` from the settings of koppter: `~/.config/koppter/settings.properties` (or `$XDG_CONFIG_HOME/koppter`, on Windows `%APPDATA%\koppter`).
3. If that key is empty, the file is `~/todo.txt`.

The files next to it belong to it: `ice_recur.txt` (schedules), `notes/` (notes, and the images that a note shows as `![](k3f-1.jpg)`), `koppter.yml` (configuration), `task-templates.md` (templates of tasks, Markdown: a title `# Templates`, each section `## name` a template, its list items `- …` the tasks, and the lines indented below a task its note), `calendar.txt` (the plan, written by koppter: do not edit it), `done.txt` (the tasks completed more than a week ago, or the days under `archive` in `koppter.yml`, moved there by koppter).

## Find the task of a link

The user may name a task by a link that koppter copied, such as `koppter://task?text=Call%20the%20dentist`.
Decode the value of `text`: it is the description of the task, which is its line without priority, dates, projects, contexts, hashtags and tags.
Take the open task with exactly that description; if there is none or more than one, ask the user which task is meant.
For notes, read the file that its tag `note:` names and add to it; without the tag, create the file and add the tag as the table below describes.

## Read before writing

Look at what the file already uses before adding a line:

```bash
grep -o '@[^ ]*' todo.txt | sort | uniq -c | sort -rn   # contexts
grep -o '+[^ ]*' todo.txt | sort | uniq -c | sort -rn   # projects
```

Reuse an existing context or project instead of inventing a spelling.
The context decides when the task is planned and where it shows in the overview, so `@Errands` next to an existing `@errands` creates a second context without a time map.
The file also shows where the user puts the areas of their work and life, such as research or teaching.
There are two ways, and both are sound:

* Areas as the outermost projects, and contexts for the kind of work or the place: `+research>FirstPaper @writing`.
* Areas as contexts, and projects for the outcomes within them: `+FirstPaper @research`.

Follow what the file does, and read a `README.md` next to it if there is one.
If the file has too few tasks to tell, ask the user once and keep to the answer.
The table below is written for the first way; for the second, the area is the context and the project is the outcome alone.

## The line

```text
(A) Description +Project>level @context #hashtag key:value
```

One task is one line, in this order: priority, description, projects, contexts, hashtags, tags.
koppter writes tasks in that order, so a line written the same way does not change when the user edits the task.

| Part | Use it for | Notes |
| --- | --- | --- |
| Description | What is to be done, starting with a verb | Keep URLs as they are. |
| `+Project` | What the task belongs to: the area, and below it the outcome that ends | Levels with `>`: `+research>FirstPaper`. Reuse the path that the file has for the project; a new outcome goes below the existing project of its area. Leave it out if the task belongs to nothing larger. |
| `@context` | The kind of work or the place: `@reading`, `@phone`, `@errands` | It decides when the task is planned. Usually one; a second one if the task can be done in either way. `@waiting` in addition marks a task that waits for someone: it is not a next action of its project. A context may have levels as well (`@errands>city`): reuse them where the file has them, and do not introduce them. |
| `(A)` | What has to happen this week | `(B)` for what should. Most tasks have none; ask rather than guess. The file holds the letter also when the user names priorities otherwise: the key `priorities` of `koppter.yml` next to the file maps letters to their names, such as `"D": "5"`. |
| `due:2026-12-01` | A deadline that someone else set | Not the day the user would like to do it: the plan finds that day. |
| `deadline:2026-12-10` | The deadline that someone else set, for a task that the user wants to have done earlier | Only when the user names both days: "the report has to be in on the 10th, I want it done by the 1st" is `due:2026-12-01 deadline:2026-12-10`. A deadline at a time of the day is written `deadline:2026-12-10T12:00`, and one that is announced for another place with its offset from UTC, `deadline:2026-12-10T23:59-12:00` for "anywhere on Earth"; the time of a due date stays in `dueby:`. |
| `exp:2026-12-01` | The last day on which the task is of use | Only for what is pointless afterwards: "put out the bins, collection is on Tuesday" is `exp:` on the Tuesday. koppter removes the task the day after if it is still open, or moves it on to its next occurrence if it has `rec:`, and plans it as due on that day unless `due:` says otherwise. |
| `except:lecture-free` | The periods of `koppter.yml`, separated by commas, whose days the next occurrences of a task with `rec:` leave out | Only with `rec:`, and only names that the key `periods` of `koppter.yml` defines, such as `"lecture-free": "2026-12-24..2027-01-06 2027-01-16.."`. A span without end ends the series. |
| `dueby:14:00` | The time of the due date by which the task has to be done | Only next to `due:`: "the slides have to be ready for the call on Monday at 14:00". |
| `t:2027-01-10` | The day from which the task is worth looking at | The task is hidden and not planned before. Use it for "not now" and "some day". |
| `dur:1h30m` | The time the task takes | Without it, the plan assumes half an hour. Give it when the user states it or the task clearly takes longer. |
| `spent:1h30m` | The time that was worked on the task so far | Only when the user says how long they worked on a task that is not done: add it to the value that is there. The plan gives the task the rest of `dur:`, so leave `dur:` as it is. |
| `started:2026-11-19T16:50` | The start of the clock of the task, which runs | Do not add it; koppter writes it. When the user says they stopped working on such a task, add the minutes since then to `spent:` and remove the tag. |
| `stars:3` | The stars that the member of a family gets for completing the task | Only when the user says what a task is worth; a task without the tag is worth one star. |
| `doneby:Ben` | The member of a family who completed a task of several members, such as `Tidy the hallway @Anna @Ben` | When completing such a task for a member who is named; removed when the task is reopened. |
| `tt:30m`, `tt:1h30m/0` | The time that the way to the task takes; the way back counts the same, unless a `/` gives the way there and the way back each | Only when the user states it for a task that takes place somewhere else. The plan keeps it free before and after the task. For several tasks at one place, `tt:1h30m/0` on the first and `tt:0/1h30m` on the last. |
| `map:Evenings` | The time map in which the task is planned | Only when the user names other times for one task than its context has: "read it in the evenings". Use a name from `time-maps` in `koppter.yml`; if the times belong to the kind of work, the context gets the map instead. |
| `after:15:00` | The time of the `t:` day before which the task is not planned | Only when the user says "not before 15:00" for a day: give `t:` of that day as well. koppter writes it when a block is postponed. It has no effect on other days. |
| `at:14:00` | The time of the day at which the task takes place | Only for what has its time: an appointment, lunch, a training. The plan does not move the task. The day is `due:`, else `t:`, else today. `at:end` gives the task the end of the green times of its time map, for the last task of a day such as "prepare the next day". |
| `alarm:on` | The block of the task rings like an alarm clock on Android | Only when the user asks to be reminded or woken ("remind me", "don't let me miss it"), on a task with `at:`. |
| `#hashtag` | A property shared across projects | `#money`, `#quick`. Starts with a letter or a currency sign. `#someday` marks a task that is not decided yet: it is not a next action of its project either. |
| `id:1`, `p:1` | Order between tasks | The task with `id:1` waits for the tasks with `p:1`. Pick a value that the file does not use yet: `grep -o ' id:[^ ]*' todo.txt`. |
| `ol:AAAAAKGyw9Q` | The item of Outlook that the task stands for | Written by koppter together with `#outlook`; keep both as they are. A line with it hides the item of Outlook in koppter, and completing the task marks the item done there. |
| `onenote:https://d.docs.live.net/…/Notes.one#Page&section-id={…}&page-id={…}&end` | The page of OneNote that the task refers to | The link as OneNote copies it, with `onenote:` in front; keep it unchanged. Drop the address of `onedrive.live.com` that OneNote copies with it. koppter puts a link back to the task on that page; it finds the task by the page and its description. |
| `tex:1x2y3z` | The TODO of a LaTeX document that the task stands for | Written by koppter together with `#latex`; keep both as they are. A line with it hides the TODO in koppter; the document is not changed. |
| `note:k3f.md` | Details of several lines | Write them to `notes/k3f.md` (three characters, a name not in use) and name the file in the tag. |

Dates are absolute, `YYYY-MM-DD`: work them out from today's date, and tell the user which date "next Friday" became.

If no existing context fits and the user did not name one, leave the context out and say so.
koppter lists tasks without context in its inbox, where the user gives them one with a few keys; a guessed context plans the task at the wrong times.

Do not put a creation date in front of the description unless the other lines of the file have one: koppter reads that date from the git history.

Give `at:` only when the time is part of the task ("dentist on Friday at 14:00"), together with `due:` for the day and `dur:` for the length.
A time by which something has to be done is no fixed time but a deadline, `due:` with `dueby:`: koppter plans such a task into free times itself, whereas a task with `at:` is not moved when the day gets full.

## Recurring tasks

There are two mechanisms, and choosing the wrong one gives a task that either piles up or never comes back:

* The next one is due only after the current one is done (water the plants, descale the machine): the tag `rec:` on the task.
* It has to appear on certain days whatever happened before (every Monday, the last day of the month): an entry in `ice_recur.txt`.

Read [references/recurrence.md](references/recurrence.md) before writing either; the syntax of `ice_recur.txt` is strict and has pitfalls that are listed there.

## Write

* Append the new line at the end of the file, and end it with a newline.
* Leave every other line as it is: do not sort, reformat or deduplicate.
  koppter writes back unchanged lines byte for byte, other devices merge the file line by line, and the history shows one change per task.
* To change a task, edit its line only.
* Completing a task is best left to koppter, which also adds the next occurrence of a recurring task.
* To skip one occurrence of a recurring task without doing it: for a task with `rec:`, replace its dates in its line by those of the next occurrence; for a task that `ice_recur.txt` adds, delete its line.
  Do not mark it with `x `: that counts it as done.
  If the user asks for it anyway: put `x ` in front, and move a priority to the tag `pri:A` at the end, as the format has no priority for completed tasks.
* In a git repository, do not commit unless the user asks: koppter commits changes made by other programs at its next synchronization.

## Report

Show the lines written, and name what was decided for the user: the project and the context that were chosen or left out, the dates that relative words became, and whether a recurring task went to `rec:` or to `ice_recur.txt`.

## Examples

"Remind me to send the reviewer the revised figures, takes two hours, the journal wants them by 4 December" with an existing `+research>FirstPaper` and `@writing`:

```text
Send the reviewer the revised figures +research>FirstPaper @writing due:2026-12-04 dur:2h
```

"Some day I should look into a new bike", no fitting context, said on 2026-11-13:

```text
Look into a new bike #someday t:2027-01-01
```

"Dentist next Friday at two, takes an hour", said on 2026-11-13:

```text
Go to the dentist @errands due:2026-11-20 at:14:00 dur:1h
```

"The slides have to be ready for the call on Monday at 14:00, two hours of work", said on 2026-11-13:

```text
Prepare the slides for the call @work due:2026-11-16 dueby:14:00 dur:2h
```

"Book the flight once the talk is accepted", where the file has no ids yet:

```text
Book the flight to the conference @work id:1
Wait for the decision on the talk @work @waiting p:1
```
