package io.github.koppor.koppter.storage

import io.github.koppor.koppter.todotxt.ContextSwitcherCategory
import io.github.koppor.koppter.todotxt.ContextSwitcherTask
import io.github.koppor.koppter.todotxt.ContextSwitcherTasks
import io.github.koppor.koppter.todotxt.contextSwitcherCategory
import io.github.koppor.koppter.todotxt.contextSwitcherId
import io.github.koppor.koppter.todotxt.contextSwitcherTasksDirectory
import java.io.IOException
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readText
import kotlin.io.path.writeText

/** The tasks of the ContextSwitcher whose settings are in [directory]: one Markdown file each, in the folder of its category. */
// [impl->dsn~context-switcher-create~1]
class ContextSwitcherFolder private constructor(private val directory: Path) : ContextSwitcherTasks {
    // Read each time, as the user can change the directory while koppter runs.
    private fun tasks(): Path = contextSwitcherTasksDirectory(directory.resolve(SETTINGS).readText())?.let(Path::of) ?: directory.resolve("tasks")

    override fun categories(): List<ContextSwitcherCategory> {
        val tasks = tasks()
        if (!tasks.isDirectory()) throw IOException("The directory of the tasks of ContextSwitcher does not exist: $tasks")
        return tasks.listDirectoryEntries().filter { it.isDirectory() && !it.name.startsWith(".") }.sortedBy { it.name.lowercase() }
            .mapNotNull { folder -> contextSwitcherCategory(folder.name, folder.resolve("CONTEXTSWITCHER.md").takeIf { it.exists() }?.readText()) }
    }

    override fun create(category: ContextSwitcherCategory, task: ContextSwitcherTask): String {
        val folder = tasks().resolve(category.name)
        if (!folder.isDirectory()) throw IOException("ContextSwitcher no longer has the category \"${category.name}\"")
        var name = task.name
        var number = 1
        while (true) {
            try {
                folder.resolve("$name.md").writeText(task.text(category), options = arrayOf(StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE))
                return contextSwitcherId(category, name)
            } catch (_: FileAlreadyExistsException) {
                name = "${task.name}-${++number}"
            }
        }
    }

    companion object {
        private const val SETTINGS = "settings.yaml"

        /** The one of the user with the directory [home]; `null` if ContextSwitcher never ran there. */
        fun of(home: Path): ContextSwitcherFolder? = home.resolve(".contextswitcher").takeIf { it.resolve(SETTINGS).exists() }?.let(::ContextSwitcherFolder)
    }
}
