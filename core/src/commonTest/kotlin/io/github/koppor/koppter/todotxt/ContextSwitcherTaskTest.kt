package io.github.koppor.koppter.todotxt

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ContextSwitcherTaskTest {
    private val today = LocalDate(2026, 12, 23)

    // [utest->dsn~context-switcher-create~1]
    @Test
    fun theLinksMoveAndTheRestOfTheTaskStays() {
        val task = Task.parse("(B) Review \"groups\" ([PR 12](https://github.com/a/b/pull/12)) see (https://example.org/x). anchor://outlook/folder/AB?v=1 +Work @desk due:2026-12-24 ol:qxI onenote:https://d.docs/W.one#Page&end note:k3f.md")
        val (kept, created) = task.movedToContextSwitcher(today)

        assertEquals("(B) Review \"groups\" (PR 12) see +Work @desk due:2026-12-24 ol:qxI note:k3f.md", kept.toLine())
        assertEquals("2026-12-23-review-groups-pr-12-see", created.name)
        assertEquals(
            """
            ---
            title: "Review \"groups\" (PR 12) see"
            status: suspended
            remote: devbox
            note: "onenote:https://d.docs/W.one#Page&end"
            browser:
              urls:
                - url: "https://github.com/a/b/pull/12"
                  title: "PR 12"
                - url: "https://example.org/x"
                - url: "anchor://outlook/folder/AB?v=1"
                - url: "anchor://outlook/message/AB12?v=1"
                  title: "Review \"groups\" (PR 12) see"
            ---

            # Notes

            Created on 2026-12-23.
            """.trimIndent() + "\n",
            created.text(ContextSwitcherCategory("jabref", remote = listOf("remote: devbox"))),
        )
    }

    // [utest->dsn~context-switcher-create~1]
    @Test
    fun aTaskKeepsADescriptionWhenItIsNothingButALink() {
        assertEquals("https://example.org/x +Work", Task.parse("https://example.org/x +Work").movedToContextSwitcher(today).first.toLine())
        assertEquals("Travel expenses", Task.parse("onenote:https://d.docs/W.one#Travel%20expenses&end").movedToContextSwitcher(today).first.toLine())
        assertEquals("2026-12-23", Task.parse("Ü").movedToContextSwitcher(today).second.name)
        assertFalse("browser:" in Task.parse("Call").movedToContextSwitcher(today).second.text(ContextSwitcherCategory("a")))
    }

    // [utest->dsn~context-switcher-create~1]
    @Test
    fun theConfigurationOfACategoryNamesItsProjectAndItsRemotes() {
        val text = "---\nproject: +papers>survey\nremote: devbox  # ssh\nremote-windows: \"me@box\"\n# remote: old\n---\n\nremote: no key\n"
        assertEquals(ContextSwitcherCategory("p", "papers>survey", listOf("remote: devbox  # ssh", "remote-windows: \"me@box\"")), contextSwitcherCategory("p", text))
        assertEquals(ContextSwitcherCategory("p"), contextSwitcherCategory("p", null))
        assertEquals(ContextSwitcherCategory("p"), contextSwitcherCategory("p", "---\n# nothing set\n---\n"))
        assertNull(contextSwitcherCategory("reviews", "---\nauto:\n  query: \"x\"\n---\n"))
        assertEquals("C:\\Users\\me\\tasks", contextSwitcherTasksDirectory("wsPort: 1\ntasksDir: C:\\Users\\me\\tasks\nhosts: []\n"))
        assertNull(contextSwitcherTasksDirectory("wsPort: 1\n"))
    }
}
