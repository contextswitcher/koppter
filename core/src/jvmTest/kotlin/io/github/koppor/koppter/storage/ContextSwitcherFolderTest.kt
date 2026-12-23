package io.github.koppor.koppter.storage

import io.github.koppor.koppter.todotxt.ContextSwitcherTask
import kotlin.io.path.createDirectories
import kotlin.io.path.createTempDirectory
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ContextSwitcherFolderTest {
    // [utest->dsn~context-switcher-create~1]
    @Test
    fun aTaskIsWrittenIntoItsCategoryAndNoFileIsOverwritten() {
        val home = createTempDirectory("home")
        assertNull(ContextSwitcherFolder.of(home))
        val tasks = home.resolve("my tasks").createDirectories()
        home.resolve(".contextswitcher").createDirectories().resolve("settings.yaml").writeText("tasksDir: '$tasks'\n")
        tasks.resolve(".git").createDirectories()
        tasks.resolve("TEMPLATE.md").writeText("")
        tasks.resolve("Lehre 2026").createDirectories()
        tasks.resolve("jabref").createDirectories().resolve("CONTEXTSWITCHER.md").writeText("---\nproject: JabRef\n---\n")

        val folder = ContextSwitcherFolder.of(home)!!
        assertEquals(listOf("jabref" to "JabRef", "Lehre 2026" to null), folder.categories().map { it.name to it.project })

        val category = folder.categories().last()
        assertEquals("Lehre%202026/exam", folder.create(category, ContextSwitcherTask("exam") { "first in ${it.name}" }))
        assertEquals("Lehre%202026/exam-2", folder.create(category, ContextSwitcherTask("exam") { "second" }))
        assertEquals("first in Lehre 2026", tasks.resolve("Lehre 2026/exam.md").readText())
        assertEquals("second", tasks.resolve("Lehre 2026/exam-2.md").readText())
    }
}
