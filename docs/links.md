# Links to koppter

## Link to a filter

A link in another program, such as a page of OneNote, opens the application with the tasks of a project, a context or a hashtag ([decision 0033](decisions/0033-links-to-the-application-with-a-query.md)):

```text
koppter://filter?project=papers>survey
koppter://filter?context=phone
koppter://filter?hashtag=someday
koppter://filter?project=Fair&context=phone
```

* A right click on the label of a project, a context or a hashtag at a task offers *Copy link*.
  The copied link has signs such as `>` encoded, as `koppter://filter?project=papers%3Esurvey`, so that the other program takes the whole link.
* The link replaces the filter and shows the list.
* A link can name the rest of the filter as well: `not-hashtag=import` leaves tasks out, `priority=A` selects a priority, `text=mom` searches, `show=all` or `show=done` includes completed tasks, and `future=1` those before their start date.
  A project or a context includes those below it.
* If the application is open, its window shows the tasks and comes to the front; no second window opens.
* On Windows and Linux, the installed application registers the links for the current user when it starts, so it has to be started once before the first link works.
  On Linux, this is the hidden desktop entry `koppter-links.desktop` in `~/.local/share/applications`, made the handler of the scheme with `xdg-mime`.
* On macOS, the package declares the links, so they work once the application is installed.
* On Android, the installed application opens the links.

## Link to one task

A right click on a task, or a long press on a touch screen, offers *Copy link*, which copies a link to that task:

```text
koppter://task?text=Call%20the%20dentist
```

* The link opens the edit dialog of the task.
  You can also paste it into a session of Claude that uses the [skill for tasks](skills.md), to name the task that gets a note.
* The link names the task by its description, so it no longer finds the task once you edit the description.
* An open task goes before completed ones of the same description; when several open tasks have it, the list shows them.

## Links from a page of the web

The popup of [AnchorHub](integrations.md#anchorhub) in the browser lists the tasks whose line or note holds the address of the page, each with a link to the task:

```text
koppter://task?url=https%3A%2F%2Fgithub.com%2Fowner%2Frepo%2Fpull%2F1&text=Review%20the%20PR
```

* The link opens the edit dialog of the task whose line or note holds the address; a slash at its end does not count.
* When several tasks hold it and none has the text, the list shows them, with the address as the text of the filter.
