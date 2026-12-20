package io.github.koppor.koppter.todotxt

import kotlinx.datetime.LocalDate

/**
 * @param removed the open tasks that were taken out, in the order of the file
 * @param skipped the open recurring tasks that were replaced by a later occurrence, in the order of the file
 */
data class Expired(val file: TodoFile, val removed: List<Task>, val skipped: List<Task> = emptyList())

/**
 * Takes the open tasks out of the file whose last day, the tag `exp:`, lies before [today].
 * A task with `rec:` is replaced in its line by its next occurrence that has not expired, so that its series goes on.
 * A completed task stays: it was done, and the archive moves it later.
 * A task that stands for an item of Outlook or a TODO of LaTeX stays as well, as the item would show up again without its line.
 *
 * @return `null` if no task has expired
 */
// [impl->dsn~expiry~1]
// [impl->dsn~expired-occurrence~1]
fun expire(file: TodoFile, today: LocalDate, periods: Periods = Periods.NONE): Expired? {
    val removed = mutableListOf<Task>()
    val skipped = mutableListOf<Task>()
    val lines = file.lines.mapNotNull { line ->
        val task = line.takeIf { it.isNotBlank() }?.let(Task::parse) ?: return@mapNotNull line
        val expired = !task.completed && task.expires.let { it != null && it < today } &&
            task.tag(Task.OUTLOOK) == null && task.tag(Task.LATEX) == null
        if (!expired) return@mapNotNull line
        val next = task.nextUnexpired(today, periods)
        (if (next == null) removed else skipped) += task
        next?.toLine()
    }
    return if (removed.isEmpty() && skipped.isEmpty()) null else Expired(file.copy(lines = lines), removed, skipped)
}

/** The first later occurrence whose last day is not before [today]; `null` without a `rec:` tag or when the series ends in one of the [periods]. */
private fun Task.nextUnexpired(today: LocalDate, periods: Periods): Task? {
    var next = nextOccurrence(today, periods) ?: return null
    while (next.expires!! < today) {
        val later = next.nextOccurrence(today, periods) ?: return null
        // A plain recurrence counts from today each time: with a last day long before the due date, it never catches up.
        if (later.expires!! <= next.expires!!) break
        next = later
    }
    return next
}
