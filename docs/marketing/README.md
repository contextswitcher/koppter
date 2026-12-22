# Presenting koppter

This directory holds what presents koppter to people who do not know it yet: the texts below and the [homepage](index.html).
The texts here may advertise, which the other documents do not.
Each statement is still one that the [documentation](../index.md) backs, and a feature that changes there changes here.

## Whom it is for

* People who keep their tasks in a `todo.txt` file, or want them in plain text, and miss a plan for the day and the week.
* People who plan with an application such as SkedPal and want their tasks and their plan in files of their own.
* People who use git and agents and want both to work on their tasks.

## In one line

For the description of the repository and for a listing, which allow about 80 characters:

> Plan the tasks of your todo.txt into your week. For Android and the desktop.

## In one sentence

> koppter plans the tasks of a `todo.txt` file into the free times of your week and keeps the plan as a text file next to it.

## In one paragraph

> koppter is a to-do application for Android, Windows, Linux and macOS that keeps your tasks in a plain `todo.txt` file.
> Each task tells how long it takes, time maps tell when you do which kind of work, and your calendars tell when you are busy.
> From these, koppter gives every open task a time and shows the result as an agenda and as a week.
> The plan is a text file as well, and with git every change of your tasks and every plan is a commit that you can read.
> There is no account and no server, and koppter is free and open source.

## What to say, and what backs it

| Statement | Backed by |
| --- | --- |
| Your tasks stay a text file that other tools read | [Goals](https://github.com/contextswitcher/koppter#goals) |
| Every task gets a time between your appointments | [Planning](../planning.md), [Calendars](../planning.md#calendars) |
| A due date that would be missed comes before a higher priority | [Planning](../planning.md) |
| You say when you do which kind of work | Time maps, budgets and minimums in [Planning](../planning.md) |
| You can read what the planner did | `calendar.txt` and one commit per plan in [Planning](../planning.md) |
| Phone and desktop stay in step without a service | [Synchronization](../synchronization.md) |
| It works without a connection and without an account | [Files](../files.md), [Synchronization](../synchronization.md) |
| You see how each part of your life is doing | [Health of the contexts](../overview.md) |
| It covers Getting Things Done | [Getting Things Done](../getting-things-done.md) |
| Agents and scripts can write your tasks | [Skills for agents](../skills.md), [Checking a file](../files.md#checking-a-file) |
| A family shares one calendar of tasks | [Family calendar](../family-calendar.md) |

## What not to say

* That koppter uses artificial intelligence: the planner follows the rules that the documentation states.
* That koppter synchronizes with a calendar of Google or iCloud: it reads a calendar from its published address, and it writes the plan to `calendar.ics` and, on Windows, into the calendar of Outlook.
* That there is an application for iOS or for the web.
* That a task has tasks below it.
* More about SkedPal than the [comparison](../related-work.md#skedpal) states, which names what koppter lacks as well.

## Words

The words are those of the documentation: *plan* for what the planner writes, *schedule* only for the entries of `ice_recur.txt`, and *time map*, *barrier* and *limit* as defined in [Planning](../planning.md).

## Homepage

[index.html](index.html) is one file without scripts.
It asks no other server for anything: the fonts are those of the system, and the images are the screenshots in [docs/screenshots](../screenshots), which the documentation shows as well.

* To look at it, open the file in a browser.
* The site of the documentation serves it at <https://contextswitcher.github.io/koppter/marketing/>.
* The colors are those of the palette Nord, which the screenshots show.
