---
status: accepted
date: 2026-12-20
decision-makers: Oliver Kopp
---

# The Documentation Site Is Built by Zensical

`adr~documentation-site-with-zensical~1`

Needs: impl

## Context and Problem Statement

The pages in `docs/` are published as a site, built by MkDocs with the theme Material for MkDocs from `mkdocs.yml`.
The makers of that theme develop Zensical as its successor, and MkDocs prints a warning about its version 2 at each build, which the workflow turned off.
Zensical reads `mkdocs.yml` and has a variant `classic` that keeps the appearance of Material for MkDocs.
Which program builds the site?

## Considered Options

* Zensical in the variant `classic`, from the existing `mkdocs.yml`
* Zensical in the variant `modern`
* Stay with MkDocs and Material for MkDocs

## Decision Outcome

Chosen option: "Zensical in the variant `classic`, from the existing `mkdocs.yml`", because a build of all pages gave the same files and nearly the same appearance, the check for broken links and anchors stays, and the configuration is still one that MkDocs reads, so that the way back is a change of the workflow alone.

The header of the site is a copy of the one of the theme in `overrides/partials/header.html`.
It asks for the plugin of the search by both names, `material/search` of Material for MkDocs and `search` of Zensical.

### Consequences

* Good, because the site is built by the program that its makers develop further.
* Good, because `zensical build --strict` stops at a link to an anchor that does not exist, as `mkdocs build --strict` did.
* Bad, because Zensical has the version 0.1.7: a later version may change what a build gives, so the workflow names the version.
* Bad, because the search is the dialog of Zensical, the column at the right is titled *On this page* instead of *Table of contents*, and `sitemap.xml.gz` is no longer written next to `sitemap.xml`.

### Confirmation

The workflow `Documentation` builds the site with `zensical build --clean --strict` and fails on a warning.

## Pros and Cons of the Options

### Zensical in the variant `modern`

* Good, because it is the appearance that Zensical develops further.
* Bad, because the style sheets and the header of this site are written for Material for MkDocs and would have to be adapted.

### Stay with MkDocs and Material for MkDocs

* Good, because nothing changes.
* Bad, because the makers of the theme have turned to Zensical.
