package io.github.koppor.koppter.todotxt

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LinksTest {
    // [utest->dsn~link-titles~1]
    @Test
    fun theTitleOfAPageStaysOneLinkAndAddsNoLabel() {
        assertEquals("Tom & Jerry: (S1) home x: y #42 home", pageTitle("<head><TITLE lang=en>\n Tom &amp; Jerry: [S1] @home x:y #42 &#x2B;home</TITLE>"))
        assertEquals("Café", pageTitle("<title>Caf&#233;</title>"))
        assertNull(pageTitle("<title> </title>"))
        assertNull(pageTitle("<p>no title</p>"))
    }

    // [utest->dsn~link-titles~1]
    @Test
    fun onlyABareAddressBecomesALink() {
        val text = "See [Old](https://example.org/a) https://example.org/a. https://example.org/ab"
        assertEquals(listOf("https://example.org/a", "https://example.org/ab"), bareAddresses(text).map(text::substring))
        assertEquals(
            "See [Old](https://example.org/a) [New](https://example.org/a). https://example.org/ab",
            withLinkTitle(text, "https://example.org/a", "New"),
        )
        assertEquals(listOf(MarkdownLink(4..31, "Old", "https://example.org/a")), markdownLinks(text))
    }

    // [utest->dsn~app-addresses~1]
    @Test
    fun addressesOfOtherProgramsAreFound() {
        val anchor = "anchor://outlook/message/00AB?x-store=00FF&title=Final%20Report&v=1"
        val text = "$anchor, (contextswitcher://task/k3f) onenote:https://example.org/a#b file:///etc/passwd https://example.org/c"
        assertEquals(listOf(anchor, "contextswitcher://task/k3f", "onenote:https://example.org/a#b"), appAddresses(text).map(text::substring))
        assertEquals(listOf("https://example.org/c"), bareAddresses(text).map(text::substring))
        assertEquals("Final Report", anchorTitle(anchor))
        assertNull(anchorTitle("anchor://outlook/message/00AB?v=1"))
        assertNull(anchorTitle("https://example.org/?title=a"))
    }

    // [utest->dsn~app-addresses~1]
    @Test
    fun aMarkdownLinkLeadsToAnotherProgram() {
        val text = "- [OneNote Desktop](<onenote:https://example.org/a(b)c>) [Mail](anchor://outlook/message/00AB?v=1)"
        assertEquals(listOf("onenote:https://example.org/a(b)c", "anchor://outlook/message/00AB?v=1"), markdownLinks(text).map { it.address })
        assertEquals(emptyList(), appAddresses(text) + bareAddresses(text))
    }

    // [utest->dsn~edit-line-links~1]
    @Test
    fun tagsAreFoundWithTheirPlace() {
        val line = "ol:AAAA docs:x cs:jabref/fix due:2026-11-12 (cs:no) cs: onenote:https://example.org/a#b&end"
        val places = tagPlaces(line, setOf("ol", "cs", "onenote"))
        assertEquals(listOf("ol:AAAA", "cs:jabref/fix", "onenote:https://example.org/a#b&end"), places.map { line.substring(it.range) })
        assertEquals(listOf("AAAA", "jabref/fix", "https://example.org/a#b&end"), places.map { it.value })
    }

    // [utest->dsn~folder-links~1]
    @Test
    fun pathsOfFoldersAreFound() {
        val text = "C:\\Users\\me\\2026\\x, (\\\\server\\share) ~/notes. /home/me and/or 1/2 / https://example.org/a"
        assertEquals(listOf("C:\\Users\\me\\2026\\x", "\\\\server\\share", "~/notes", "/home/me"), folderPaths(text).map(text::substring))
    }
}
