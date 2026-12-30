package io.github.koppor.koppter.storage

import io.github.koppor.koppter.todotxt.Task
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Reads and writes the export of the web application TaskFlow, version 1: https://taskflow.pluto-han.workers.dev */
// [impl->dsn~taskflow-json~1]
object TaskFlow {
    private const val DONE_FILE = "done.txt"
    private val PRIORITIES = mapOf('A' to "high", 'B' to "medium", 'C' to "low")
    private const val DIGITS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"

    private fun JsonObject.text(key: String) = (this[key] as? JsonPrimitive)?.contentOrNull.orEmpty()
    private fun JsonObject.flag(key: String) = (this[key] as? JsonPrimitive)?.booleanOrNull == true
    private fun JsonObject.number(key: String) = (this[key] as? JsonPrimitive)?.intOrNull
    private fun JsonElement?.objects() = (this as? JsonObject)?.values.orEmpty().filterIsInstance<JsonObject>()

    /** The todo.txt file, the archive and the notes for an export, by their path. */
    fun import(json: String, today: LocalDate): Map<String, ByteArray> {
        val root = runCatching { Json.parseToJsonElement(json.removePrefix("\uFEFF")) as JsonObject }.getOrNull()
        require(root != null && root.number("version") == 1 && root["tasks"] is JsonObject) { "The file is no export of TaskFlow (version 1)" }
        val folders = root["folders"].objects().associateBy { it.text("id") }
        // A folder that contains itself ends the path.
        fun path(id: String, below: Set<String> = emptySet()): List<String> = folders[id]?.takeIf { id !in below }
            ?.let { path(it.text("parent_id"), below + id) + it.text("name").trim().replace(Regex("[\\s>]+"), "-") }.orEmpty().filter(String::isNotEmpty)

        val tasks = root["tasks"].objects().sortedBy { it.text("sort_key") }
        val numbers = mutableMapOf<String, Int>()
        val waits = (root["edges"] as? JsonArray).orEmpty().filterIsInstance<JsonObject>().map { it.text("before_id") to it.text("after_id") }.distinct()
        waits.forEach { (_, after) -> numbers.getOrPut(after) { numbers.size + 1 } }

        val files = mutableMapOf<String, ByteArray>()
        val lines = mutableListOf<String>()
        val archive = mutableListOf<String>()
        for (source in tasks) {
            val title = source.text("title").split(Regex("\\s+")).filter(String::isNotEmpty).joinToString(" ")
            if (title.isEmpty()) continue
            val id = source.text("id")
            val due = source.text("due")
            val scheduled = source.text("scheduled_date")
            // The time of a task is one on the day it is due; a plan for another day has no counterpart.
            val at = source.number("scheduled_start_min")?.takeIf { scheduled.isNotEmpty() && (due.isEmpty() || due.startsWith(scheduled)) }
            val minutes = source.number("estimate_min") ?: source.number("scheduled_duration_min")
            val done = source.text("status") in listOf("done", "dropped")
            val marks = listOfNotNull(
                "dropped".takeIf { source.text("status") == "dropped" },
                "paused".takeIf { source.flag("paused") },
                "archived".takeIf { source.flag("archived") && !done },
            )
            val project = path(source.text("folder_id")).joinToString(">")
            var task = Task(body = listOfNotNull(title, "+$project".takeIf { project.isNotEmpty() }).plus(marks.map { "#$it" }).joinToString(" "))
                .copy(priority = PRIORITIES.entries.firstOrNull { it.value == source.text("priority") }?.key)
            fun tag(key: String, value: String?) {
                if (value != null) task = task.withTag(key, value)
            }
            tag(Task.DUE, (if (at != null && due.isEmpty()) scheduled else due.take(10)).takeIf { Task.parseDate(it) != null })
            tag(Task.BY, due.drop(11).take(5).takeIf { Task.parseTime(it) != null })
            tag(Task.THRESHOLD, source.text("start_date").takeIf { Task.parseDate(it) != null })
            tag(Task.AT, at?.takeIf { it in 0..<24 * 60 }?.let(::time))
            tag(Task.DURATION, minutes?.takeIf { it > 0 }?.let { Task.durationText(it.minutes) })
            tag(Task.ID, numbers[id]?.toString())
            for ((_, after) in waits.filter { it.first == id }) task = task.copy(body = "${task.body} ${Task.PARENT}:${numbers[after]}")
            source.text("description").takeIf(String::isNotBlank)?.let { text ->
                val name = "taskflow-${files.size + 1}.md"
                files["$NOTES_DIRECTORY/$name"] = text.encodeToByteArray()
                tag(Task.NOTE, name)
            }
            (if (done && source.flag("archived")) archive else lines) += (if (done) task.complete(today, writeDate = false) else task).toLine()
        }
        fun file(of: List<String>) = of.joinToString("") { "$it\n" }.encodeToByteArray()
        files["todo.txt"] = file(lines)
        if (archive.isNotEmpty()) files[DONE_FILE] = file(archive)
        return files
    }

    /** What TaskFlow has no field for, such as contexts and further projects, stays in the title. */
    @OptIn(ExperimentalUuidApi::class)
    fun export(files: Map<String, ByteArray>, at: Instant, zone: String): String {
        fun tasksOf(name: String) = files[name]?.decodeToString().orEmpty().lines().filter(String::isNotBlank).map(Task::parse)
        val folders = linkedMapOf<List<String>, JsonObject>()
        fun folder(path: List<String>): String = if (path.isEmpty()) "" else folders[path]?.text("id") ?: run {
            val parent = folder(path.dropLast(1))
            val id = Uuid.random().toString()
            folders[path] = buildJsonObject {
                put("id", id)
                put("name", path.last().replace('/', '-'))
                put("parent_id", parent)
                put("sort_key", sortKey(folders.size))
            }
            id
        }

        val tasks = tasksOf("todo.txt").map { it to false } + tasksOf(DONE_FILE).map { it to true }
        val ids = tasks.map { Uuid.random().toString() }
        fun Task.all(key: String) = tags.filter { it.first == key }.map { it.second }
        val edges = tasks.flatMapIndexed { before, (task, _) ->
            task.all(Task.PARENT).flatMap { parent -> tasks.indices.filter { it != before && parent in tasks[it].first.all(Task.ID) } }.distinct().map { before to it }
        }
        val exported = tasks.mapIndexed { index, (task, archived) ->
            val used = mutableSetOf(Task.ID, Task.PARENT)
            fun <T> take(key: String, value: T?): T? = value?.also { used += key }
            val project = task.projects.firstOrNull()
            val due = task.tag(Task.DUE)?.takeIf { Task.parseDate(it) != null }?.let { take(Task.DUE, it) }
            val by = due?.let { task.tag(Task.BY) }?.let(Task::parseTime)?.let { take(Task.BY, it) }
            val minutes = task.tag(Task.DURATION)?.let(Task::parseDuration)?.inWholeMinutes?.toInt()?.takeIf { it in 1..24 * 60 }?.let { take(Task.DURATION, it) }
            val start = if (due == null || minutes == null) null else task.tag(Task.AT)?.let(Task::parseTime)?.let { take(Task.AT, it) }
            val note = task.tag(Task.NOTE)?.let { files["$NOTES_DIRECTORY/$it"] }?.let { take(Task.NOTE, it.decodeToString()) }
            val threshold = task.tag(Task.THRESHOLD)?.takeIf { Task.parseDate(it) != null }?.let { take(Task.THRESHOLD, it) }
            val tags = task.tags.filter { it.first in used }.map { (key, value) -> "$key:$value" }.toSet()
            val title = task.body.split(' ').filterNot { it.isEmpty() || it == "+$project" || it in tags }.joinToString(" ")
            buildJsonObject {
                put("id", ids[index])
                // TaskFlow refuses a file with an empty title.
                put("title", title.ifEmpty { "Untitled" })
                put("folder_id", folder(project?.split('>').orEmpty().filter(String::isNotEmpty)))
                put("description", note.orEmpty())
                put("sort_key", sortKey(index))
                put("status", if (task.completed) "done" else "open")
                task.priority?.let { put("priority", PRIORITIES[it] ?: "low") }
                minutes?.let { put("estimate_min", it) }
                if (start != null) {
                    put("scheduled_date", due)
                    put("scheduled_start_min", start)
                    put("scheduled_duration_min", minutes)
                }
                put("start_date", threshold.orEmpty())
                put("due_from", "")
                put("due", due.orEmpty() + by?.let { "T" + time(it) }.orEmpty())
                put("paused", false)
                put("archived", archived)
            }
        }
        val pretty = Json { prettyPrint = true }
        return pretty.encodeToString(JsonElement.serializer(), buildJsonObject {
            put("version", 1)
            put("exported_at", at.toString())
            put("timezone", zone)
            put("folders", JsonObject(folders.values.associateBy { it.text("id") }))
            put("tasks", JsonObject(exported.associateBy { it.text("id") }))
            put("edges", JsonArray(edges.map { (before, after) -> buildJsonObject { put("before_id", ids[before]); put("after_id", ids[after]) } }))
            put("next_order", JsonObject(emptyMap()))
        })
    }

    private fun time(minutes: Int) = "${"${minutes / 60}".padStart(2, '0')}:${"${minutes % 60}".padStart(2, '0')}"

    /** The keys by which TaskFlow orders and between which it inserts: `a0` to `az`, `b00` to `bzz` and so on, where the letter tells the number of digits. */
    internal fun sortKey(index: Int): String {
        var rest = index
        var digits = 1
        var size = DIGITS.length
        while (rest >= size) {
            rest -= size
            size *= DIGITS.length
            digits++
        }
        return 'a'.plus(digits - 1) + CharArray(digits) { place -> var value = rest; repeat(digits - 1 - place) { value /= DIGITS.length }; DIGITS[value % DIGITS.length] }.concatToString()
    }
}
