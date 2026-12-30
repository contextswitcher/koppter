package io.github.koppor.koppter.storage

import kotlinx.datetime.LocalDateTime
import java.nio.file.Files
import java.util.zip.ZipFile
import kotlin.io.path.deleteExisting
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ZipTest {
    // [utest->dsn~web-import~1]
    @Test
    fun anArchiveOfJavaAndOneOfItsOwnAreRead() {
        val files = mapOf("tasks/todo.txt" to "Blumen für Oma\n".repeat(30), "tasks/notes/größe.md" to "")
        val compressed = java.io.ByteArrayOutputStream().also { out ->
            java.util.zip.ZipOutputStream(out).use { zip ->
                zip.setComment("A comment")
                zip.putNextEntry(java.util.zip.ZipEntry("tasks/"))
                for ((path, text) in files) {
                    zip.putNextEntry(java.util.zip.ZipEntry(path))
                    zip.write(text.encodeToByteArray())
                }
            }
        }.toByteArray()
        fun read(bytes: ByteArray) = zipEntries(bytes).associate { entry ->
            entry.path to entry.checked(if (entry.deflated) java.util.zip.InflaterInputStream(entry.data.inputStream(), java.util.zip.Inflater(true)).readBytes() else entry.data).decodeToString()
        }
        assertEquals(files, read(compressed))
        val own = zipOf(files.mapValues { it.value.encodeToByteArray() }, LocalDateTime(2026, 12, 30, 17, 5))
        assertEquals(files, read(own))

        own[60] = (own[60] + 1).toByte()
        assertFailsWith<IllegalArgumentException> { read(own) }
        assertFailsWith<IllegalArgumentException> { zipEntries(compressed.copyOf(100)) }
    }

    // [utest->dsn~web-export~1]
    @Test
    fun javaReadsTheArchive() {
        val files = mapOf("todo.txt" to "Blumen für Oma\n", "notes/größe.md" to "", "koppter.yml" to "board: {}\n".repeat(50))
        val file = Files.createTempFile("koppter", ".zip")
        try {
            file.writeBytes(zipOf(files.mapValues { it.value.encodeToByteArray() }, LocalDateTime(2026, 12, 30, 17, 5, 42)))
            ZipFile(file.toFile()).use { zip ->
                // Reading an entry to its end checks its CRC.
                assertEquals(files, zip.entries().asSequence().associate { it.name to zip.getInputStream(it).readBytes().decodeToString() })
                assertEquals("2026-12-30T17:05:42", zip.getEntry("todo.txt").timeLocal.toString())
            }
            java.util.zip.ZipInputStream(Files.newInputStream(file)).use { zip ->
                assertEquals(files.keys.toList(), generateSequence { zip.nextEntry }.onEach { zip.readBytes() }.map { it.name }.toList())
            }
        } finally {
            file.deleteExisting()
        }
    }
}
