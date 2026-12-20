# Android

## Sharing to koppter on Android

A text that another application shares to koppter, such as the link of an article, becomes a task at once; no screen opens.
*Share actions* in the settings state what the task gets besides the shared text, one action per line as `name = task`:

```text
inbox = {}
reading = {} @research>reading due:2w dur:1h
```

* `{}` stands for the shared text; without it, the shared text stands in front.
* `due:` and `t:` may be relative to the day of sharing: `2w`, `3d`, `tomorrow`.
* A shared task has the priority D, unless the action starts with one of its own: `reading = (B) {} @research>reading`.
  A priority elsewhere, as in `{} (B)`, is added to the text of the task; the settings and the [check of a file](files.md#checking-a-file) point it out.
* From Android 10 on, each action is a target of its own in the share sheet, named as the action; the entry *koppter* applies the first action.
* Until actions are entered, there are the two actions of this example: `inbox` takes the shared text as it is, and `reading` is there to choose in the share sheet.
  An emptied field in the settings means no actions; the shared text alone is then the task.
* The actions are kept in `koppter.yml` next to the `todo.txt` file, so that they can be edited on the desktop.
  They need a `todo.txt` file in the storage of the application or in a git repository, not one of a document provider.
* Words of the shared text that start with `+`, `@` or `#` become projects, contexts and hashtags of the task.

## koppter as the home screen on Android

A device that is to show nothing but the tasks, such as a tablet on a desk, starts into koppter when koppter is its home screen.
*Offer koppter as the home screen of this device*, in the tab *Device* of the settings, makes koppter one of the home apps of the device; after *Save*, Android shows its setting for the home app, where koppter is chosen.

* Without that setting, Android does not list koppter among the home apps.
* *Apps*, next to the settings, lists the other applications of the device with their icons and starts the one that is chosen, such as the one for the lights; the home button returns to koppter.
  The five applications that were started most often from there stand first, above the list of all.
  koppter does not lock the device.
* Whether the screen stays on and whether the device asks for a PIN is set in the settings of Android.
