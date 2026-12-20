package io.github.koppor.koppter.todotxt

import kotlinx.datetime.LocalDate

/**
 * Makes a task of a text that another application shares, such as the link of an article.
 *
 * The [template] is a line in todo.txt syntax: `{}` stands for the shared text, which is put in front without it.
 * A due or threshold date may be an interval from the day of sharing: `{} @research>reading due:2w dur:1h`.
 * A priority at the start, `(B) {}`, is the priority of the task; without one, it is [DEFAULT_PRIORITY].
 * Anywhere else, as in `{} (B)`, it is text of the task, which [problem] tells.
 */
// [impl->dsn~share-actions~1]
data class ShareAction(val title: String, val template: String) {
    /** What the template does other than it was probably meant; `null` if there is nothing to tell. */
    val problem: String?
        get() {
            val misplaced = MISPLACED_PRIORITY.find(template)?.value?.trim() ?: return null
            val rest = template.replace(MISPLACED_PRIORITY, "").trim()
            val corrected = if (PRIORITY in rest) rest else "$misplaced $rest"
            return "$misplaced becomes text of the task, as it is not at the start. Write: $title = $corrected"
        }

    fun task(shared: String, today: LocalDate): Task {
        val text = shared.trim().replace(WHITESPACE, " ")
        val priority = PRIORITY.find(template)
        val rest = priority?.let { template.substring(it.range.last + 1) } ?: template
        // The body is set directly: shared text that starts like a priority or a date is not read as one.
        val task = Task(
            priority = priority?.groupValues?.get(1)?.single() ?: DEFAULT_PRIORITY,
            body = if (PLACEHOLDER in rest) rest.replace(PLACEHOLDER, text) else "$text $rest".trim(),
        )
        return listOf(Task.DUE, Task.THRESHOLD, Task.DEADLINE).fold(task) { result, key ->
            val date = result.tag(key)?.let { Query.date(it, today) } ?: return@fold result
            result.withTag(key, date.toString())
        }
    }

    companion object {
        /** Shared tasks have not been looked at yet, so they rank below the tasks entered by hand, which start at C. */
        const val DEFAULT_PRIORITY = 'D'
        private const val PLACEHOLDER = "{}"
        private val PRIORITY = Regex("^\\(([A-Z])\\)(\\s+|$)")
        private val MISPLACED_PRIORITY = Regex("\\s+\\([A-Z]\\)(?=\\s|$)")
        private val WHITESPACE = Regex("\\s+")

        /** Reads the actions: one per line as `title = template`; lines without a title are skipped. */
        fun parse(text: String): List<ShareAction> = text.lines().mapNotNull { line ->
            val title = line.substringBefore('=', "").trim()
            if (title.isEmpty()) null else ShareAction(title, line.substringAfter('=').trim())
        }
    }
}

private val MARKDOWN_IMAGE = Regex("!\\[[^\\]]*]\\(<?([^)>\\s]+)>?\\)")

/**
 * The files next to a note that its Markdown text shows as images, in the order of the text.
 * Only a plain file name counts: an address is not a file of the storage, and a path could lead out of the directory of the notes.
 */
// [impl->dsn~note-images~1]
fun noteImages(note: String): List<String> =
    MARKDOWN_IMAGE.findAll(note).map { it.groupValues[1] }.filter { name -> name.none { it in ":/\\" } && name != ".." }.distinct().toList()

/** A name for a new image of the note: the name of the note with the first number that is not [taken]. */
// [impl->dsn~note-images~1]
fun imageName(noteName: String, taken: (String) -> Boolean): String =
    generateSequence(1) { it + 1 }.map { "${noteName.substringBeforeLast('.')}-$it.jpg" }.first { !taken(it) }

private val ONENOTE_LINKS = Regex("(?<!onenote:)(https?://\\S+)\\s+(onenote:\\S+)")

/**
 * The text with each link to a page as OneNote copies it, the address for the web and the one for the program on two lines,
 * turned into a Markdown list of two links.
 */
// [impl->dsn~onenote-links~1]
fun oneNoteLinks(text: String): String = ONENOTE_LINKS.replace(text) { match ->
    val (web, desktop) = match.destructured
    // A parenthesis would end the link, so such an address stands in angle brackets.
    fun destination(address: String) = if ('(' in address || ')' in address) "<$address>" else address
    // A list starts on a line of its own.
    val lead = if (match.range.first == 0 || text[match.range.first - 1] == '\n') "" else "\n"
    "$lead- [OneNote Desktop](${destination(desktop)})\n- [OneNote Web](${destination(web)})"
}
