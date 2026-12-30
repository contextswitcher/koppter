package io.github.koppor.koppter.storage

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class KeyValueStorageTest {
    private val values = object : KeyValues {
        val texts = mutableMapOf<String, String>()
        override fun get(key: String) = texts[key]
        override fun set(key: String, value: String) { texts[key] = value }
        override fun remove(key: String) { texts.remove(key) }
        override fun keys() = texts.keys.toList()
    }

    private fun import(name: String, text: String) = KeyValueStorage.import(values, name, mapOf("todo.txt" to text.encodeToByteArray()))

    // [utest->dsn~web-import~1]
    @Test
    fun aFolderIsImportedWithoutItsHiddenFilesAndWhatWasExportedComesBack() {
        val image = byteArrayOf(-1, 0, 7)
        val files = mapOf("todo.txt" to "Größe\n".encodeToByteArray(), "notes/a.md" to "Note".encodeToByteArray(), "notes/a-1.jpg" to image)
        val folder = files.mapKeys { "tasks/" + it.key } + mapOf("tasks/.git/config" to image, "other.txt" to image, "tasks/old/todo.txt" to "Old".encodeToByteArray())
        val name = KeyValueStorage.import(values, "backup", folder)
        val storage = KeyValueStorage(values, name)
        assertEquals(files.keys + "old/todo.txt", storage.files().keys)
        assertEquals("Note", storage.readCompanion("notes/a.md"))
        assertContentEquals(image, storage.readCompanionBytes("notes/a-1.jpg"))

        assertFailsWith<IllegalArgumentException> { KeyValueStorage.import(values, "empty", mapOf("readme.md" to image)) }
    }

    // [utest->dsn~web-import~1]
    @Test
    fun aListThatDoesNotFitLeavesNothingBehind() {
        val full = object : KeyValues by values {
            override fun set(key: String, value: String) = if ("notes" in key) error("full") else values.set(key, value)
        }
        assertFailsWith<IllegalStateException> { KeyValueStorage.import(full, "big", mapOf("todo.txt" to byteArrayOf(), "notes/a.md" to byteArrayOf())) }
        assertEquals(listOf(), values.keys())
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

        assertEquals("todo.txt (2)", import("todo.txt", "One\n"))
        assertEquals("todo.txt (3)", import("todo.txt", "Two\n"))
        assertEquals("work.txt", import("work.txt", "Three\n"))
        assertEquals(listOf("Call Mom\n", "One\n", "Two\n"), listOf("todo.txt", "todo.txt (2)", "todo.txt (3)").map { KeyValueStorage(values, it).read() })
    }

    // [utest->dsn~web-export~1]
    @Test
    fun allFilesOfOneListAreExported() {
        KeyValueStorage(values).write("Call Mom\n", "Add task")
        KeyValueStorage.saveSettings(values, Settings())
        val name = import("todo.txt", "One\n")
        val storage = KeyValueStorage(values, name)
        storage.writeCompanion("notes/one.md", "Größe")
        storage.writeCompanionBytes("notes/one-1.jpg", byteArrayOf(-1, 0, 7))

        val files = storage.files()
        assertEquals(listOf("todo.txt", "notes/one-1.jpg", "notes/one.md"), files.keys.toList())
        assertEquals("One\n", files.getValue("todo.txt").decodeToString())
        assertEquals("Größe", files.getValue("notes/one.md").decodeToString())
        assertContentEquals(byteArrayOf(-1, 0, 7), files.getValue("notes/one-1.jpg"))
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
