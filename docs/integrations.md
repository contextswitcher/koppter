# Integration with applications

| Application | What koppter does with it |
| --- | --- |
| [Outlook](outlook.md) | Shows flagged mails and tasks in the list, plans around the appointments, and writes the plan into the calendar |
| [OneNote](onenote.md) | Opens the page of a task, and shows a link back to the task on the page |
| [ContextSwitcher](contextswitcher.md) | Creates the task that holds the working context, and shares the filter |
| [Other programs and web pages](links.md) | Open koppter with a filter or a task through a link `koppter://` |

## AnchorHub

koppter reaches Outlook and OneNote through [AnchorHub](https://github.com/contextswitcher/anchorhub), on Windows only.
Install it in `%LOCALAPPDATA%\Programs\AnchorHub`.

If an AnchorHub lacks a command that koppter needs, koppter reports it as too old where the action failed, such as in the plan dialog.
Its latest release then replaces the file `ankd.exe` in that directory.
