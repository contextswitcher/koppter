---
status: accepted
date: 2026-12-02
decision-makers: Oliver Kopp
---

# Accounts of Outlook per Computer in the Configuration

`adr~outlook-accounts-per-host~1`

Needs: dsn

## Context and Problem Statement

The accounts of Outlook that planning reads and writes were settings of a device.
A user who plans on a computer at the office and on one at home, each with an Outlook of its own, set them on each computer, and a phone did not show which computer reads Outlook at all.
Where are the accounts of Outlook kept?

## Considered Options

* In `koppter.yml`, by the name of the computer
* In `koppter.yml`, once for all computers
* In the settings of each device

## Decision Outcome

Chosen option: "In `koppter.yml`, by the name of the computer", because each computer keeps its own accounts, they are synchronized with the todo.txt file, and a device without Outlook can name the computers that read it.

### Consequences

* Good, because the setup of all computers stands in one file under version control.
* Good, because the settings of a device still count until its first save, so nothing is lost on an update.
* Bad, because a renamed computer loses its entry until the settings are saved on it again.
* Bad, because the names of the accounts, often email addresses, go into the repository of the todo.txt file.

## Pros and Cons of the Options

### In `koppter.yml`, once for all computers

* Good, because it is the simplest key.
* Bad, because the Outlook of the office and that of home have different accounts.

### In the settings of each device

* Good, because no account name leaves the device.
* Bad, because no other device knows which computers read Outlook.
