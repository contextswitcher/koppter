---
status: proposed
date: 2026-12-27
decision-makers: Oliver Kopp
---

# The Link to its Paragraph Names a Task of OneNote

`adr~onenote-paragraph-link~1`

## Context and Problem Statement

A paragraph of OneNote with a checkbox is shown as a task ([decision 0072](0072-checkbox-of-onenote-makes-a-task.md)) and becomes a line of the todo.txt file when the user changes it, such as by giving it a deadline.
The line has to name the paragraph, also on another computer, so that the paragraph is not shown a second time and completing one completes the other.
How does the line name the paragraph?

The identifiers were compared in OneNote for Windows before and after each change:

| Change | `objectID` of the COM interface | `object-id` with its number in the link | `page-id` in the link |
| --- | --- | --- | --- |
| Paragraph edited, ticked off, moved on its page or to another level | stays | stays | stays |
| Notebook closed and opened again | changes | stays | stays |
| Copy of the notebook at another path | changes | stays | stays |
| Page moved to another section | changes | changes | stays |

## Considered Options

* The tag `onenote:` with the link to the paragraph
* A tag of its own with the `objectID` of the COM interface
* A tag of its own with a hash of the page and the text
* A database with an identity for each paragraph, as the add-in OneMore has for pages

## Decision Outcome

Chosen option: "The tag `onenote:` with the link to the paragraph", because it stays through all changes but one, opens the paragraph as it stands, and needs no new notation.

The paragraph is named by `page-id`, `object-id` and the number after it: paragraphs written together share the `object-id` and differ only in the number.
When the paragraph of a line is gone, the line takes the paragraph of the same page that no line names and that shares at least half of the words, as for a TODO of LaTeX ([decision 0046](0046-a-line-follows-a-changed-todo-of-latex-by-shared-words.md)).
A line without such a paragraph stays as it is, open.

The link back to the task ([decision 0057](0057-link-to-a-task-by-its-page-of-onenote-and-its-text.md)) stands at the end of the paragraph instead of at the top of the page.
A paragraph without a line gets none, so koppter changes only the paragraphs that the user planned there.

### Consequences

* Good, because a link that the user copies in OneNote with *Copy Link to Paragraph* names the paragraph as well.
* Good, because todo.txt holds all that is needed, and no database has to be kept or synchronized.
* Bad, because the line in the file is long, as for every tag `onenote:`.
* Bad, because a page that is moved to another section while the text of a paragraph is rewritten loses the connection.
* Bad, because the copy of a page may share the identifiers with the original; the first of the two paragraphs counts.

## Pros and Cons of the Options

### A tag of its own with the `objectID` of the COM interface

* Good, because the interface takes it without a search.
* Bad, because OneNote assigns it anew when the notebook is opened again.

### A tag of its own with a hash of the page and the text

* Good, because the tag is short.
* Bad, because each change of the text breaks it, and OneNote has a better identifier.

### A database with an identity for each paragraph, as the add-in OneMore has for pages

OneMore keeps a SQLite database with a key of its own for each page and finds a page again by its location, title, time of creation and `page-id`.

* Good, because it can also follow a page whose identifiers all changed.
* Bad, because the database is that of one computer, whereas the todo.txt file is used on several.
* Bad, because OneMore needs it for the search in all pages; koppter reads the notebooks that the user selects, and of these only the ones changed since the last reading.
