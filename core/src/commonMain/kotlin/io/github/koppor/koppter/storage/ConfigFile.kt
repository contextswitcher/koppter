package io.github.koppor.koppter.storage

import io.github.koppor.koppter.plan.PlanConfig
import io.github.koppor.koppter.plan.TimeMaps
import io.github.koppor.koppter.todotxt.BoardColumn
import io.github.koppor.koppter.todotxt.Periods
import io.github.koppor.koppter.todotxt.PriorityNames
import io.github.koppor.koppter.todotxt.Query
import io.github.koppor.koppter.todotxt.ShareAction
import io.github.koppor.koppter.todotxt.Task
import io.github.koppor.koppter.todotxt.dueDays
import io.github.koppor.koppter.todotxt.renameLabel
import io.github.koppor.koppter.todotxt.withAncestors
import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlList
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlScalar
import kotlinx.datetime.LocalDate

/**
 * The configuration that is kept next to the todo.txt file and synchronized with it.
 *
 * It is a YAML file. The key `board-columns` maps the title of each column the user defined to its filter expression:
 *
 * ```yaml
 * board-columns:
 *   "Now": "due:<=today -@waiting"
 *   Waiting: "@waiting"
 * ```
 *
 * The key `share-actions` maps the title of each share action to its template in the same way,
 * and so do the keys `time-maps`, `context-time-maps` and `barriers` for planning.
 * The key `sideline` lists the words, each as a key with an empty value, whose events of the calendars planning ignores.
 * The key `periods` maps a name to days and spans of days, which a recurring task with `except:` leaves out, see [Periods].
 * The key `priorities` maps the letter of a priority to the name it is shown with.
 * The key `links` maps a project, a context or a hashtag, written with its sign, to a link.
 * The key `new-task` holds what a new task starts with, under `priority` and `due`.
 * The key `archive` holds under `days` how many days a completed task stays in the todo.txt file.
 * The key `alarm` holds under `priorities` the priorities whose blocks ring like an alarm clock on Android.
 * The key `context-projects` maps a context to the list of projects whose tasks take it, both without sign;
 * the deprecated key `project-contexts` maps a project, written with its sign, to such contexts, and is converted when they are written.
 * The key `latex` maps a project, written with its sign, to the main file of a LaTeX document, whose TODOs are shown as its tasks.
 * The keys `outlook-calendar` and `outlook-busy-calendars` map the name of a computer to the accounts of Outlook that it plans with, see [outlookAccounts];
 * `outlook-context` to the context that the items of its To-Do list get, and `outlook-plan-contexts` to the contexts whose blocks it writes to Outlook.
 */
// ponytail: reads the subset of YAML that it writes (one line per column, plain or quoted scalars, the escapes \" and \\);
// only the nested key `context-projects` goes through a YAML library (decision 0066).
// [impl->dsn~config-file~1]
object ConfigFile {
    // ponytail: one name for every todo.txt file, so two todo.txt files in one directory share it; derive it from the file name if that matters.
    const val NAME = "koppter.yml"

    private const val BOARD_COLUMNS = "board-columns:"
    private const val SHARE_ACTIONS = "share-actions:"
    const val TIME_MAPS = "time-maps:"
    const val CONTEXT_TIME_MAPS = "context-time-maps:"
    const val BARRIERS = "barriers:"
    const val LIMITS = "limits:"

    /** The words whose events leave their time to planning, each as a key without value. */
    const val SIDELINE = "sideline:"

    /** The named spans of days that a recurring task with `except:` leaves out. */
    const val PERIODS = "periods:"

    fun periods(config: String): Periods = Periods.of(entries(config, PERIODS))
    const val PRIORITIES = "priorities:"
    const val LINKS = "links:"
    const val CONTEXT_PROJECTS = "context-projects:"

    /** Deprecated by [CONTEXT_PROJECTS]: still read, and removed when the contexts of projects are written. */
    const val PROJECT_CONTEXTS = "project-contexts:"
    const val LATEX = "latex:"
    private const val OUTLOOK_CALENDAR = "outlook-calendar:"
    private const val OUTLOOK_BUSY_CALENDARS = "outlook-busy-calendars:"
    const val OUTLOOK_CONTEXT = "outlook-context:"
    const val OUTLOOK_PLAN_CONTEXTS = "outlook-plan-contexts:"
    private const val NEW_TASK = "new-task:"
    private const val ARCHIVE = "archive:"
    private const val ALARM = "alarm:"
    private const val HEADER = "# Configuration of koppter for the todo.txt file in this directory"

    /**
     * The columns of a configuration that does not have the key, so that a new user sees what columns by filter are:
     * the lists of Getting Things Done, as far as a filter tells them.
     */
    val DEFAULT_BOARD_COLUMNS = listOf(
        BoardColumn("Today", "due:<=today -@waiting"),
        BoardColumn("Next", "-@waiting -#someday"),
        BoardColumn("Waiting", "@waiting"),
        BoardColumn("Someday", "#someday"),
    )

    /**
     * The share actions of a configuration that does not have the key: the shared text alone, which the entry of the application
     * in the share sheet applies as the first action, and an example of an action that adds something, for the user to choose.
     */
    val DEFAULT_SHARE_ACTIONS = listOf(ShareAction("inbox", "{}"), ShareAction("reading", "{} @research>reading due:2w dur:1h"))

    /** What a new task starts with in a configuration that does not have the key: a middle priority and the end of the next week. */
    val DEFAULT_NEW_TASK = listOf("priority" to "C", "due" to "next weekend")

    /** The days that a completed task stays in the todo.txt file in a configuration that does not have the key `archive`. */
    const val DEFAULT_ARCHIVE_DAYS = 7

    /**
     * The priorities under `alarm` as `priorities`, such as `A B`; A if the file does not have them.
     * An empty value, `priorities: ""`, means none.
     */
    // [impl->dsn~android-alarm-of-priority-a~1]
    fun alarmPriorities(config: String): Set<Char> =
        (entries(config, ALARM).toMap()["priorities"] ?: "A").filter { it in 'A'..'Z' }.toSet()

    /** The days under `archive` as `days`; the default if the file does not have them or they are not a number of at least 0. */
    // [impl->dsn~archive~2]
    fun archiveDays(config: String): Int = entries(config, ARCHIVE).toMap()["days"]?.toIntOrNull()?.takeIf { it >= 0 } ?: DEFAULT_ARCHIVE_DAYS

    /** What a new task starts with, as `priority` and `due`; the default if the file does not have the key. */
    // [impl->dsn~config-defaults~1]
    fun newTaskDefaults(config: String): List<Pair<String, String>> = block(config, NEW_TASK) ?: DEFAULT_NEW_TASK

    /** Without entries, the key stays, which tells that a new task starts empty. */
    fun withNewTaskDefaults(config: String, defaults: List<Pair<String, String>>): String = withBlock(config, NEW_TASK, defaults, keepEmpty = true)

    /**
     * The task that the dialog of a new task starts with.
     * The priority is given by its name or its letter; the due date by a name of [dueDays], such as `next weekend`,
     * or as a filter gives a date: `tomorrow` or an interval from today, such as `10d`.
     */
    // [impl->dsn~new-task-defaults~1]
    // ponytail: a value that is not understood is left out without a message; report it in the settings when that confuses.
    fun newTask(config: String, today: LocalDate): Task {
        val defaults = newTaskDefaults(config).toMap()
        val priority = defaults["priority"]?.let { name ->
            PriorityNames.of(entries(config, PRIORITIES)).letter(name) ?: name.singleOrNull()?.takeIf { it in 'A'..'Z' }
        }
        val due = defaults["due"]?.ifBlank { null }?.let { day -> dueDays(today).firstOrNull { it.first == day }?.second ?: Query.date(day, today) }
        return Task(body = "").edit(priority = priority).withTag(Task.DUE, due?.toString())
    }

    /** The columns in the order of the file; the default ones if the file does not have the key. */
    // [impl->dsn~config-defaults~1]
    fun boardColumns(config: String): List<BoardColumn> =
        block(config, BOARD_COLUMNS)?.map { (title, expression) -> BoardColumn(title, expression) } ?: DEFAULT_BOARD_COLUMNS

    /**
     * The configuration with the columns replaced; everything else in it stays, except comments between the columns.
     * Without columns, the key stays without entries, which tells that the user wants none instead of the default ones.
     */
    fun withBoardColumns(config: String, columns: List<BoardColumn>): String =
        withBlock(config, BOARD_COLUMNS, columns.map { it.title to it.expression }, keepEmpty = true)

    /** The share actions in the order of the file; the default ones if the file does not have the key. */
    // [impl->dsn~share-actions~1]
    // [impl->dsn~config-defaults~1]
    fun shareActions(config: String): List<ShareAction> =
        block(config, SHARE_ACTIONS)?.map { (title, template) -> ShareAction(title, template) } ?: DEFAULT_SHARE_ACTIONS

    fun withShareActions(config: String, actions: List<ShareAction>): String =
        withBlock(config, SHARE_ACTIONS, actions.map { it.title to it.template }, keepEmpty = true)

    /** The time maps, the time maps of the contexts and the barriers; see [PlanConfig]. */
    // [impl->dsn~plan-configuration~1]
    fun planConfig(config: String): PlanConfig =
        PlanConfig(TimeMaps(entries(config, TIME_MAPS)), entries(config, CONTEXT_TIME_MAPS).toMap(), entries(config, BARRIERS), entries(config, LIMITS))

    /** The entries below the key, in the order of the file. */
    fun entries(config: String, key: String): List<Pair<String, String>> = block(config, key).orEmpty()

    fun withEntries(config: String, key: String, entries: List<Pair<String, String>>): String = withBlock(config, key, entries)

    /**
     * The link of a label, which is written with its sign, such as `+Fair` or `@phone`: its own, or that of the nearest level above it.
     *
     * @param links the entries of the key `links`
     */
    // [impl->dsn~label-links~1]
    fun link(links: Map<String, String>, label: String): String? =
        label.drop(1).withAncestors().asReversed().firstNotNullOfOrNull { links[label.take(1) + it]?.ifBlank { null } }

    /**
     * The contexts that a task takes with the project: those that list the project or a level above it, without their sign.
     *
     * @param contextProjects as [contextProjects] gives them
     */
    // [impl->dsn~project-contexts~2]
    fun contextsOf(contextProjects: List<Pair<String, List<String>>>, project: String): List<String> =
        project.withAncestors().flatMap { level -> contextProjects.filter { level in it.second }.map { it.first } }.distinct()

    /**
     * Each context with its projects, all without sign, in the order of the file; the entries of the deprecated key `project-contexts` follow.
     * A context that has a single project instead of a list has that project.
     */
    // [impl->dsn~project-contexts~2]
    fun contextProjects(config: String): List<Pair<String, List<String>>> {
        val own = blockLines(config, CONTEXT_PROJECTS)?.let { lines ->
            // A malformed key gives no contexts rather than a configuration that cannot be opened.
            runCatching { Yaml.default.parseToYamlNode((listOf(CONTEXT_PROJECTS) + lines).joinToString("\n")) }.getOrNull()
        }.let { (it as? YamlMap)?.entries?.values?.singleOrNull() as? YamlMap }?.entries.orEmpty().map { (context, projects) ->
            context.content to when (projects) {
                is YamlList -> projects.items.mapNotNull { (it as? YamlScalar)?.content }
                is YamlScalar -> listOf(projects.content)
                else -> emptyList()
            }
        }
        val deprecated = entries(config, PROJECT_CONTEXTS).flatMap { (project, contexts) ->
            contexts.split(' ', ',').filter { it.isNotEmpty() }.map { it.removePrefix("@") to listOf(project.removePrefix("+")) }
        }
        return merged(own + deprecated)
    }

    private fun merged(contextProjects: List<Pair<String, List<String>>>) =
        contextProjects.groupBy({ it.first }, { it.second }).map { (context, projects) -> context to projects.flatten().distinct() }

    /** The configuration with the contexts of projects under `context-projects`, and without the deprecated key `project-contexts`. */
    // [impl->dsn~project-contexts~2]
    fun withContextProjects(config: String, contextProjects: List<Pair<String, List<String>>>): String {
        val lines = merged(contextProjects).filter { it.second.isNotEmpty() }.flatMap { (context, projects) -> listOf("  ${scalar(context)}:") + projects.map { "    - ${scalar(it)}" } }
        return withBlockLines(withBlock(config, PROJECT_CONTEXTS, emptyList()), CONTEXT_PROJECTS, lines)
    }

    /** The projects that the configuration names, without sign: they exist before a task carries them. */
    // [impl->dsn~declared-projects~1]
    fun declaredProjects(config: String): List<String> =
        (entries(config, LINKS).map { it.first } + contextProjects(config).flatMap { it.second }.map { "+$it" } + entries(config, LATEX).map { it.first })
            .filter { it.startsWith("+") }.map { it.removePrefix("+") }.filter { it.isNotEmpty() }.distinct()

    /** What the configuration keeps of a project, each value as the settings show it; empty for what it does not have. */
    data class ProjectProperties(val link: String = "", val contexts: String = "", val latex: String = "")

    // [impl->dsn~project-properties~1]
    fun projectProperties(config: String, project: String): ProjectProperties {
        fun of(key: String) = entries(config, key).firstOrNull { it.first == "+$project" }?.second.orEmpty()
        return ProjectProperties(of(LINKS), contextProjects(config).filter { project in it.second }.joinToString(" ") { "@" + it.first }, of(LATEX))
    }

    /** The configuration with the properties of the project replaced; an empty value removes its entry, and the other entries keep their order. */
    // [impl->dsn~project-properties~1]
    fun withProjectProperties(config: String, project: String, properties: ProjectProperties): String =
        listOf(LINKS to properties.link, LATEX to properties.latex).fold(config) { text, (key, value) ->
            val before = entries(text, key)
            val label = "+$project"
            val after = when {
                value.isBlank() -> before.filter { it.first != label }
                before.any { it.first == label } -> before.map { if (it.first == label) label to value.trim() else it }
                else -> before + (label to value.trim())
            }
            if (after == before) text else withEntries(text, key, after)
        }.let { text ->
            val wanted = properties.contexts.split(' ', ',').map { it.removePrefix("@") }.filter { it.isNotEmpty() }
            val before = contextProjects(text)
            val after = before.map { (context, projects) ->
                context to if (context !in wanted) projects - project else if (project in projects) projects else projects + project
            }.filter { it.second.isNotEmpty() } + wanted.filter { context -> before.none { it.first == context } }.map { it to listOf(project) }
            if (after == before) text else withContextProjects(text, after)
        }

    /**
     * The configuration with the label renamed in the links and in the contexts of projects, as [renameLabel] renames it in a task;
     * the configuration itself if it has the label in neither.
     */
    // [impl->dsn~label-rename~1]
    fun renamed(config: String, sign: Char, from: String, to: String): String {
        fun String.renamed() = renameLabel(this, sign, from, to)
        fun String.with(key: String, rename: (Pair<String, String>) -> Pair<String, String>) =
            entries(this, key).let { before -> before.map(rename).let { if (it == before) this else withEntries(this, key, it) } }
        fun String.renamed(of: Char) = if (of == sign) ("$sign$this").renamed().drop(1) else this
        return config.with(LINKS) { (label, link) -> label.renamed() to link }.with(LATEX) { (label, path) -> label.renamed() to path }.let { text ->
            val before = contextProjects(text)
            val after = before.map { (context, projects) -> context.renamed('@') to projects.map { it.renamed('+') } }
            if (after == before) text else withContextProjects(text, after)
        }
    }

    /**
     * The account of the plan and the further accounts with busy times on the computer [host], as the settings of Outlook name them;
     * `null` if the configuration names the computer under neither key, where the settings of the device count.
     * A computer named under one key only has the default for the other: the default account, no further accounts.
     */
    // [impl->dsn~outlook-accounts-per-host~1]
    fun outlookAccounts(config: String, host: String): Pair<String, String>? {
        val calendar = ofHost(config, OUTLOOK_CALENDAR, host)
        val busy = ofHost(config, OUTLOOK_BUSY_CALENDARS, host)
        return if (calendar == null && busy == null) null else calendar.orEmpty() to busy.orEmpty()
    }

    /** The value of the computer [host] under the key; `null` if the key does not name it. */
    fun ofHost(config: String, key: String, host: String): String? = entries(config, key).firstOrNull { it.first.equals(host, ignoreCase = true) }?.second

    /** The configuration with the accounts of [host] under both keys, an empty value included, so that it names the computer. */
    fun withOutlookAccounts(config: String, host: String, calendar: String, busy: String): String =
        listOf(OUTLOOK_CALENDAR to calendar, OUTLOOK_BUSY_CALENDARS to busy).fold(config) { text, (key, value) ->
            withEntries(text, key, entries(text, key).filter { !it.first.equals(host, ignoreCase = true) } + (host to value.trim()))
        }

    /** The computers that the configuration names for Outlook, in the order of the file. */
    fun outlookHosts(config: String): List<String> =
        listOf(OUTLOOK_CALENDAR, OUTLOOK_BUSY_CALENDARS, OUTLOOK_CONTEXT, OUTLOOK_PLAN_CONTEXTS).flatMap { entries(config, it) }.map { it.first }.distinctBy { it.lowercase() }

    /** Reads entries as the dialogs show them: one per line as `name = value`; lines without a name are skipped. */
    fun parseLines(text: String): List<Pair<String, String>> = text.lines().mapNotNull { line ->
        val name = line.substringBefore('=', "").trim()
        if (name.isEmpty()) null else name to line.substringAfter('=').trim()
    }

    fun toLines(entries: List<Pair<String, String>>): String = entries.joinToString("\n") { "${it.first} = ${it.second}" }

    /** The entries below the key; `null` if the configuration does not have the key. */
    private fun block(config: String, key: String): List<Pair<String, String>>? = blockLines(config, key)?.mapNotNull(::entry)

    /** The lines below the key; `null` if the configuration does not have the key. */
    private fun blockLines(config: String, key: String): List<String>? {
        val lines = config.lines()
        val start = lines.indexOfFirst { it.trimEnd() == key }
        if (start < 0) return null
        return lines.drop(start + 1).takeWhile(::inBlock)
    }

    /** @param keepEmpty keeps the key if there are no entries, instead of removing it */
    private fun withBlock(config: String, key: String, entries: List<Pair<String, String>>, keepEmpty: Boolean = false): String {
        // A title is a key and therefore unique.
        return withBlockLines(config, key, entries.distinctBy { it.first }.map { "  ${quoted(it.first)}: ${quoted(it.second)}" }, keepEmpty)
    }

    /** @param body the lines below the key, indented */
    private fun withBlockLines(config: String, key: String, body: List<String>, keepEmpty: Boolean = false): String {
        val block = if (body.isEmpty() && !keepEmpty) body else listOf(key) + body
        val lines = config.lines()
        val start = lines.indexOfFirst { it.trimEnd() == key }
        if (start < 0) {
            if (block.isEmpty()) return config
            return (if (config.isBlank()) "$HEADER\n" else config.trimEnd() + "\n\n") + block.joinToString("\n") + "\n"
        }
        val end = start + 1 + lines.drop(start + 1).takeWhile(::inBlock).dropLastWhile { !it.startsWith(" ") }.size
        return (lines.take(start) + block + lines.drop(end)).joinToString("\n")
    }

    private fun inBlock(line: String) = line.isBlank() || line.startsWith(" ") || line.startsWith("#")

    private fun entry(line: String): Pair<String, String>? {
        val text = line.trim()
        if (text.isEmpty() || text.startsWith("#")) return null
        val (title, rest) = scalar(text, key = true) ?: return null
        if (!rest.startsWith(":")) return null
        val (expression, _) = scalar(rest.substring(1).trim(), key = false) ?: return null
        return title to expression
    }

    private val DOUBLE_QUOTED = Regex("^\"((?:[^\"\\\\]|\\\\.)*)\"")
    private val SINGLE_QUOTED = Regex("^'((?:[^']|'')*)'")
    private val ESCAPE = Regex("\\\\(.)")
    private val END_OF_PLAIN_KEY = Regex(":(\\s|$)|\\s#")
    private val END_OF_PLAIN_VALUE = Regex("\\s#")

    /** Reads the scalar at the start of the text; returns its value and the text after it. */
    private fun scalar(text: String, key: Boolean): Pair<String, String>? = when {
        text.startsWith("\"") -> DOUBLE_QUOTED.find(text)?.let { match ->
            match.groupValues[1].replace(ESCAPE) { it.groupValues[1] } to text.substring(match.value.length).trimStart()
        }
        text.startsWith("'") -> SINGLE_QUOTED.find(text)?.let { match ->
            match.groupValues[1].replace("''", "'") to text.substring(match.value.length).trimStart()
        }
        // In YAML, a number sign at the start is a comment: a filter that starts with a hashtag has to be quoted.
        text.startsWith("#") -> "" to ""
        else -> {
            // A plain scalar ends before a comment and, as a key, before the colon that separates it from the value.
            val end = (if (key) END_OF_PLAIN_KEY else END_OF_PLAIN_VALUE).find(text)?.range?.first ?: text.length
            text.substring(0, end).trimEnd() to text.substring(end).trimStart()
        }
    }

    /** Plain if YAML reads the name as it stands, so that the file stays as the user would type it; quoted otherwise. */
    private fun scalar(name: String) = if (PLAIN.matches(name) && name != "null") name else quoted(name)
    private val PLAIN = Regex("^[\\p{L}\\p{N}_][^\\s:#,\\[\\]{}\"']*$")

    // Always quoted, as a filter may start with a character that YAML reserves, such as `@`.
    private fun quoted(text: String) = "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}
