# Recurring tasks

## Which mechanism

| The user says | Mechanism | Why |
| --- | --- | --- |
| "again two weeks after I did it", "every three months or so" | `rec:` on the task | The interval counts from the completion, and there is one open task at a time. |
| "every Monday", "on the 1st and the 15th", "the last Friday of the month" | `ice_recur.txt` | The calendar decides, whether or not the last one is done. |
| "every month on the 1st, but only once the last one is paid" | `rec:+1m` on the task | The `+` counts from the previous due date, not from the completion. |
| "lunch at 12 on working days", "training every Tuesday at 18:30" | `ice_recur.txt`, with `at:` and `dur:` in the task | koppter keeps that time free on the days to come. |

If it is not clear which one is meant, ask: "Does the next one start counting when you finish this one, or does it come on fixed days?"

## The tag `rec:`

A task with `rec:` needs a due date, from which the next one is computed:

```text
Descale the coffee machine @home due:2026-11-20 rec:3m
```

| Unit | Meaning | Example |
| --- | --- | --- |
| `d` | days | `rec:3d` |
| `b` | business days, Monday to Friday | `rec:b` |
| `w` | weeks | `rec:2w` |
| `m` | months | `rec:m` |
| `y` | years | `rec:1y` |

Without an amount it is one unit.
`rec:1w` counts from the day of completion; `rec:+1w` counts from the previous due date, however late the task was completed.

koppter adds the next task when the user completes the current one in koppter.
When completing such a task by hand, add the next one as well: the same line with the next due date; a threshold date moves along and keeps its distance to the due date.

A task that is of no use after its day, such as preparing a weekly lecture, also gets that day as `exp:`: if it is still open afterwards, koppter moves it on to the next occurrence.
Without `exp:` it stays overdue until it is done, which is right for what still has to be done late.

```text
Prepare the lecture +Teaching due:2026-11-20 exp:2026-11-20 rec:+1w
```

Breaks, such as the lecture-free times of a semester, are periods of `koppter.yml` that the task names with `except:`; a period without end, `2027-01-16..`, ends the series:

```text
Prepare the lecture +Teaching due:2026-11-20 exp:2026-11-20 rec:+1w except:lecture-free
```

## The file `ice_recur.txt`

It lies next to the todo.txt file, with that fixed name.
One entry per line:

```text
[@start] [@@end] timing - task
```

The part after ` - ` is the task exactly as koppter adds it to the todo.txt file, so it follows the rules for a task line.

| Entry | Adds the task |
| --- | --- |
| `daily - (A) Check the mail` | every day |
| `weekly ; day Monday - (B) Plan the week` | every Monday |
| `weekly ; day Friday, Sunday - Empty the bins` | every Friday and Sunday |
| `weekly ; day Monday, Tuesday, Wednesday, Thursday, Friday - Stand-up @work` | every working day |
| `@2026-11-02 weekly 2 ; day Thursday - Put out the paper bin` | every second Thursday, counted from the week of 2026-11-02 |
| `monthly ; day_of_month 1, 15 - Check the account` | on the 1st and the 15th of every month |
| `monthly ; day_of_month -1 - Send the time sheet` | on the last day of every month |
| `monthly ; day_of_week Friday => -1 - Back up the photos` | on the last Friday of every month |
| `monthly ; day_of_week Tuesday => 1, 3 - Team meeting` | on the first and the third Tuesday of every month |
| `@2026-03-01 monthly 3 - Read the meters` | every three months on the day of the start date |
| `@2026-01-04 yearly - Renew the membership` | every year on 4 January |
| `yearly ; month_of_year March, September - Change the tires` | on the 1st of March and of September |
| `@2026-06-01 @@2026-08-31 daily - Water the garden` | every day from 1 June to 31 August 2026 |
| `weekly ; day Monday, Tuesday, Wednesday, Thursday, Friday - Lunch at:12:00 dur:45m` | every working day, planned from 12:00 to 12:45 |
| `weekly ; day Tuesday - Training @sport at:18:30 dur:1h30m` | every Tuesday, planned from 18:30 to 20:00 |

Rules:

* The timing starts with `daily`, `weekly`, `monthly` or `yearly`, optionally followed by an interval: `weekly 2`.
* Restrictions follow, each separated by ` ; ` with a blank on both sides: `day`, `day_of_month`, `day_of_week`, `day_of_year`, `month_of_year`.
* Days and months are English names or numbers; for days of the week, 0 is Sunday.
  A negative number counts from the end.
* The timing and the task are separated by ` - ` with a blank on both sides.
* A line that starts with `#` is a comment; use comments to group the entries as the file already does.

## Pitfalls

* **An interval above one needs a start date.**
  Without `@start`, intervals count from 2018-01-01, so `weekly 2` falls on weeks the user does not expect.
  Use the first day on which the task is to appear.
  The weeks of an interval run from Monday to Sunday: `weekly 2 ; day Friday, Sunday` gives a Friday and the Sunday after it.
* **No date in the task of an entry.**
  The task is added as it is written, so `due:2026-12-01` in an entry gives every occurrence that same date.
  Leave dates out; the day it appears is the day it is meant for.
* **No `rec:` in the task of an entry.**
  The two mechanisms would both add tasks.
* **A task is not added while an open one with the same text exists.**
  That keeps tasks from piling up, and it means two entries must not have the same task text.
* **koppter runs the schedules once a day, while it is open.**
  An entry written today whose day is today may not give its task today.
  If the user expects the task now, also append it to the todo.txt file; koppter does not add it a second time.
* **What recurs at a time of the day goes here, not to `rec:`.**
  The tags `at:` and `dur:` in the task of an entry give it its time: "lunch from 12:00 to 12:45 on working days" is the entry in the table above.
  koppter plans that time on the later days of the entry as well, which it cannot do for a task with `rec:`.
  The time does not belong into the timing of the entry, which knows days only.

## Check

After editing `ice_recur.txt`, read each new line again against the rules above: the separators with their blanks, English names, a start date for intervals.
koppter marks a line it does not understand in its editor of scheduled tasks (the calendar button in the top bar) and skips it, so a wrong line fails silently until the user looks there.
Tell the user to open that editor once: it shows for each entry the next day on which it adds its task.
