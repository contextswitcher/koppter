package io.github.koppor.koppter.storage

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

class TaskFlowTest {
    private val today = LocalDate(2026, 12, 30)

    private fun read(files: Map<String, ByteArray>) = files.mapValues { it.value.decodeToString() }

    // [utest->dsn~taskflow-json~1]
    @Test
    fun anExportOfTaskFlowBecomesTasks() {
        val files = TaskFlow.import(
            """
            {"version":1,"timezone":"Europe/Berlin","next_order":{},
             "folders":{"f1":{"id":"f1","name":"My Work","parent_id":""},"f2":{"id":"f2","name":"Report","parent_id":"f1"},"f3":{"id":"f3","name":"Loop","parent_id":"f3"}},
             "tasks":{
              "t2":{"id":"t2","title":"Send it","folder_id":"f2","sort_key":"a1","status":"open","due":"2027-01-08T14:30","start_date":"2027-01-04"},
              "t1":{"id":"t1","title":"Write  it","folder_id":"f2","sort_key":"a0","status":"open","priority":"high","estimate_min":90,"description":"First\nSecond"},
              "t3":{"id":"t3","title":"Meet","folder_id":"","sort_key":"a2","status":"open","scheduled_date":"2027-01-05","scheduled_start_min":570,"scheduled_duration_min":30},
              "t4":{"id":"t4","title":"Give up","folder_id":"f3","sort_key":"a3","status":"dropped"},
              "t5":{"id":"t5","title":"Old","sort_key":"a4","status":"done","archived":true},
              "t6":{"id":"t6","title":"Wait","sort_key":"a5","status":"open","paused":true,"estimate_min":null}},
             "edges":[{"before_id":"t1","after_id":"t2"}]}
            """,
            today,
        )
        assertEquals(
            listOf(
                "(A) Write it +My-Work>Report dur:1h30m p:1 note:taskflow-1.md",
                "Send it +My-Work>Report due:2027-01-08 dueby:14:30 t:2027-01-04 id:1",
                "Meet due:2027-01-05 at:09:30 dur:30m",
                "x Give up +Loop #dropped",
                "Wait #paused",
            ),
            read(files).getValue("todo.txt").trim().lines(),
        )
        assertEquals("x Old\n", read(files)["done.txt"])
        assertEquals("First\nSecond", read(files)["notes/taskflow-1.md"])
    }

    // [utest->dsn~taskflow-json~1]
    @Test
    fun tasksComeBackFromAnExport() {
        val todo = """
            (A) Write it @desk +Work>Report +Second #deep dur:1h30m p:1 note:taskflow-1.md
            Send it +Work>Report rec:1w due:2027-01-08 dueby:14:30 t:2027-01-04 id:1
            Meet +Home due:2027-01-05 at:09:30 dur:30m
            Call at:10:00
            x Sweep
        """.trimIndent() + "\n"
        val json = TaskFlow.export(
            mapOf("todo.txt" to todo, "done.txt" to "x Old\n", "notes/taskflow-1.md" to "Größe \"x\"\n").mapValues { it.value.encodeToByteArray() },
            Instant.parse("2026-12-30T12:00:00Z"), "Europe/Berlin",
        )
        val back = read(TaskFlow.import(json, today))
        // The project moves behind the text; nothing else does.
        fun words(text: String) = text.trim().lines().map { it.split(' ').sorted() }
        assertEquals(words(todo), words(back.getValue("todo.txt")))
        assertEquals("x Old\n", back["done.txt"])
        assertEquals("Größe \"x\"\n", back["notes/taskflow-1.md"])
    }

    // [utest->dsn~taskflow-json~1]
    @Test
    fun otherFilesAreRefusedAndTheKeysAreInOrder() {
        for (other in listOf("", "[]", "{}", """{"version":2,"tasks":{}}""")) assertFailsWith<IllegalArgumentException> { TaskFlow.import(other, today) }
        val keys = List(5000, TaskFlow::sortKey)
        assertEquals(listOf("a0", "az", "b00", "bzz", "c000"), listOf(0, 61, 62, 62 + 3843, 62 + 3844).map(keys::get))
        assertEquals(keys.sorted().distinct(), keys)
    }
}
