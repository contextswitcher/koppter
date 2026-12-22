# Health of the contexts

The view *Overview* tells how each part of your life or work is doing, before you look at a single task.
Each context has a tile with a dot: green if nothing is due, yellow if a task is due, red if one is overdue.
The cleaning application Tody shows the rooms of a home in a similar way; here, a tile stands for whatever your contexts stand for.

![Overview with one tile per context](screenshots/overview.png)

## Tiles

The switch *Overview* above the tasks, or Ctrl+7, shows one tile per context of the outermost level instead of the tasks.
A tile counts the open tasks of the context and of the contexts below it, and its dot tells the state of the most urgent one.
The tasks without context have a tile of their own.

| Dot | Text | Meaning |
| --- | --- | --- |
| Green | *Nothing due* | No task is due today or overdue |
| Yellow | *1 due now* | A task is due today, or its due date has passed and its [deadline](format.md#deadline-next-to-the-due-date) has not |
| Red | *1 overdue* | The due date of a task has passed, or its deadline where it has one |

The images show the palette Nord; another palette has its own colors.

The switches below the views show the tiles *by project* or *by hashtag* instead: one tile per project of the outermost level with the projects below it, or one per hashtag.
A tile of a project tells if the project, or one below it, has [no next action](getting-things-done.md).
The filter panel applies to the overview as it does to the list.

## Tasks of a tile

A click on a tile lists its tasks, the most urgent first and those without due date last.
The bar of a task fills up as its due date comes closer, and the text below it tells the days that are left.
A task without due date has no bar.

![Tasks of a context with bars that show their urgency](screenshots/overview-context.png)

The bar starts at the first of these days that the task has:

1. its start date (`t:`)
2. its creation date
3. for a [recurring task](format.md#recurring-tasks), one interval before the due date: a week before it with `rec:1w`
4. two weeks before the due date

## Recurring tasks

Chores that come back suit this view, such as those of a home with one context per room:

```text
Clean the shower @bathroom due:2026-11-14 rec:1w
Descale the kettle @kitchen due:2026-12-01 rec:2m
Water the plants @livingroom due:2026-11-13 t:2026-11-10 rec:3d
```

Ticking a task off adds its [next occurrence](format.md#recurring-tasks) with a new due date, and the dot of the tile is green again if nothing else is due.
With `rec:1w`, the week counts from the day on which the task was done, so a chore that was done late is not due again too early.

The bar of such a task covers one interval: with `rec:1w`, it is empty a week before the due date and full on that day.
A start date hides the task from the overview until that day, unless the filter panel shows tasks before their start date.
