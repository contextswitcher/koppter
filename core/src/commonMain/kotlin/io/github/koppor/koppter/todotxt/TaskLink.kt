package io.github.koppor.koppter.todotxt

/**
 * The link to one task that refers to a page of OneNote or to a page of the web, or to any task by its description alone:
 * [oneNote] is the key of the page of OneNote (see [oneNoteKey]), or empty for a link by [url],
 * the address that the line of the task or its note holds; [text] is the description of the task when the link was made.
 * With neither a page nor an address, [text] alone names the task.
 */
data class TaskLink(val oneNote: String, val text: String, val url: String = "") {
    /** The value that a filter shows the tasks of the link with. */
    val key: String get() = url.ifEmpty { oneNote }.ifEmpty { text }

    /** Whether the link names its task by the description alone. */
    val byText: Boolean get() = url.isEmpty() && oneNote.isEmpty()

    /** Whether the task has a tag `onenote:` for the page of this link, or holds its address in its line or in [note], the text of its note. */
    // [impl->dsn~task-link-url~1]
    fun refersTo(task: Task, note: () -> String? = { null }): Boolean =
        if (url.isEmpty()) task.oneNoteLinks().any { oneNoteKey(it).equals(oneNote, ignoreCase = true) }
        else holdsUrl(task.toLine()) || note()?.let(::holdsUrl) == true

    // A trailing slash is the same page; AnchorHub sends the address as the task or its note writes it.
    private fun holdsUrl(text: String) = webAddresses(text).any { text.substring(it).trimEnd('/') == url.trimEnd('/') }

    /**
     * The items whose task the link names: of those that refer to its page, the ones with its text,
     * or all of them when none has the text, as the task may have been edited since the link was made.
     * [note] gives the text of the note of a task, which a link by address also searches.
     * A link by the description alone has no such fallback.
     */
    // [impl->dsn~task-link~1]
    // [impl->dsn~task-link-text~1]
    fun <T> find(items: List<T>, note: (Task) -> String? = { null }, task: (T) -> Task): List<T> {
        if (byText) {
            val named = items.filter { task(it).description == text }
            // The completed occurrences of a recurring task have the description of the open one, which is the one that is meant.
            return named.filterNot { task(it).completed }.ifEmpty { named }
        }
        val candidates = items.filter { item -> task(item).let { refersTo(it) { note(it) } } }
        return candidates.filter { task(it).description == text }.ifEmpty { candidates }
    }
}

private val TASK_LINK = Regex("^koppter:(?://)?task/?\\?(.*)$", RegexOption.IGNORE_CASE)

// OneNote writes the braces as they are; a program that passed the link on may have encoded them.
private val PAGE_ID = Regex("[?&]page-id=(?:\\{|%7B)([0-9A-Fa-f-]+)(?:\\}|%7D)", RegexOption.IGNORE_CASE)

private const val LINK_ONENOTE = "onenote"
private const val LINK_TEXT = "text"
private const val LINK_URL = "url"

/**
 * The key of the page that a link of OneNote leads to: the GUID of its `page-id`, which stays when the page or its section is renamed or moved,
 * or the whole link for one without it.
 */
// [impl->dsn~task-link~1]
fun oneNoteKey(link: String): String = PAGE_ID.find(link)?.groupValues?.get(1) ?: link

/** The values of the tags `onenote:` of the task, the links without their scheme, each once. */
fun Task.oneNoteLinks(): List<String> = tags.filter { it.first == Task.ONENOTE && it.second.isNotEmpty() }.map { it.second }.distinct()

/** The link to the task from the page of OneNote that [oneNote], the value of one of its tags `onenote:`, leads to. */
// [impl->dsn~task-link~1]
fun taskLink(task: Task, oneNote: String): String =
    "koppter://task?$LINK_ONENOTE=${encoded(oneNoteKey(oneNote))}&$LINK_TEXT=${encoded(task.description)}"

/** The link to the task by its description; `null` for a task without one. */
// [impl->dsn~task-link-text~1]
fun taskLink(task: Task): String? = task.description.ifEmpty { null }?.let { "koppter://task?$LINK_TEXT=${encoded(it)}" }

/**
 * The link to a task that a text is, such as `koppter://task?onenote=…&text=…`, `koppter://task?url=…` or `koppter://task?text=…`;
 * `null` if it is none or names no task.
 */
// [impl->dsn~task-link~1]
// [impl->dsn~task-link-url~1]
// [impl->dsn~task-link-text~1]
fun taskLinkOf(link: String): TaskLink? {
    val query = TASK_LINK.matchEntire(link.trim())?.groupValues?.get(1) ?: return null
    val values = linkValues(query)
    val text = values.lastOrNull { it.first == LINK_TEXT }?.second.orEmpty()
    values.lastOrNull { it.first == LINK_ONENOTE }?.second?.let { return TaskLink(it, text) }
    values.lastOrNull { it.first == LINK_URL }?.second?.let { return TaskLink("", text, it) }
    return TaskLink("", text).takeIf { text.isNotEmpty() }
}

/** A link on a page of OneNote back to a task that refers to the page: [note] is the link of OneNote with its scheme, [url] that of [taskLink]. */
data class Backlink(val note: String, val label: String, val url: String, val done: Boolean)

/**
 * The links back from the pages of OneNote to the tasks that refer to them, one per task and page: the tasks of the file,
 * and the completed tasks of [archived], the lines of `done.txt`, so that archiving a task does not take its link away.
 * A task that is in both, after an archiving that failed halfway, counts once.
 */
// [impl->dsn~onenote-backlinks~1]
fun backlinks(tasks: List<Task>, archived: List<Task>): List<Backlink> =
    (tasks + archived.filter { it.completed }).flatMap { task ->
        task.oneNoteLinks().map { link ->
            Backlink("${Task.ONENOTE}:$link", task.description.ifEmpty { Task.oneNotePage(link) ?: "Task" }, taskLink(task, link), task.completed)
        }
    }.distinctBy { it.note to it.url }
