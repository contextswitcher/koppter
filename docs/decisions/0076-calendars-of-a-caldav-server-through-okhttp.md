---
status: accepted
date: 2026-12-30
decision-makers: Oliver Kopp
---

# Calendars of a CalDAV Server Are Read and Written with OkHttp

`adr~caldav-through-okhttp~1`

Needs: dsn

## Context and Problem Statement

A calendar counts as busy only if its service publishes it at an address that everybody can read, and the plan reaches a calendar only through Outlook on Windows or by importing `calendar.ics` by hand.
CalDAV, which Nextcloud, Radicale, Fastmail and iCloud speak, reads and writes calendars with a password, on every device.
It needs the HTTP methods `PROPFIND` and `REPORT`, which the HTTP client that desktop and Android share refuses.
How does koppter speak CalDAV, and how does it tell its own events from the others?

## Considered Options

* A small client of its own for the four requests that are needed, on OkHttp
* A library for CalDAV, such as dav4jvm
* The client `java.net.http` on the desktop and another one on Android
* A program next to koppter, such as vdirsyncer, that keeps files and server in step

## Decision Outcome

Chosen option: "A small client of its own for the four requests that are needed, on OkHttp", because one client serves the desktop and Android, and OkHttp has the Apache license 2.0.

The user names the server, the username and the password, and chooses for each calendar found whether its events are busy times, and for one of them that it takes the plan.
An event belongs to koppter if its UID ends with `@koppter`; no other event is changed or deleted.
The account is a setting of the device and not part of `koppter.yml`, which the synchronization passes on.

### Consequences

* Good, because private calendars need no public address, and the plan reaches the calendar of the phone without Outlook.
* Good, because the plan can go into a calendar of its own, which the user hides, shares or deletes as a whole.
* Bad, because the password is kept unencrypted in the settings file, as the secret addresses of calendars are; the file is readable for the user alone, and a password for this application alone limits the damage.
* Bad, because Google asks for OAuth and Microsoft has no CalDAV: both stay with published addresses and Outlook.
* Bad, because a server that accepts HTTP Digest only is not supported.
* Bad, because the tasks are not exchanged as `VTODO`: the todo.txt file stays the only place of the tasks.

## Pros and Cons of the Options

### A library for CalDAV, such as dav4jvm

* Good, because it covers the parts of WebDAV that differ between servers.
* Bad, because it has a weak copyleft license and brings a parser that koppter has already.

### The client `java.net.http` on the desktop and another one on Android

* Good, because the desktop needs no dependency.
* Bad, because two clients are written and tested, one of which no development session runs.

### A program next to koppter

* Good, because koppter holds no password.
* Bad, because it is set up by hand on each computer and does not run on Android.
