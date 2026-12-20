# Configuration

## Links of projects and contexts

A project, a context or a hashtag has a link of its own, for example to the section of a notebook that holds its material.
*Links of projects and contexts* in the settings takes one link per line as `label = link`, the label with its sign:

```text
+Fair = contextswitcher://switch-category/fair
@phone = onenote:https://example.org/Notebook/Numbers.one
#someday = https://example.org/ideas
```

* A right click on the label, at a task or in the filter panel, offers *Open link*.
  On a touch screen, a long press on the label in the filter panel does.
* The link is of any kind that the device opens: an address of the web, a link of OneNote, or a link of ContextSwitcher.
  `contextswitcher://switch-category/<name>` switches to a category there and opens its note, as the tag `cs:` does for a single task.
* A project or a context below another one, such as `+Fair>Booth`, has the link of that one unless it has its own.
* The links are kept in `koppter.yml` and are therefore the same on every device that synchronizes the file ([decision 0035](decisions/0035-links-of-projects-and-contexts-in-the-configuration-file.md)).
  A link to a program that a device does not have is reported as not opened there.

## Defaults for new tasks

The dialog of a new task starts with the priority C and the due date of the next weekend, the Sunday of the next week.
*New task* in the settings changes that:

```text
priority = C
due = next weekend
```

* `priority` takes a priority by its letter or by its [name](views.md#names-for-priorities), such as `3`.
* `due` takes a day as the menu of the due date names it (`today`, `tomorrow`, `this weekend`, `in three days`, `next weekend`, `in two weeks`, `in a month`) or an interval from today, such as `10d`.
* A line that is left out is not set, and without lines a new task starts empty.
* The values are kept in `koppter.yml` under the key `new-task` and are therefore the same on every device that synchronizes the file.
  A `todo.txt` file without the files next to it starts a new task empty.
* A task that is shared to the application on Android has what its [share action](android.md#sharing-to-koppter-on-android) states instead.

## Projects of contexts

*Projects of contexts* in the settings takes one context per line as `@context = +project +project`:

```text
@errands = +Fair
@home = +Garden
@weekend = +Garden
```

`koppter.yml` keeps them under the key `context-projects`, each context with the list of its projects, both without their sign:

```yaml
context-projects:
  errands:
    - Fair
  home:
    - Garden
  weekend:
    - Garden
```

* A project that is added to a task in its dialog, with a click on its name or typed into the field next to the names, adds these contexts to the task.
  A context added this way is removed like any other; it comes back only when the project is added again.
* A project below another one, such as `+Fair>Booth`, brings the contexts of that one as well.
* A project typed into the description brings no contexts.
* The former key `project-contexts`, which maps `"+Fair": "@errands"`, is still read; saving the projects of contexts moves its entries to `context-projects`.
* A project named here, or under *Links of projects and contexts*, is offered in the dialog of a task and in completions before a task carries it.
* Among the names that the dialog offers, a project of a context that the task has is shown in the color of a context, and a context of one of its projects that the task lacks in the color of a project.
  Up to three contexts that the other tasks of one of its projects carry most often are shown the same way, so that a project needs no entry here for its usual context to be offered.
  These are only shown, not added.
  A list that would hide such a name behind *More…* starts open.
* The contexts are kept in `koppter.yml` and are therefore the same on every device that synchronizes the file.
