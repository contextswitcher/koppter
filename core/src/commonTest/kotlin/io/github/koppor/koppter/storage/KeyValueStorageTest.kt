package io.github.koppor.koppter.storage

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class KeyValueStorageTest {
    private val values = object : KeyValues {
        val texts = mutableMapOf<String, String>()
        override fun get(key: String) = texts[key]
        override fun set(key: String, value: String) { texts[key] = value }
        override fun remove(key: String) { texts.remove(key) }
    }

    // [utest->dsn~web-storage~1]
    @Test
    fun theFileAndTheFilesNextToItAreKeptApart() {
        val storage = KeyValueStorage(values)
        assertEquals("", storage.read())
        assertNull(storage.version())

        storage.write("Call Mom\n", "Add task")
        val version = storage.version()
        storage.writeCompanion("notes/mom.md", "Her number")
        storage.writeCompanionBytes("notes/mom-1.jpg", byteArrayOf(-1, 0, 7))
        assertEquals(version, storage.version())
        assertEquals("Call Mom\n", storage.read())
        assertEquals("Her number", storage.readCompanion("notes/mom.md"))
        assertContentEquals(byteArrayOf(-1, 0, 7), storage.readCompanionBytes("notes/mom-1.jpg"))
        assertNull(KeyValueStorage(values, "other.txt").readCompanion("notes/mom.md"))

        storage.deleteCompanion("notes/mom.md")
        assertNull(storage.readCompanion("notes/mom.md"))

        // As another tab does it.
        KeyValueStorage(values).write("Call Dad\n", "Edit task")
        assertNotEquals(version, storage.version())
    }

    // [utest->dsn~web-storage~1]
    @Test
    fun anImportedFileNeverReplacesAnother() {
        KeyValueStorage(values).write("Call Mom\n", "Add task")

        assertEquals("todo.txt (2)", KeyValueStorage.import(values, "todo.txt", "One\n"))
        assertEquals("todo.txt (3)", KeyValueStorage.import(values, "todo.txt", "Two\n"))
        assertEquals("work.txt", KeyValueStorage.import(values, "work.txt", "Three\n"))
        assertEquals(listOf("Call Mom\n", "One\n", "Two\n"), listOf("todo.txt", "todo.txt (2)", "todo.txt (3)").map { KeyValueStorage(values, it).read() })
    }

    // [utest->dsn~web-storage~1]
    @Test
    fun theSettingsAreThereAgain() {
        assertEquals(Settings(), KeyValueStorage.loadSettings(values))
        val settings = Settings(theme = ColorTheme.TASKFLOW, topCount = 3)
        KeyValueStorage.saveSettings(values, settings)
        assertEquals(settings, KeyValueStorage.loadSettings(values))
    }
}
