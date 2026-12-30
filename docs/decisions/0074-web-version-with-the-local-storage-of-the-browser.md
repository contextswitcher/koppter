---
status: accepted
date: 2026-12-30
decision-makers: Oliver Kopp
---

# The Web Version Is the Same Application with the Local Storage of the Browser

`adr~web-version-with-local-storage~1`

Needs: dsn

## Context and Problem Statement

Somebody who wants to try koppter, or who sits at a computer where nothing can be installed, needs a version that runs in a browser.
A page has no access to the files of the device, and git over SSH is out of its reach.
How is koppter offered in a browser, and where are the tasks kept?

## Considered Options

* Compose Multiplatform for WebAssembly, with the files in the local storage of the browser
* Compose Multiplatform for WebAssembly, with a server that keeps the files
* A web application of its own in HTML and TypeScript

## Decision Outcome

Chosen option: "Compose Multiplatform for WebAssembly, with the files in the local storage of the browser", because the shared code compiles for it as it is and no server has to be run.

The page is published next to the documentation on GitHub Pages.
The user takes the `todo.txt` file in by choosing it, and downloads it alone or with the files next to it.

### Consequences

* Good, because every screen of the desktop is there, without a second code base.
* Good, because the tasks do not leave the browser.
* Bad, because the tasks are not synchronized, and are lost when the data of the site is cleared.
* Bad, because the page loads about 14 MB before compression, and draws on a canvas, where the browser finds no text on the page.
* Bad, because the local storage holds about 5 MB.

## Pros and Cons of the Options

### Compose Multiplatform for WebAssembly, with a server that keeps the files

* Good, because the tasks are the same on all devices.
* Bad, because a server needs accounts, and koppter needs none.

### A web application of its own in HTML and TypeScript

* Good, because the page is small and behaves as other pages do.
* Bad, because all screens, the planner and the parser are written and maintained twice.
