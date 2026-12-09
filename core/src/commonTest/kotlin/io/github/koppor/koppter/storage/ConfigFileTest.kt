package io.github.koppor.koppter.storage

import io.github.koppor.koppter.todotxt.BoardColumn
import io.github.koppor.koppter.todotxt.Query
import io.github.koppor.koppter.todotxt.Task
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

// [utest->dsn~config-file~1]
class ConfigFileTest {
    private val columns = listOf(BoardColumn("Now", "due:<=today -@waiting"), BoardColumn("Waiting", "@waiting"))

    @Test
    fun aNewConfigurationHoldsTheColumnsAsQuotedScalars() {
        val config = ConfigFile.withBoardColumns("", columns)

        assertEquals(
            """
            # Configuration of koppter for the todo.txt file in this directory
            board-columns:
              "Now": "due:<=today -@waiting"
              "Waiting": "@waiting"
            """.trimIndent() + "\n",
            config,
        )
        assertEquals(columns, ConfigFile.boardColumns(config))
    }

    @Test
    fun plainAndQuotedScalarsWrittenByHandAreRead() {
        val config = """
            other: value
            board-columns:
              # the day
              Now: due:<=today -@waiting   # comment
              'It''s late': "(>C) \"quoted\" back\\slash"
              a:b: +Project

              "Key: with colon": '@phone'
            more:
              Not a column: x
        """.trimIndent()

        assertEquals(
            listOf(
                BoardColumn("Now", "due:<=today -@waiting"),
                BoardColumn("It's late", "(>C) \"quoted\" back\\slash"),
                BoardColumn("a:b", "+Project"),
                BoardColumn("Key: with colon", "@phone"),
            ),
            ConfigFile.boardColumns(config),
        )
    }

    @Test
    fun replacingTheColumnsKeepsTheRestOfTheConfiguration() {
        val config = "other: value\nboard-columns:\n  Old: +Old\n\n# next\nmore: 1\n"

        assertEquals(
            "other: value\nboard-columns:\n  \"Now\": \"due:<=today -@waiting\"\n  \"Waiting\": \"@waiting\"\n\n# next\nmore: 1\n",
            ConfigFile.withBoardColumns(config, columns),
        )
        // Without columns, the key stays: the user wants none, not the default ones.
        assertEquals("other: value\nboard-columns:\n\n# next\nmore: 1\n", ConfigFile.withBoardColumns(config, emptyList()))
        assertEquals(
            "other: value\n\nboard-columns:\n  \"A \\\"b\\\"\": \"c\\\\d\"\n",
            ConfigFile.withBoardColumns("other: value\n", listOf(BoardColumn("A \"b\"", "c\\d"))),
        )
    }

    @Test
    fun aNumberSignStartsACommentUnlessTheScalarIsQuoted() {
        val config = "board-columns:\n  Doing: \"#doing\"\n  Comment: #doing\n  Both: +Work #comment\n"

        assertEquals(
            listOf(BoardColumn("Doing", "#doing"), BoardColumn("Comment", ""), BoardColumn("Both", "+Work")),
            ConfigFile.boardColumns(config),
        )
    }

    // [utest->dsn~android-alarm-of-priority-a~1]
    @Test
    fun theAlarmIsForPriorityAUnlessThePrioritiesAreGivenAndForNoneIfTheyAreEmpty() {
        assertEquals(setOf('A'), ConfigFile.alarmPriorities(""))
        assertEquals(setOf('A', 'B'), ConfigFile.alarmPriorities("alarm:\n  priorities: A, B\n"))
        assertEquals(emptySet(), ConfigFile.alarmPriorities("alarm:\n  priorities: \"\"\n"))
        assertEquals(emptySet(), ConfigFile.alarmPriorities("alarm:\n  priorities:\n"))
    }

    // [utest->dsn~new-task-defaults~1]
    // [utest->dsn~archive~2]
    @Test
    fun theDaysOfTheArchiveAreReadWithTheDefaultForAMissingOrInvalidValue() {
        assertEquals(30, ConfigFile.archiveDays("archive:\n  days: 30\n"))
        assertEquals(ConfigFile.DEFAULT_ARCHIVE_DAYS, ConfigFile.archiveDays(""))
        assertEquals(ConfigFile.DEFAULT_ARCHIVE_DAYS, ConfigFile.archiveDays("archive:\n  days: a week\n"))
        assertEquals(ConfigFile.DEFAULT_ARCHIVE_DAYS, ConfigFile.archiveDays("archive:\n  days: -1\n"))
    }

    // [utest->dsn~config-defaults~1]
    @Test
    fun aNewTaskStartsWithWhatTheConfigurationStates() {
        val thursday = LocalDate(2026, 11, 12)
        assertEquals("(C) due:2026-11-22", ConfigFile.newTask("", thursday).toLine())
        assertEquals("(B) due:2026-11-22", ConfigFile.newTask(ConfigFile.withNewTaskDefaults("", listOf("priority" to "B", "due" to "10d")), thursday).toLine())
        // The name of a priority, and on a Sunday the weekend that the menu of the due date calls today.
        val named = ConfigFile.withEntries(
            ConfigFile.withNewTaskDefaults("", listOf("priority" to "5", "due" to "this weekend")),
            ConfigFile.PRIORITIES,
            listOf("A" to "1", "D" to "5"),
        )
        assertEquals("(D) due:2026-11-15", ConfigFile.newTask(named, LocalDate(2026, 11, 15)).toLine())
        // What is not understood is left out, and the key without entries is an empty task.
        val unknown = ConfigFile.withNewTaskDefaults("", listOf("priority" to "high", "due" to "tomorrow", "size" to "m"))
        assertEquals("due:2026-11-13", ConfigFile.newTask(unknown, thursday).toLine())
        assertEquals("", ConfigFile.newTask(ConfigFile.withNewTaskDefaults("", listOf("due" to "someday")), thursday).toLine())
        assertEquals("", ConfigFile.newTask(ConfigFile.withNewTaskDefaults("", emptyList()), thursday).toLine())
    }

    // [utest->dsn~declared-projects~1]
    @Test
    fun projectsNamedInTheConfigurationAreDeclared() {
        val config = ConfigFile.withContextProjects(ConfigFile.withEntries("", ConfigFile.LINKS, listOf("+Fair" to "x", "@home" to "y")), listOf("a" to listOf("Fair"), "b" to listOf("Garden>Bed")))
        assertEquals(listOf("Fair", "Garden>Bed"), ConfigFile.declaredProjects(config))
    }

    // [utest->dsn~project-contexts~2]
    @Test
    fun aProjectBringsItsContextsAndThoseOfTheLevelsAboveIt() {
        val config = "# kept\ncontext-projects:\n  errands:\n    - Fair\n    - Fair>Booth\n  weekend: [Fair>Booth]\n  \"tools\": Fair>Booth # one project\nlinks:\n  \"@home\": \"x\"\n"
        val contexts = ConfigFile.contextProjects(config)
        assertEquals(listOf("errands" to listOf("Fair", "Fair>Booth"), "weekend" to listOf("Fair>Booth"), "tools" to listOf("Fair>Booth")), contexts)

        assertEquals(listOf("errands"), ConfigFile.contextsOf(contexts, "Fair"))
        assertEquals(listOf("errands", "weekend", "tools"), ConfigFile.contextsOf(contexts, "Fair>Booth>Print"))
        assertEquals(emptyList(), ConfigFile.contextsOf(contexts, "Fairness"))
        // Written as the user would type it: plain names, quoted only where YAML would read them otherwise.
        assertEquals(
            "# kept\ncontext-projects:\n  errands:\n    - Fair\n    - Fair>Booth\n  \"@odd\":\n    - \"a: b\"\nlinks:\n  \"@home\": \"x\"\n",
            ConfigFile.withContextProjects(config, listOf("errands" to listOf("Fair", "Fair>Booth"), "@odd" to listOf("a: b"), "empty" to emptyList())),
        )
        assertEquals(listOf("errands" to listOf("Fair", "Fair>Booth"), "@odd" to listOf("a: b")), ConfigFile.contextProjects(ConfigFile.withContextProjects(config, listOf("errands" to listOf("Fair", "Fair>Booth"), "@odd" to listOf("a: b")))))
        // A malformed key gives no contexts.
        assertEquals(emptyList(), ConfigFile.contextProjects("context-projects:\n  errands: [Fair\n"))
    }

    // [utest->dsn~project-contexts~2]
    @Test
    fun theDeprecatedKeyIsReadAndReplacedWhenTheContextsAreWritten() {
        val config = "project-contexts:\n  \"+Fair\": \"@errands, town\"\ncontext-projects:\n  errands:\n    - Garden\n"
        val contexts = ConfigFile.contextProjects(config)
        assertEquals(listOf("errands" to listOf("Garden", "Fair"), "town" to listOf("Fair")), contexts)
        assertEquals("context-projects:\n  errands:\n    - Garden\n    - Fair\n  town:\n    - Fair\n", ConfigFile.withContextProjects(config, contexts))
    }

    // [utest->dsn~label-rename~1]
    @Test
    fun aRenamedLabelIsRenamedInTheLinksAndInTheContextsOfProjects() {
        val config = ConfigFile.withEntries(
            ConfigFile.withEntries("", ConfigFile.LINKS, ConfigFile.parseLines("+Fair>Booth = https://example.org/booth\n@Fair = https://example.org/place")),
            ConfigFile.PROJECT_CONTEXTS,
            ConfigFile.parseLines("+Fair = @errands, town\n+Fairness = @errands2"),
        )

        val project = ConfigFile.renamed(config, '+', "Fair", "Market")
        assertEquals(listOf("+Market>Booth" to "https://example.org/booth", "@Fair" to "https://example.org/place"), ConfigFile.entries(project, ConfigFile.LINKS))
        assertEquals(listOf("errands" to listOf("Market"), "town" to listOf("Market"), "errands2" to listOf("Fairness")), ConfigFile.contextProjects(project))

        val context = ConfigFile.renamed(config, '@', "errands", "shopping")
        assertEquals(listOf("shopping" to listOf("Fair"), "town" to listOf("Fair"), "errands2" to listOf("Fairness")), ConfigFile.contextProjects(context))
        // A configuration without the label is not written anew.
        assertEquals(config, ConfigFile.renamed(config, '#', "Fair", "Market"))
        assertEquals("links:\n  +Fair: a # kept", ConfigFile.renamed("links:\n  +Fair: a # kept", '@', "Fair", "Market"))
    }

    // [utest->dsn~label-links~1]
    @Test
    fun aLabelHasItsOwnLinkOrThatOfTheNearestLevelAboveIt() {
        val config = ConfigFile.withEntries(
            "",
            ConfigFile.LINKS,
            ConfigFile.parseLines("+Fair = contextswitcher://switch-category/fair\n+Fair>Booth>Print = https://example.org/print?a=1&b=2\n@phone = onenote:https://example.org/Numbers.one#Calls\n#quick ="),
        )
        assertEquals(true, config.contains("links:\n  \"+Fair\": \"contextswitcher://switch-category/fair\""))
        val links = ConfigFile.entries(config, ConfigFile.LINKS).toMap()

        assertEquals("contextswitcher://switch-category/fair", ConfigFile.link(links, "+Fair"))
        assertEquals("contextswitcher://switch-category/fair", ConfigFile.link(links, "+Fair>Booth"))
        assertEquals("https://example.org/print?a=1&b=2", ConfigFile.link(links, "+Fair>Booth>Print"))
        assertEquals("onenote:https://example.org/Numbers.one#Calls", ConfigFile.link(links, "@phone"))
        // The sign belongs to the name: the context "Fair" is not the project, and a project that starts alike is not below it.
        assertEquals(null, ConfigFile.link(links, "@Fair"))
        assertEquals(null, ConfigFile.link(links, "+Fairness"))
        assertEquals(null, ConfigFile.link(links, "#quick"))
    }

    // [utest->dsn~config-defaults~1]
    @Test
    fun aConfigurationWithoutTheKeyHasTheDefaultColumnsAndOneWithTheKeyAloneHasNone() {
        assertEquals(ConfigFile.DEFAULT_BOARD_COLUMNS, ConfigFile.boardColumns(""))
        assertEquals(listOf("Today", "Next", "Waiting", "Someday"), ConfigFile.DEFAULT_BOARD_COLUMNS.map { it.title })
        // A task dropped on a default column changes sides: it loses what the filter excludes.
        assertEquals("Look into a new bike", Query.parse(ConfigFile.DEFAULT_BOARD_COLUMNS[1].expression).applyTo(Task.parse("Look into a new bike @waiting #someday"), LocalDate(2026, 11, 12))?.toLine())
        assertEquals(ConfigFile.DEFAULT_BOARD_COLUMNS, ConfigFile.boardColumns("other: value\n"))
        assertEquals(ConfigFile.DEFAULT_SHARE_ACTIONS, ConfigFile.shareActions("other: value\n"))

        val none = ConfigFile.withBoardColumns("", emptyList())
        assertEquals("# Configuration of koppter for the todo.txt file in this directory\nboard-columns:\n", none)
        assertEquals(emptyList(), ConfigFile.boardColumns(none))
        // The other key is still missing.
        assertEquals(ConfigFile.DEFAULT_SHARE_ACTIONS, ConfigFile.shareActions(none))
    }

    // [utest->dsn~project-properties~1]
    @Test
    fun thePropertiesOfAProjectAreItsEntriesUnderThreeKeys() {
        val config = "links:\n  \"@phone\": \"tel:1\"\n  \"+Fair\": \"https://example.org\"\n"
        assertEquals(ConfigFile.ProjectProperties(link = "https://example.org"), ConfigFile.projectProperties(config, "Fair"))
        val changed = ConfigFile.withProjectProperties(config, "Fair", ConfigFile.ProjectProperties("", "@booth", "~/paper/main.tex"))
        assertEquals(ConfigFile.ProjectProperties("", "@booth", "~/paper/main.tex"), ConfigFile.projectProperties(changed, "Fair"))
        assertEquals(listOf("@phone" to "tel:1"), ConfigFile.entries(changed, ConfigFile.LINKS))
        assertEquals(listOf("booth" to listOf("Fair")), ConfigFile.contextProjects(changed))
        // Another project keeps the context; one that is no longer named loses the project.
        val other = ConfigFile.withProjectProperties(ConfigFile.withProjectProperties(changed, "Garden", ConfigFile.ProjectProperties(contexts = "@booth @home")), "Fair", ConfigFile.ProjectProperties(contexts = "home"))
        assertEquals(listOf("booth" to listOf("Garden"), "home" to listOf("Garden", "Fair")), ConfigFile.contextProjects(other))
        assertEquals("+Market", ConfigFile.entries(ConfigFile.renamed(changed, '+', "Fair", "Market"), ConfigFile.LATEX).single().first)
        assertEquals(config, ConfigFile.withProjectProperties(config, "Fair", ConfigFile.projectProperties(config, "Fair")))
    }

    // [utest->dsn~outlook-accounts-per-host~1]
    @Test
    fun eachComputerHasItsOwnAccountsOfOutlookAndAnUnnamedOneNone() {
        val config = ConfigFile.withOutlookAccounts(ConfigFile.withOutlookAccounts("", "OFFICE", "me@company.example", "boss@company.example"), "HOME", "", "")

        assertEquals("me@company.example" to "boss@company.example", ConfigFile.outlookAccounts(config, "office"))
        assertEquals("" to "", ConfigFile.outlookAccounts(config, "HOME"))
        assertEquals(null, ConfigFile.outlookAccounts(config, "LAPTOP"))
        assertEquals(listOf("OFFICE", "HOME"), ConfigFile.outlookHosts(config))
        assertEquals("other@company.example" to "", ConfigFile.outlookAccounts(ConfigFile.withOutlookAccounts(config, "office", "other@company.example", ""), "OFFICE"))
    }
}
