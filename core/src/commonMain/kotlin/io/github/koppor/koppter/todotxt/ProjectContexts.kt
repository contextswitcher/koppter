package io.github.koppor.koppter.todotxt

/**
 * The contexts that the [tasks] of the [project] carry, the one on the most tasks first, at most [limit].
 * Open and completed tasks count, and so does a task of a project below the [project].
 * Of contexts on equally many tasks, the one that comes first in [tasks] comes first.
 */
// [impl->dsn~edit-related-names~2]
fun contextsUsedWith(tasks: List<Task>, project: String, limit: Int): List<String> =
    tasks.filter { task -> task.projects.any { it.isWithin(project) } }
        .flatMap { it.contexts.distinct() }
        .groupingBy { it }.eachCount()
        .entries.sortedByDescending { it.value }
        .take(limit)
        .map { it.key }
