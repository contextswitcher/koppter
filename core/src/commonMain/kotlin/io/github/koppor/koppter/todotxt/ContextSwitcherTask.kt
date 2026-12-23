package io.github.koppor.koppter.todotxt

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlScalar
import io.github.koppor.koppter.outlook.Outlook
import kotlinx.datetime.LocalDate

/** The tasks of ContextSwitcher on this device. The functions read and write files. */
interface ContextSwitcherTasks {
    /** The categories that take a new task, by their names. */
    fun categories(): List<ContextSwitcherCategory>

    /** Creates the task in the category and returns the value of the tag `cs:` for it; a task that exists is never overwritten. */
    fun create(category: ContextSwitcherCategory, task: ContextSwitcherTask): String
}

/** A category of ContextSwitcher: its [name], the todo.txt [project] it stands for, and the [remote] lines of its configuration, which a new task takes over. */
data class ContextSwitcherCategory(val name: String, val project: String? = null, val remote: List<String> = emptyList())

/** A new task of ContextSwitcher: the [name] of its file without extension and the [text] of the file for a category. */
data class ContextSwitcherTask(val name: String, val text: (ContextSwitcherCategory) -> String)

private val FRONTMATTER = Regex("^---\\r?\\n(.*?)^---\\s*$", setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL))

// With the variants for one machine, such as `remote-windows:`, which ContextSwitcher reads in a task as well.
private val REMOTE = Regex("^remote(?:-[^\\s:]+)?:\\s.*$", RegexOption.MULTILINE)

/**
 * The category [name] with its configuration, the text of its `CONTEXTSWITCHER.md` if it has one;
 * `null` for a category that ContextSwitcher fills itself from a search for pull requests.
 */
// [impl->dsn~context-switcher-create~1]
fun contextSwitcherCategory(name: String, configuration: String?): ContextSwitcherCategory? {
    val yaml = configuration?.let { FRONTMATTER.find(it.removePrefix("\uFEFF")) }?.groupValues?.get(1).orEmpty()
    // A configuration that cannot be read still names a category.
    val keys = runCatching { Yaml.default.parseToYamlNode(yaml) as? YamlMap }.getOrNull()
    if (keys?.entries?.keys.orEmpty().any { it.content == "auto" }) return null
    return ContextSwitcherCategory(name, keys?.scalar("project")?.removePrefix("+"), REMOTE.findAll(yaml).map { it.value.trimEnd() }.toList())
}

/** The directory of the tasks that the `settings.yaml` of ContextSwitcher names; `null` if it names none. */
// [impl->dsn~context-switcher-create~1]
fun contextSwitcherTasksDirectory(settings: String): String? = (Yaml.default.parseToYamlNode(settings) as? YamlMap)?.scalar("tasksDir")

private fun YamlMap.scalar(key: String): String? =
    (entries.entries.firstOrNull { it.key.content == key }?.value as? YamlScalar)?.content?.trim()?.ifEmpty { null }

// A Markdown link, or a bare address, which ends before a mark that ends a sentence or closes a bracket around it.
private val MOVED_LINK = Regex("\\[([^\\]]*)]\\(((?:https?|anchor)://[^)\\s]+)\\)|((?:https?|anchor)://\\S*[^\\s.,;:!?)\\]])")

/**
 * This task without the links that go to a task of ContextSwitcher, and that task.
 *
 * The tags `onenote:` and the addresses in the description move.
 * The tag `ol:` stays and its link is copied: without the tag, the item of Outlook would show up as a second task, and completing the task would not reach it.
 */
// [impl->dsn~context-switcher-create~1]
fun Task.movedToContextSwitcher(today: LocalDate): Pair<Task, ContextSwitcherTask> {
    val links = MOVED_LINK.findAll(description).map { it.groupValues[2].ifEmpty { it.groupValues[3] } to it.groupValues[1] }.toList()
    val pages = oneNoteLinks()
    val old = description.split(' ').toSet()
    // Brackets around an address that is gone are no word.
    val words = MOVED_LINK.replace(description) { it.groupValues[1] }.split(' ')
        .filter { word -> word in old || word.any(Char::isLetterOrDigit) }.joinToString(" ")
    val hasText = words.any(Char::isLetterOrDigit)
    val title = if (hasText) words else description.ifEmpty { pages.firstNotNullOfOrNull(Task::oneNotePage) ?: "Task" }

    val mail = tag(Task.OUTLOOK)?.let(Outlook::entryId)?.let { Outlook.anchor(it) to title }
    val addresses = (links + listOfNotNull(mail)).distinctBy { it.first }
    val slug = slug(title)
    val task = ContextSwitcherTask(if (slug.isEmpty()) "$today" else "$today-$slug") { category ->
        buildString {
            appendLine("---")
            appendLine("title: ${quoted(title)}")
            // Nobody works on it yet; switching to it starts its session.
            appendLine("status: suspended")
            category.remote.forEach(::appendLine)
            pages.firstOrNull()?.let { appendLine("note: ${quoted("${Task.ONENOTE}:$it")}") }
            if (addresses.isNotEmpty()) {
                appendLine("browser:")
                appendLine("  urls:")
                for ((url, label) in addresses) {
                    appendLine("    - url: ${quoted(url)}")
                    if (label.isNotBlank()) appendLine("      title: ${quoted(label)}")
                }
            }
            appendLine("---")
            appendLine()
            appendLine("# Notes")
            appendLine()
            // A task of ContextSwitcher has one note.
            pages.drop(1).forEach { appendLine("${Task.ONENOTE}:$it") }
            if (pages.size > 1) appendLine()
            appendLine("Created on $today.")
        }
    }
    return edit(description = title, tags = tags.filterNot { it.first == Task.ONENOTE }) to task
}

/** The value of the tag `cs:` for the task [name] in [category]. */
// [impl->dsn~context-switcher-create~1]
fun contextSwitcherId(category: ContextSwitcherCategory, name: String): String = "${encoded(category.name)}/${encoded(name)}"

private fun quoted(text: String) = "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

private const val SLUG_LENGTH = 60

/** The name of a file for a title, as ContextSwitcher forms it. */
private fun slug(title: String): String {
    val slug = title.lowercase().replace(Regex("\\s+"), "-").replace(Regex("[^a-z0-9._-]"), "").replace(Regex("-{2,}"), "-").trim('-', '.')
    if (slug.length <= SLUG_LENGTH) return slug
    val cut = slug.lastIndexOf('-', SLUG_LENGTH)
    return slug.take(if (cut > SLUG_LENGTH / 2) cut else SLUG_LENGTH).trimEnd('-', '.')
}
