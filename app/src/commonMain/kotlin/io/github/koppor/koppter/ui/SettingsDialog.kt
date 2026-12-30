package io.github.koppor.koppter.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import io.github.koppor.koppter.caldav.CalDav
import io.github.koppor.koppter.caldav.CalDavBridge
import io.github.koppor.koppter.caldav.CalDavSetup
import io.github.koppor.koppter.outlook.OutlookCalendar
import io.github.koppor.koppter.plan.Family
import io.github.koppor.koppter.plan.MemberCalendar
import io.github.koppor.koppter.storage.Appearance
import io.github.koppor.koppter.storage.ColorTheme
import io.github.koppor.koppter.storage.ConfigFile
import io.github.koppor.koppter.storage.Settings
import io.github.koppor.koppter.storage.SharedLists
import io.github.koppor.koppter.storage.defaultCommitterEmail
import io.github.koppor.koppter.storage.defaultCommitterName
import io.github.koppor.koppter.todotxt.PriorityNames
import io.github.koppor.koppter.todotxt.ShareAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The message of a failure, followed by its causes where they say something else:
 * a library often reports only that a connection ended, and the cause tells why.
 */
// [impl->dsn~git-setup-dialog~1]
internal fun failureText(e: Throwable): String {
    val lines = mutableListOf(e.message ?: e.toString())
    var last = e.message
    // Not endlessly, should a cause name itself.
    generateSequence(e.cause) { it.cause }.take(8).forEach { cause ->
        if (cause.message != last) lines += "Cause: ${cause::class.simpleName}: ${cause.message}"
        last = cause.message
    }
    return lines.joinToString("\n")
}

/** Git access that the application brings along, for a repository that is not cloned yet. */
interface GitSetupActions {
    /**
     * The public SSH key of this device, to be registered with the git server;
     * `null` where the application uses the SSH configuration of the user.
     */
    fun publicKey(): String?

    /**
     * The public SSH key that this device has for the repository at the address alone, created with the first call;
     * `null` where the application uses the SSH configuration of the user.
     */
    suspend fun publicKeyOf(url: String): String? = null

    /** Clones the repository and returns the location of its todo.txt file. */
    suspend fun clone(url: String): String

    /** Clones the repository of a shared list next to the other clones and returns the location of its todo.txt file. */
    suspend fun cloneShared(url: String): String

    /** Fails as [clone] would if the server is not reached or does not let this device in; clones nothing. */
    suspend fun check(url: String)
}

/** Whether the text names a git repository on a server rather than a file: a URL, or the form `user@host:path` of SSH. */
fun isGitAddress(text: String): Boolean = Regex("(ssh|git|https?)://.+|[\\w.-]+@[\\w.-]+:.+").matches(text)

/** A server whose pages for a repository and for its deploy keys follow from the path of the repository. */
internal class Forge(
    val name: String,
    val host: String,
    /** The path of the repository at the start of the path of one of its pages. */
    val repositoryPath: Regex,
    val keyPage: (path: String) -> String,
    val keySteps: String,
)

// GitLab allows nested groups, and its pages below a repository start with `/-/`; GitHub and Codeberg have owner and name only.
private val OWNER_AND_NAME = Regex("([\\w.-]+/[\\w.-]+?)(?:\\.git)?(?:[/?#].*)?")

internal val FORGES = listOf(
    Forge("GitHub", "github.com", OWNER_AND_NAME, { "https://github.com/$it/settings/keys/new" }, "paste the key, tick \"Allow write access\" and add the key"),
    Forge(
        "GitLab", "gitlab.com", Regex("([\\w.-]+(?:/[\\w.-]+?)+?)(?:\\.git)?(?:/-/.*|[?#].*|/)?"),
        { "https://gitlab.com/$it/-/settings/repository#js-deploy-keys-settings" },
        "choose \"Add new key\" under \"Deploy keys\", paste the key, tick \"Grant write permissions to this key\" and add the key",
    ),
    Forge("Codeberg", "codeberg.org", OWNER_AND_NAME, { "https://codeberg.org/$it/settings/keys" }, "choose \"Add deploy key\", paste the key, tick \"Enable write access\" and add the key"),
)

/**
 * The address for SSH of a repository of one of the [FORGES] that is given as the address of one of its pages, which is what the browser offers to copy;
 * any other text as it is. The application has an SSH key and no password for HTTPS.
 */
// [impl->dsn~git-setup-dialog~1]
internal fun sshAddress(text: String): String = FORGES.firstNotNullOfOrNull { forge ->
    Regex("https?://(?:www\\.)?${Regex.escape(forge.host)}/(.+)").matchEntire(text)
        ?.let { forge.repositoryPath.matchEntire(it.groupValues[1]) }
        ?.let { "git@${forge.host}:${it.groupValues[1]}.git" }
} ?: text

/** The server and the page of it that adds a deploy key to the repository of the address; `null` for an address of another server. */
// [impl->dsn~git-setup-dialog~1]
internal fun deployKeyPage(address: String): Pair<Forge, String>? {
    val ssh = sshAddress(address.trim())
    return FORGES.firstNotNullOfOrNull { forge ->
        Regex("(?:ssh://)?git@${Regex.escape(forge.host)}[:/]([\\w.-]+(?:/[\\w.-]+?)+?)(?:\\.git)?/?").matchEntire(ssh)
            ?.let { forge to forge.keyPage(it.groupValues[1]) }
    }
}

/** Scales offered for the names of the priorities: the letters of the format, numbers, and steps of the Fibonacci sequence, also preceded by -2, -1 and 0. */
private val PRIORITY_PRESETS = listOf(
    emptyList(),
    listOf("1", "2", "3", "4", "5"),
    listOf("1", "2", "3", "5", "8"),
    listOf("1", "2", "3", "5", "8", "13", "21", "34"),
    listOf("-2", "-1", "0", "1", "2", "3", "5", "8", "13", "21", "34"),
)

// [impl->dsn~settings-dialog~1]
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(
    settings: Settings,
    defaultTodoFile: String,
    chooseFile: (suspend () -> String?)?,
    /** Lets the user pick a folder whose todo.txt file is opened. */
    chooseFolder: (suspend () -> String?)?,
    /** What the user has to know about a file chosen with [chooseFile]; `null` if there is nothing. */
    chooseFileNote: String?,
    /** Save copies of the files outside the application, by the words of their buttons; none on a platform where the user reaches the files themselves. */
    downloads: List<Pair<String, () -> Unit>>,
    git: GitSetupActions?,
    /** Passes the log to another application; `null` on a platform where the user reaches the log file. */
    shareLog: (() -> Unit)?,
    /** The version and commit of the build, shown as the last line; `null` where the platform does not tell it. */
    version: String? = null,
    /** The definitions of the board columns; `null` if the storage cannot keep them. */
    boardColumns: String?,
    /** The share actions; `null` if the storage cannot keep them. */
    shareActions: String?,
    /** The names of the priorities; `null` if the storage cannot keep them. */
    priorityNames: String?,
    /** The links of projects, contexts and hashtags; `null` if the storage cannot keep them. */
    labelLinks: String?,
    /** The contexts of the projects; `null` if the storage cannot keep them. */
    projectContexts: String?,
    /** The calendars of the members of a family; `null` if the platform cannot read calendars or the tasks have no members. */
    memberCalendars: String? = null,
    /** The members of the family, whose names the field of their calendars takes. */
    members: List<String> = emptyList(),
    /** The member whose plan the device keeps, blank for none; `null` if the tasks have no members. */
    planMember: String? = null,
    /** The projects and contexts of the file, offered while one is typed into a field of `koppter.yml`. */
    knownProjects: List<String> = emptyList(),
    knownContexts: List<String> = emptyList(),
    /** What a new task starts with; `null` if the storage cannot keep it. */
    newTask: String?,
    /** Called when the user chooses colors: they apply at once, so that the user sees them behind the dialog. */
    onColors: (ColorTheme, Appearance) -> Unit,
    /** Called with a file that the user chose or with the todo.txt file of a repository that was cloned: it becomes the file of the application, and the dialog is left. */
    onOpenFile: (String) -> Unit,
    /** Called with what failed with the repository, a clone or a check of the connection, for the log. */
    onGitFailed: (String, Exception) -> Unit = { _, _ -> },
    onSave: (Settings, boardColumns: String?, shareActions: String?, priorityNames: String?, labelLinks: String?, projectContexts: String?, newTask: String?) -> Unit,
    onDismiss: () -> Unit,
    /** Counts and deletes the blocks of koppter in the calendar of Outlook of an account; `null` where Outlook is not reached. */
    outlookBlocks: OutlookBlockActions? = null,
    /** Reaches the CalDAV server of the settings; `null` where the platform cannot. */
    calDav: CalDavBridge? = null,
    /** The name of this computer, which names its copy of the appointments of Outlook. */
    host: String? = null,
    /** Whether the device opens the TODOs of LaTeX documents, with the program that the settings name. */
    opensLatex: Boolean = false,
    /** Whether the device can send the filter to ContextSwitcher. */
    syncsContextSwitcher: Boolean = false,
    /** Whether the system offers the application as its home screen; `null` on a platform without a home screen to replace. */
    homeScreen: Boolean? = null,
    /** Called at Save with the choice of the user for [homeScreen], if it changed. */
    onHomeScreen: (Boolean) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    // Taken outside the dialog, which is a layer with a clipboard of its own that a test cannot replace.
    val clipboard = LocalClipboard.current
    // That of the application, which reports a link that is not opened; taken outside the dialog as the clipboard is.
    val uriHandler = LocalUriHandler.current
    var todoFile by remember { mutableStateOf(settings.todoFile) }
    var sharedLists by remember { mutableStateOf(settings.sharedLists) }
    // [impl->dsn~absences~1]
    // [impl->dsn~absence-titles~1]
    // A field per calendar of each member, and one for a member without any, each with whether the titles are told.
    val calendarsOfMembers = remember {
        mutableStateMapOf<String, List<Pair<String, Boolean>>>().apply {
            for (member in members) {
                this[member] = Family.calendars(memberCalendars.orEmpty()).filter { it.member.equals(member, ignoreCase = true) }.map { it.address to it.titles } + ("" to false)
            }
        }
    }
    /** The setting: a line per address, several of a field separated by blanks, and the lines of members that are no list at present as they were. */
    fun memberCalendarsText(): String = (
        Family.calendars(memberCalendars.orEmpty()).filter { calendar -> members.none { it.equals(calendar.member, ignoreCase = true) } } +
            members.flatMap { member ->
                calendarsOfMembers[member].orEmpty().flatMap { (addresses, titles) -> addresses.split(Regex("\\s+")).filter(String::isNotEmpty).map { MemberCalendar(member, it, titles) } }
            }
        ).joinToString("\n") { it.line }
    // The list by its own name, as the setting may have another case.
    var planOf by remember { mutableStateOf(members.firstOrNull { it.equals(planMember, ignoreCase = true) }.orEmpty()) }
    var writeDates by remember { mutableStateOf(settings.writeDates) }
    var contextSwitcherSync by remember { mutableStateOf(settings.contextSwitcherSync) }
    var home by remember { mutableStateOf(homeScreen == true) }
    var topCount by remember { mutableStateOf(settings.topCount.toString()) }
    val topCountValue = topCount.trim().toIntOrNull()?.takeIf { it > 0 }
    var columns by remember { mutableStateOf(boardColumns) }
    var actions by remember { mutableStateOf(shareActions) }
    var priorities by remember { mutableStateOf(priorityNames) }
    var links by remember { mutableStateOf(labelLinks) }
    var contexts by remember { mutableStateOf(projectContexts) }
    var newTaskDefaults by remember { mutableStateOf(newTask) }
    var committerName by remember { mutableStateOf(settings.committerName) }
    var committerEmail by remember { mutableStateOf(settings.committerEmail) }
    var outlookCalendar by remember { mutableStateOf(settings.outlookCalendar) }
    var outlookBusyCalendars by remember { mutableStateOf(settings.outlookBusyCalendars) }
    var latexEditor by remember { mutableStateOf(settings.latexEditor) }
    var outlookWeeks by remember { mutableStateOf(settings.outlookWeeks.toString()) }
    var calDavSetup by remember { mutableStateOf(settings.calDav) }
    var outlookMirror by remember { mutableStateOf(settings.outlookMirror) }
    val outlookWeeksValue = outlookWeeks.trim().toIntOrNull()?.takeIf { it >= 0 }
    var cloning by remember { mutableStateOf(false) }
    var fileMessage by remember { mutableStateOf("") }
    var fileFailed by remember { mutableStateOf(false) }
    val tabs = listOfNotNull("File", "Tasks", "Colors", "Integrations".takeIf { outlookBlocks != null || calDav != null || syncsContextSwitcher || opensLatex }, "Device".takeIf { homeScreen != null })
    var tab by remember { mutableStateOf(0) }
    // A tab starts at its top, not at the position of the tab before.
    val scroll = remember(tab) { ScrollState(0) }
    /** Whether the field holds the address of a repository, which is cloned before anything else is done with it. */
    val address = git != null && isGitAddress(todoFile.trim())

    /** Shows why the repository was not reached, with what most often is the cause on a device with a key of its own. */
    fun gitFailed(shown: String, logged: String, e: Exception) {
        fileFailed = true
        onGitFailed(logged, e)
        // A server that does not know the key ends the connection without saying why.
        val ownKey = git?.let { runCatching(it::publicKey).getOrNull() } != null
        fileMessage = "$shown: ${failureText(e)}" + if (ownKey) "\nIs the public SSH key of this device, shown below, registered with the server?" else ""
    }

    val state = listOf(todoFile, sharedLists, calendarsOfMembers.toMap(), writeDates, contextSwitcherSync, topCount, columns, actions, priorities, links, contexts, newTaskDefaults, committerName, committerEmail, outlookCalendar, outlookBusyCalendars, outlookWeeks, outlookMirror, latexEditor, home, calDavSetup)
    val initial = remember { state }

    GuardedDialog(changed = state != initial, onDismiss = onDismiss) {
        // The full height: the tabs differ in height, and a dialog that took the height of each would change its size at every switch.
        Surface(shape = MaterialTheme.shapes.large, tonalElevation = 6.dp, modifier = Modifier.fillMaxWidth().fillMaxHeight().testTag("settings-dialog")) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DialogHeading("Settings") {
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("settings-cancel")) { Text("Cancel") }
                    fun save(file: String) = onSave(
                        settings.copy(
                            todoFile = file, sharedLists = sharedLists.trim(), memberCalendars = if (memberCalendars == null) settings.memberCalendars else memberCalendarsText(), planMember = if (planMember == null) settings.planMember else planOf, writeDates = writeDates, topCount = topCountValue ?: settings.topCount,
                            committerName = committerName.trim(), committerEmail = committerEmail.trim(),
                            outlookCalendar = outlookCalendar.trim(), outlookBusyCalendars = outlookBusyCalendars.trim(), outlookWeeks = outlookWeeksValue ?: settings.outlookWeeks, outlookMirror = outlookMirror, latexEditor = latexEditor.trim(),
                            contextSwitcherSync = contextSwitcherSync, calDav = calDavSetup.copy(server = calDavSetup.server.trim(), user = calDavSetup.user.trim()),
                        ),
                        columns?.trim(),
                        actions?.trim(),
                        priorities?.trim(),
                        links?.trim(),
                        contexts?.trim(),
                        newTaskDefaults?.trim(),
                    )
                    Button(
                        onClick = {
                            if (home != (homeScreen == true)) onHomeScreen(home)
                            save(todoFile.trim())
                        },
                        // A new address is no file to save: it is cloned first. The address of the open repository stays.
                        enabled = topCountValue != null && outlookWeeksValue != null && !cloning && (!address || todoFile.trim() == settings.todoFile),
                        modifier = Modifier.testTag("settings-save"),
                    ) { Text("Save") }
                }
                // [impl->dsn~settings-dialog~1]
                PrimaryScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
                    tabs.forEachIndexed { index, title ->
                        Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) }, modifier = Modifier.testTag("settings-tab-${title.lowercase()}"))
                    }
                }
                // The title, the tabs and the buttons stay in view; only the content of the tab scrolls.
                Column(Modifier.weight(1f, fill = false).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (tabs[tab]) {
                        "File" -> {
                            OutlinedTextField(
                                value = todoFile,
                                // A pasted address, which arrives at once, is converted; one that is typed is left alone until it is cloned.
                                onValueChange = { todoFile = if (git != null && it.length > todoFile.length + 1) sshAddress(it) else it },
                                label = { Text(if (downloads.isNotEmpty()) "Name of the list in this browser" else if (git == null) "todo.txt file" else "todo.txt file or address of a git repository") },
                                placeholder = { Text(defaultTodoFile) },
                                supportingText = {
                                    Text(
                                        "Empty: $defaultTodoFile" +
                                            // [impl->dsn~web-files~1]
                                            // Without git, as in a browser, the sentences on it would promise what does not happen.
                                            (if (git == null) "" else "\nAn address such as git@github.com:user/todo.git is cloned with the button Clone, which then shows the tasks of the clone. The address of a page of a repository of GitHub, GitLab or Codeberg becomes that form." +
                                                "\nA file in a git repository is committed after every change and synchronized with the remote repository.") +
                                            "\nThe files next to the todo.txt file belong to it: notes, ice_recur.txt, ${ConfigFile.NAME} and calendar.txt.",
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("settings-file"),
                            )
                            if (fileMessage.isNotEmpty()) {
                                Text(
                                    fileMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (fileFailed) MaterialTheme.colorScheme.error else Color.Unspecified,
                                    modifier = Modifier.testTag("settings-file-message"),
                                )
                            }
                            if (downloads.isNotEmpty()) {
                                Text(
                                    "The tasks are kept in this browser only. Clearing the data of this site deletes them: download them regularly.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("settings-browser-warning"),
                                )
                            }
                            if (chooseFile != null || git != null) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for ((title, tag, choose) in listOfNotNull(
                                        chooseFile?.let { Triple("Choose file", "settings-choose-file", it) },
                                        chooseFolder?.let { Triple("Choose folder", "settings-choose-folder", it) },
                                    )) {
                                        OutlinedButton(
                                            onClick = {
                                                scope.launch {
                                                    try {
                                                        // [impl->dsn~settings-open-file~1]
                                                        choose()?.let(onOpenFile)
                                                    } catch (e: Exception) {
                                                        // A platform without a program that shows the dialog, or one that refuses it.
                                                        fileFailed = true
                                                        fileMessage = "Not chosen: ${e.message ?: e}"
                                                    }
                                                }
                                            },
                                            modifier = Modifier.testTag(tag),
                                        ) {
                                            Text(title)
                                        }
                                    }
                                    if (git != null) {
                                        // [impl->dsn~git-setup-dialog~1]
                                        OutlinedButton(
                                            onClick = {
                                                cloning = true
                                                fileFailed = false
                                                fileMessage = "Checking"
                                                scope.launch {
                                                    try {
                                                        git.check(sshAddress(todoFile.trim()))
                                                        fileMessage = "Connected"
                                                    } catch (e: Exception) {
                                                        gitFailed("Not connected", "Connection check failed", e)
                                                    }
                                                    cloning = false
                                                    // The message stands above the buttons and may be out of view.
                                                    scroll.animateScrollTo(0)
                                                }
                                            },
                                            enabled = address && !cloning,
                                            modifier = Modifier.testTag("settings-check-connection"),
                                        ) {
                                            Text("Check connection")
                                        }
                                        // At the address and not at the end of the dialog, where Save stands: a clone saves nothing of the dialog.
                                        Button(
                                            onClick = {
                                                cloning = true
                                                fileFailed = false
                                                fileMessage = "Cloning"
                                                scope.launch {
                                                    try {
                                                        // [impl->dsn~clone-by-address~1]
                                                        // The settings keep the address: a clone that is gone is cloned again from it.
                                                        val cloned = sshAddress(todoFile.trim())
                                                        git.clone(cloned)
                                                        onOpenFile(cloned)
                                                    } catch (e: Exception) {
                                                        gitFailed("Not cloned", "Clone failed", e)
                                                    }
                                                    cloning = false
                                                    scroll.animateScrollTo(0)
                                                }
                                            },
                                            enabled = address && !cloning,
                                            modifier = Modifier.testTag("settings-clone"),
                                        ) {
                                            Text("Clone")
                                        }
                                    }
                                }
                                if (chooseFileNote != null) Text(chooseFileNote, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("settings-choose-file-note"))
                                // [impl->dsn~web-files~1]
                                if (downloads.isNotEmpty()) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        downloads.forEachIndexed { index, (title, download) ->
                                            OutlinedButton(onClick = download, modifier = Modifier.testTag("settings-download-$index")) { Text(title) }
                                        }
                                    }
                                    Text("The ZIP archive holds the todo.txt file with its notes and the other files next to it.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            // [impl->dsn~shared-lists-setting~1]
                            // [impl->dsn~web-files~1]
                            // Without git and without folders there is no way to add a list.
                            if (git != null || chooseFolder != null || sharedLists.isNotBlank()) SharedListsSection(sharedLists, { sharedLists = it }, git, chooseFolder, onGitFailed, clipboard, uriHandler)
                            // [impl->dsn~busy-plan~1]
                            if (planMember != null) {
                                // [impl->dsn~plan-of-a-member~1]
                                // First among the settings of the family and with the choice above its text: who the device belongs to decides what the rest means.
                                Text("This device belongs to", style = MaterialTheme.typography.titleMedium)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (member in listOf("") + members) {
                                        FilterChip(
                                            colors = selectedChipColors(),
                                            selected = planOf == member,
                                            onClick = { planOf = member },
                                            label = { Text(member.ifEmpty { "Nobody" }) },
                                            modifier = Modifier.testTag("settings-plan-member-${member.ifEmpty { "nobody" }}"),
                                        )
                                    }
                                }
                                Text(
                                    "The tasks of the list of that member are planned on this device with those of its own file, and the tasks of the other members are not. " +
                                        "The family view of every device shows the times of this plan as Busy in the column of the member: " +
                                        "a task of the list of the member with its text, any other as a time only. " +
                                        "On a shared device, choose Nobody, which also takes these times back.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            // [impl->dsn~absences~1]
                            if (memberCalendars != null) {
                                Text("Calendars of the members", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "The address stays on this device. The times of the events of the calendar are written into the list of the member as Absent, " +
                                        "which every device of the family shows, without what the events are unless the calendar is marked so. " +
                                        "Enter the link to the iCalendar file, as Outlook and Google Calendar publish it for a calendar, on a device of the member and not on a shared one; several links are separated by a blank.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                for (member in members) {
                                    calendarsOfMembers[member].orEmpty().forEachIndexed { index, (address, titles) ->
                                        fun set(new: Pair<String, Boolean>) {
                                            // A field that is filled is followed by an empty one, for a further calendar of the member.
                                            calendarsOfMembers[member] = calendarsOfMembers[member].orEmpty().toMutableList().also { it[index] = new }
                                                .let { if (it.last().first.isBlank()) it else it + ("" to false) }
                                        }
                                        val tag = member + if (index > 0) "-$index" else ""
                                        OutlinedTextField(
                                            value = address,
                                            onValueChange = { set(it to titles) },
                                            label = { Text("${if (index == 0) "Calendar" else "Further calendar"} of $member (optional)") },
                                            singleLine = true,
                                            // An address is no word that a keyboard should correct.
                                            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Uri),
                                            modifier = Modifier.fillMaxWidth().testTag("settings-member-calendar-$tag"),
                                        )
                                        // [impl->dsn~absence-titles~1]
                                        // Nothing to decide without a calendar.
                                        if (address.isNotBlank()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth().toggleable(titles, role = Role.Checkbox) { set(address to it) }.testTag("settings-member-titles-$tag"),
                                            ) {
                                                Checkbox(checked = titles, onCheckedChange = null, modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp))
                                                Text("Show the family what the events of this calendar are, instead of Absent", modifier = Modifier.padding(bottom = 12.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            if (git != null) {
                                Text("Git repository", style = MaterialTheme.typography.titleMedium)
                                // [impl->dsn~committer~1]
                                CommitterField("Name of the commits", committerName, { committerName = it }, defaultCommitterName, "settings-committer-name")
                                CommitterField("Email address of the commits", committerEmail, { committerEmail = it }, defaultCommitterEmail, "settings-committer-email")
                                GitSection(git, clipboard, uriHandler, deployKeyPage(todoFile))
                            }
                        }
                        "Tasks" -> {
                            Row(
                                Modifier.fillMaxWidth().toggleable(value = writeDates, onValueChange = { writeDates = it }, role = Role.Checkbox)
                                    .testTag("settings-write-dates"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(checked = writeDates, onCheckedChange = null, modifier = Modifier.padding(6.dp))
                                Text("Write creation and completion dates into the file")
                            }
                            OutlinedTextField(
                                value = topCount,
                                onValueChange = { topCount = it },
                                label = { Text("Number of tasks for the filter option of the first tasks") },
                                isError = topCountValue == null,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("settings-top-count"),
                            )
                            columns?.let { text ->
                                ConfigField(
                                    "Board columns by filter", text, { columns = it }, "Next = -@waiting -#someday\nWaiting = @waiting",
                                    "One column per line as title = filter.", "settings-board-columns",
                                )
                            }
                            // [impl->dsn~priority-names~1]
                            priorities?.let { text ->
                                ConfigField(
                                    "Names of the priorities", text, { priorities = it }, "A = 1\nB = 2\nC = 3",
                                    "One priority per line as letter = name. The tasks show the names, and a task is given one of these priorities; the file keeps the letters.",
                                    "settings-priorities",
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PRIORITY_PRESETS.forEachIndexed { index, names ->
                                        AssistChip(
                                            onClick = { priorities = PriorityNames.lines(names) },
                                            label = { Text(if (names.isEmpty()) "Letters" else names.joinToString(", ")) },
                                            modifier = Modifier.testTag("settings-priorities-preset-$index"),
                                        )
                                    }
                            }
                            }
                            // [impl->dsn~label-links~1]
                            links?.let { text ->
                                ConfigField(
                                    "Links of projects and contexts", text, { links = it }, "+Fair = https://example.org/fair\n@phone = https://example.org/numbers",
                                    "One link per line as label = link, the label with its sign: + for a project, @ for a context, # for a hashtag. The menu of the label opens the link.",
                                    "settings-links",
                                    completions = mapOf('+' to knownProjects, '@' to knownContexts),
                                )
                            }
                            // [impl->dsn~new-task-defaults~1]
                            newTaskDefaults?.let { text ->
                                ConfigField(
                                    "New task", text, { newTaskDefaults = it }, "priority = C\ndue = next weekend",
                                    "What the dialog of a new task starts with: priority = a priority, and due = a day of the menu of the due date, such as tomorrow or next weekend, or an interval such as 10d. Without lines, a new task starts empty.",
                                    "settings-new-task",
                                )
                            }
                            // [impl->dsn~project-contexts~2]
                            contexts?.let { text ->
                                ConfigField(
                                    "Projects of contexts", text, { contexts = it }, "@errands = +Fair\n@home = +Garden +Fair>Booth",
                                    "One context per line as @context = +project +project. A project that is added to a task in its dialog brings the contexts that list it along.",
                                    "settings-project-contexts",
                                    completions = mapOf('+' to knownProjects, '@' to knownContexts),
                                )
                            }
                            // [impl->dsn~share-actions~1]
                            actions?.let { text ->
                                ConfigField(
                                    "Share actions", text, { actions = it }, "inbox = {}\nreading = {} @research>reading due:2w dur:1h",
                                    "What sharing a text to koppter on Android adds: one action per line as title = task; {} stands for the shared text. A priority stands at the start, as in (B) {}; without one, the task has the priority ${ShareAction.DEFAULT_PRIORITY}.",
                                    "settings-share-actions",
                                    problem = ShareAction.parse(text).mapNotNull { it.problem }.joinToString("\n").ifEmpty { null },
                                    completions = mapOf('+' to knownProjects, '@' to knownContexts),
                                )
                            }
                        }
                        "Colors" -> {
                            RadioRow(ColorTheme.entries.map { it to it.title + it.dark?.let { dark -> if (dark) " (dark)" else " (light)" }.orEmpty() }, settings.theme, tag = "settings-theme", onSelect = { onColors(it, settings.appearance) })
                            // A palette with one variant leaves nothing to choose.
                            if (settings.theme.dark == null) {
                                RadioRow(Appearance.entries.map { it to it.title }, settings.appearance, tag = "settings-appearance", onSelect = { onColors(settings.theme, it) })
                            }
                        }
                        "Integrations" -> {
                            if (outlookBlocks != null) {
                                // [impl->dsn~outlook-blocks~1]
                                Text("Outlook", style = MaterialTheme.typography.titleMedium)
                                CommitterField(
                                    "Account of the calendar", outlookCalendar, { outlookCalendar = it }, "Default account", "settings-outlook-calendar",
                                    "The name of the account in Outlook, such as its email address. Its main calendar takes the plan as private, tentative appointments whose subject ends with ${OutlookCalendar.MARK}.",
                                )
                                OutlinedTextField(
                                    value = outlookWeeks,
                                    onValueChange = { outlookWeeks = it },
                                    label = { Text("Weeks of the plan in Outlook") },
                                    supportingText = { Text("Planning writes the blocks of so many weeks from today to Outlook and replaces those it wrote before; 0 writes nothing.") },
                                    isError = outlookWeeksValue == null,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("settings-outlook-weeks"),
                                )
                                // [impl->dsn~outlook-busy~1]
                                CommitterField(
                                    "Further accounts with busy times", outlookBusyCalendars, { outlookBusyCalendars = it }, "None", "settings-outlook-busy-calendars",
                                    "Names of accounts in Outlook, separated by blanks. Their main calendars count as busy when planning and are shown in Today and Week; the plan is not written to them.",
                                )
                                // [impl->dsn~outlook-mirror~1]
                                Row(
                                    Modifier.fillMaxWidth().toggleable(value = outlookMirror, onValueChange = { outlookMirror = it }, role = Role.Checkbox)
                                        .testTag("settings-outlook-mirror"),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(checked = outlookMirror, onCheckedChange = null, modifier = Modifier.padding(6.dp))
                                    Column {
                                        Text("Copy the appointments for the devices without Outlook")
                                        Text(
                                            "Each plan writes ${OutlookCalendar.mirrorName(host)} next to todo.txt, which the synchronization passes on to the other devices. " +
                                                "It holds the times and subjects of the busy appointments of the next year; a phone and the other computers show them and plan around them.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                ClearBlocksButton(
                                    "Outlook", outlookCalendar.trim().ifEmpty { "the default account" }, "They go to the deleted items of Outlook",
                                    "settings-outlook", { outlookBlocks.count(outlookCalendar) }, { outlookBlocks.clear(outlookCalendar) },
                                )
                                }
                            if (calDav != null) CalDavSection(calDav, calDavSetup) { calDavSetup = it }
                            if (syncsContextSwitcher) {
                                // [impl->dsn~contextswitcher-sync~1]
                                Text("ContextSwitcher", style = MaterialTheme.typography.titleMedium)
                                Row(
                                    Modifier.fillMaxWidth().toggleable(value = contextSwitcherSync, onValueChange = { contextSwitcherSync = it }, role = Role.Checkbox)
                                        .testTag("settings-contextswitcher-sync"),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(checked = contextSwitcherSync, onCheckedChange = null, modifier = Modifier.padding(6.dp))
                                    Text("Send the projects and contexts of the filter to ContextSwitcher, and take those it sends")
                                }
                            }
                            if (opensLatex) {
                                // [impl->dsn~latex-open~1]
                                Text("LaTeX", style = MaterialTheme.typography.titleMedium)
                                CommitterField(
                                    "Program that opens a TODO", latexEditor, { latexEditor = it }, "Program of the system", "settings-latex-editor",
                                    "The label LaTeX of a task opens its TODO with it; {file} and {line} stand for where the TODO is, such as code --goto {file}:{line}.",
                                )
                            }
                        }
                        "Device" -> {
                            // [impl->dsn~android-home-screen~1]
                            Row(
                                Modifier.fillMaxWidth().toggleable(value = home, onValueChange = { home = it }, role = Role.Checkbox).testTag("settings-home-screen"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(checked = home, onCheckedChange = null, modifier = Modifier.padding(6.dp))
                                Text("Offer koppter as the home screen of this device")
                            }
                            Text(
                                "For a device that shows koppter alone, such as a tablet on a desk. " +
                                    "After Save, Android shows its setting for the home app: choose koppter there. " +
                                    "The settings of Android stay in reach from the notifications; without the check mark, koppter is no home app anymore.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
                // [impl->dsn~share-log~1]
                if (shareLog != null) {
                    TextButton(onClick = shareLog, modifier = Modifier.testTag("settings-share-log")) { Text("Share log") }
                }
                // [impl->dsn~build-version~1]
                if (version != null) {
                    // A long press copies the hash of the commit, for a report of a problem; the text ends `<hash> (<date>)`.
                    var copied by remember { mutableStateOf(false) }
                    val commit = version.substringBefore(" (").substringAfterLast(' ')
                    Text(
                        if (copied) "$version · Copied $commit" else version,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .combinedClickable(onClick = {}, onLongClick = {
                                scope.launch { clipboard.setClipEntry(plainText(commit)) }
                                copied = true
                            })
                            .testTag("settings-version"),
                    )
                }
            }
        }
    }
}

/**
 * The shared lists as rows, each with its context, its address or file, and buttons that check its connection and remove it;
 * below them, what adds a list: the address of a repository to clone, or a folder to choose.
 * The removal of a list leaves its clone alone.
 */
// [impl->dsn~shared-lists-setting~1]
@Composable
private fun SharedListsSection(
    sharedLists: String,
    onChange: (String) -> Unit,
    git: GitSetupActions?,
    chooseFolder: (suspend () -> String?)?,
    onGitFailed: (String, Exception) -> Unit,
    clipboard: Clipboard,
    uriHandler: UriHandler,
) {
    val scope = rememberCoroutineScope()
    val entries = SharedLists.entries(sharedLists)
    var address by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    /** The last message of each entry, of the address to clone under the key "" and of the folder to add under [FOLDER], with whether it reports a failure. */
    var messages by remember { mutableStateOf(mapOf<String, Pair<String, Boolean>>()) }
    fun add(entry: String) {
        if (entry !in entries) onChange((entries + entry).joinToString("\n"))
    }
    // Asked once: on a device with a key of its own, the first call creates that key.
    val ownKey = remember { git?.let { runCatching(it::publicKey).getOrNull() } != null }
    fun failed(key: String, shown: String, logged: String, e: Exception) {
        onGitFailed(logged, e)
        // A server that knows the key of the device from another repository answers that it does not find this one.
        messages += key to ("$shown: ${failureText(e)}" + (if (ownKey) "\nIs the key that this device has for this repository registered with the server?" else "") to true)
    }

    Text("Shared lists", style = MaterialTheme.typography.titleMedium)
    Text(
        "Lists in repositories of their own, such as one shared with a household. Their tasks show with the name of the repository as context, such as @household;" +
            " a task with that context is written into that list, with its note and its images, and so are the entries of its ice_recur.txt.",
        style = MaterialTheme.typography.bodySmall,
    )
    entries.forEachIndexed { index, entry ->
        val name = SharedLists.name(entry)
        Column(Modifier.fillMaxWidth().testTag("settings-shared-list-$index")) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("@$name", style = MaterialTheme.typography.bodyLarge)
                    Text(entry, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (git != null && isGitAddress(entry)) {
                    OutlinedButton(
                        onClick = {
                            busy = true
                            messages += entry to ("Checking" to false)
                            scope.launch {
                                try {
                                    git.check(entry)
                                    messages += entry to ("Connected" to false)
                                } catch (e: Exception) {
                                    failed(entry, "Not connected", "Connection check of a shared list failed", e)
                                }
                                busy = false
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.testTag("settings-shared-check-$index"),
                    ) { Text("Check") }
                }
                TextButton(onClick = { onChange((entries - entry).joinToString("\n")) }, modifier = Modifier.testTag("settings-shared-remove-$index")) { Text("Remove") }
            }
            if (entries.count { SharedLists.name(it) == name } > 1) {
                Text("Another list has the context @$name as well; its tasks go to the first of them.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            messages[entry]?.let { (message, failure) ->
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (failure) MaterialTheme.colorScheme.error else Color.Unspecified,
                    modifier = Modifier.testTag("settings-shared-message-$index"),
                )
                if (failure && ownKey && git != null && isGitAddress(entry)) RepositoryKeyButton(git, entry, "Check", "settings-shared-key-$index", clipboard, uriHandler)
            }
        }
    }
    if (git != null) {
        // [impl->dsn~shared-list-clone~1]
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = address,
                onValueChange = { address = if (it.length > address.length + 1) sshAddress(it) else it },
                label = { Text("Address of a shared repository") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("settings-shared-address"),
            )
            Button(
                onClick = {
                    busy = true
                    messages += "" to ("Cloning" to false)
                    scope.launch {
                        try {
                            // The settings keep the address: a clone that is gone is cloned again from it.
                            val cloned = sshAddress(address.trim())
                            git.cloneShared(cloned)
                            add(cloned)
                            address = ""
                            messages += "" to ("Cloned. After Save, its tasks show with the context @${SharedLists.name(cloned)}." to false)
                        } catch (e: Exception) {
                            failed("", "Not cloned", "Clone of a shared list failed", e)
                        }
                        busy = false
                    }
                },
                enabled = isGitAddress(address.trim()) && !busy,
                modifier = Modifier.testTag("settings-clone-shared"),
            ) { Text("Clone") }
        }
        // Directly below the button that it answers, above what helps against a failure.
        Message(messages[""], "settings-shared-message")
        // [impl->dsn~key-per-repository~1]
        if (ownKey && isGitAddress(address.trim())) RepositoryKeyButton(git, sshAddress(address.trim()), "Clone", "settings-shared-key", clipboard, uriHandler)
    }
    if (chooseFolder != null) {
        OutlinedButton(
            onClick = {
                scope.launch {
                    try {
                        // A folder behind a document provider, as on Android, has no repository that the list could be synchronized with.
                        chooseFolder()?.let { if (it.endsWith(".txt")) add(it) else messages += FOLDER to ("Not added: a shared list needs a folder of the file system" to true) }
                    } catch (e: Exception) {
                        messages += FOLDER to ("Not chosen: ${e.message ?: e}" to true)
                    }
                }
            },
            modifier = Modifier.testTag("settings-shared-choose-folder"),
        ) { Text("Add folder") }
        Message(messages[FOLDER], "settings-shared-folder-message")
    }
}

/** No address and no entry of the shared lists: the key of the message about a folder. */
private const val FOLDER = "\n"

@Composable
private fun Message(message: Pair<String, Boolean>?, tag: String) {
    val (text, failure) = message ?: return
    Text(text, style = MaterialTheme.typography.bodySmall, color = if (failure) MaterialTheme.colorScheme.error else Color.Unspecified, modifier = Modifier.testTag(tag))
}

/**
 * Copies the key that the device has for the repository of a shared list alone and, for a repository of one of the [FORGES], opens the page that adds it.
 * The key is created with the first click: an address that is still typed gets none.
 */
// [impl->dsn~key-per-repository~1]
@Composable
private fun RepositoryKeyButton(git: GitSetupActions, address: String, retry: String, tag: String, clipboard: Clipboard, uriHandler: UriHandler) {
    val scope = rememberCoroutineScope()
    val page = deployKeyPage(address)
    /** What the last click led to, with whether it failed. */
    var result by remember(address) { mutableStateOf<Pair<String, Boolean>?>(null) }
    OutlinedButton(
        onClick = {
            scope.launch {
                try {
                    val key = git.publicKeyOf(address) ?: return@launch
                    clipboard.setClipEntry(plainText(key))
                    result = "The key is copied to the clipboard." to false
                    page?.let { uriHandler.openUri(it.second) }
                } catch (e: Exception) {
                    result = "No key: ${e.message ?: e}" to true
                }
            }
        },
        modifier = Modifier.testTag(tag),
    ) { Text(if (page != null) "Copy the key and open ${page.first.name} to add it" else "Copy the key of this repository") }
    Message(result, "$tag-result")
    Text(
        "This device has a key for this repository alone: a server such as GitHub accepts a deploy key for one repository only. " +
            (if (page != null) "On the page of ${page.first.name}, ${page.first.keySteps}." else "Register it with the git server as a deploy key with write access.") +
            " Then choose $retry here.",
        style = MaterialTheme.typography.bodySmall,
    )
}

/** A field for a block of the configuration file: lines of the form `key = value`, with an example shown while it is empty. */
@Composable
private fun ConfigField(
    title: String,
    value: String,
    onChange: (String) -> Unit,
    example: String,
    help: String,
    tag: String,
    /** The known names by their sign, such as `+` for the projects: a word at the cursor that starts with the sign offers them. */
    completions: Map<Char, List<String>> = emptyMap(),
    /** What is probably not meant in the value, shown in place of the help; it is saved nevertheless. */
    problem: String? = null,
) {
    val style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
    // The cursor tells the word that is typed; a value set from outside, such as a preset, replaces the field.
    var field by remember { mutableStateOf(TextFieldValue(value)) }
    if (field.text != value) field = TextFieldValue(value, TextRange(value.length))
    val cursor = field.selection.start
    val start = field.text.lastIndexOfAny(charArrayOf(' ', '\n', '\t', ','), cursor - 1) + 1
    val word = field.text.substring(start, cursor)
    val sign = word.firstOrNull()
    val typed = word.drop(1)
    // As in the dialog of a task, any part of the name counts, so that `rea` finds `research>reading`.
    val suggestions = if (field.selection.collapsed && sign != null) {
        completions[sign].orEmpty().filter { it != typed && it.contains(typed, ignoreCase = true) }.take(8)
    } else {
        emptyList()
    }
    Column {
        // The title stands above the field: as a label in it, it would hide the example until the field has the focus.
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = field,
            onValueChange = {
                field = it
                if (it.text != value) onChange(it.text)
            },
            // Paler than the placeholder of Material, which is hard to tell from lines that were typed.
            placeholder = { Text(example, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
            isError = problem != null,
            supportingText = {
                if (problem != null) {
                    Text(problem, Modifier.testTag("$tag-problem"))
                } else {
                    Text("$help ${if (value.isEmpty()) "The pale lines are an example. " else ""}Kept in ${ConfigFile.NAME} next to the todo.txt file.")
                }
            },
            textStyle = style,
            minLines = maxOf(2, example.lines().size),
            modifier = Modifier.fillMaxWidth().testTag(tag),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (name in suggestions) {
                SuggestionChip(
                    onClick = {
                        val inserted = "$sign$name"
                        val text = field.text.substring(0, start) + inserted + field.text.substring(cursor)
                        field = TextFieldValue(text, TextRange(start + inserted.length))
                        onChange(text)
                    },
                    label = { Text("$sign$name") },
                    modifier = Modifier.testTag("$tag-suggest-$name"),
                )
            }
        }
    }
}

/** Counts and deletes the blocks of koppter in the main calendar of an account of Outlook, named as in Outlook; blank for the default account. */
interface OutlookBlockActions {
    suspend fun count(calendar: String): Int
    suspend fun clear(calendar: String): Int
}

/**
 * The account on a CalDAV server and, once its calendars were found, what each of them is used for.
 * Other fields for the server or the user forget the calendars, as the password would otherwise go to the server of before.
 */
// [impl->dsn~caldav-setup~1]
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalDavSection(bridge: CalDavBridge, setup: CalDavSetup, onChange: (CalDavSetup) -> Unit) {
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    Text("CalDAV", style = MaterialTheme.typography.titleMedium)
    Text(
        "Sign in, find the calendars, and choose which ones block time and which one takes the plan.",
        style = MaterialTheme.typography.bodySmall,
    )
    CommitterField(
        "Address of the server", setup.server, { onChange(setup.copy(server = it, calendars = emptyList())) }, "https://cloud.example.org", "settings-caldav-server",
        "Such as Nextcloud, Radicale, Fastmail or iCloud (https://caldav.icloud.com). Google and Microsoft do not take a password here.",
        enabled = !searching,
    )
    CommitterField("Username", setup.user, { onChange(setup.copy(user = it, calendars = emptyList())) }, "Empty", "settings-caldav-user", "", enabled = !searching)
    CommitterField(
        "Password", setup.password, { onChange(setup.copy(password = it)) }, "Empty", "settings-caldav-password",
        "Best a password for this application alone, which many servers offer. It is kept unencrypted in the settings of this device and is not synchronized.",
        secret = true, enabled = !searching,
    )
    FilledTonalButton(
        onClick = {
            searching = true
            failed = false
            message = "Searching"
            scope.launch {
                try {
                    val found = withContext(Dispatchers.Default) { bridge.calendars(setup) }
                    // The use that a calendar has stays.
                    onChange(setup.copy(calendars = found.map { new -> setup.calendars.firstOrNull { it.url == new.url }?.copy(name = new.name) ?: new }))
                    message = if (found.isEmpty()) "The account has no calendar for events." else "Found ${found.size}. Choose what each calendar is for, then Save."
                } catch (e: Exception) {
                    failed = true
                    message = "Not found: ${e.message ?: e}"
                }
                searching = false
            }
        },
        enabled = !searching && setup.server.isNotBlank() && setup.user.isNotBlank(),
        modifier = Modifier.testTag("settings-caldav-find"),
    ) { Text("Find calendars") }
    if (message.isNotEmpty()) {
        Text(
            message, style = MaterialTheme.typography.bodySmall, color = if (failed) MaterialTheme.colorScheme.error else Color.Unspecified,
            modifier = Modifier.testTag("settings-caldav-message"),
        )
    }
    if (setup.calendars.isEmpty()) return
    Text(
        "Busy times: nothing is planned into the events, and Today and Week show them.\n" +
            "Takes the plan: for one calendar only. Each plan writes its blocks of ${CalDav.WEEKS} weeks there and replaces those it wrote before; other events are not touched.",
        style = MaterialTheme.typography.bodySmall,
    )
    setup.calendars.forEachIndexed { index, calendar ->
        Column {
            Text(calendar.name, style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = calendar.busy,
                    onClick = { onChange(setup.copy(calendars = setup.calendars.map { if (it == calendar) it.copy(busy = !it.busy) else it })) },
                    label = { Text("Busy times") },
                    leadingIcon = if (calendar.busy) ({ Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp)) }) else null,
                    modifier = Modifier.testTag("settings-caldav-busy-$index"),
                )
                FilterChip(
                    selected = calendar.plan,
                    // One calendar takes the plan: choosing another one takes it from the first.
                    onClick = { onChange(setup.copy(calendars = setup.calendars.map { it.copy(plan = it.url == calendar.url && !calendar.plan) })) },
                    label = { Text("Takes the plan") },
                    leadingIcon = if (calendar.plan) ({ Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp)) }) else null,
                    modifier = Modifier.testTag("settings-caldav-plan-$index"),
                )
            }
        }
    }
    // [impl->dsn~caldav-clear~1]
    setup.planCalendar?.let { calendar ->
        ClearBlocksButton(
            calendar.name, calendar.name, "They are deleted on the server", "settings-caldav",
            { withContext(Dispatchers.Default) { bridge.countBlocks(setup, calendar.url) } }, { withContext(Dispatchers.Default) { bridge.clearBlocks(setup, calendar.url) } },
        )
    }
}

/**
 * Deletes the blocks of koppter from a calendar of [service] after the user confirmed their number.
 * Which appointments are koppter's is decided by [count] and [clear]: AnchorHub knows them by marks that only it sets, CalDAV by their UID.
 */
// [impl->dsn~outlook-clear~1]
// [impl->dsn~caldav-clear~1]
@Composable
private fun ClearBlocksButton(service: String, name: String, afterwards: String, tag: String, count: suspend () -> Int, clear: suspend () -> Int) {
    val scope = rememberCoroutineScope()
    var message by remember(name) { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }
    var confirm by remember(name) { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf(false) }
    fun run(action: suspend () -> Unit) {
        busy = true
        failed = false
        scope.launch {
            try {
                action()
            } catch (e: Exception) {
                failed = true
                message = "$service did not answer: ${e.message ?: e}"
            }
            busy = false
        }
    }
    OutlinedButton(
        onClick = {
            message = ""
            run {
                val number = count()
                if (number == 0) message = "There are no blocks of koppter in the calendar of $name." else confirm = number
            }
        },
        enabled = !busy,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.testTag("$tag-clear"),
    ) { Text("Remove koppter's blocks from $service") }
    if (message.isNotEmpty()) {
        Text(message, style = MaterialTheme.typography.bodySmall, color = if (failed) MaterialTheme.colorScheme.error else Color.Unspecified, modifier = Modifier.testTag("$tag-clear-message"))
    }
    confirm?.let { number ->
        AlertDialog(
            properties = dialogProperties(),
            onDismissRequest = { confirm = null },
            title = { Text("Remove $number blocks?") },
            text = { Text("The calendar of $name has $number appointments that koppter wrote. $afterwards; other appointments are not touched.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirm = null
                        run { message = "Removed ${clear()} blocks from the calendar of $name." }
                    },
                    modifier = Modifier.testTag("$tag-clear-confirm"),
                ) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Cancel") } },
        )
    }
}

/** A field whose [default], which applies while it is empty, stands in it in gray. */
@Composable
private fun CommitterField(
    title: String,
    value: String,
    onChange: (String) -> Unit,
    default: String,
    tag: String,
    help: String = "Empty: that of the git configuration, otherwise the value in gray.",
    secret: Boolean = false,
    enabled: Boolean = true,
) {
    Column {
        // The title stands above the field: as a label in it, it would hide the default until the field has the focus.
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(default, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
            supportingText = help.takeIf { it.isNotEmpty() }?.let { { Text(it) } },
            visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = if (secret) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default,
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag(tag),
        )
    }
}

/** The public key of the device, where the application has a key of its own. */
// [impl->dsn~git-setup-dialog~1]
@Composable
private fun GitSection(git: GitSetupActions, clipboard: Clipboard, uriHandler: UriHandler, deployKeyPage: Pair<Forge, String>?) {
    val scope = rememberCoroutineScope()
    val publicKey = remember { runCatching(git::publicKey).getOrElse { "No key: ${it.message}" } } ?: return

    var copied by remember { mutableStateOf(false) }
    Text(
        "Public SSH key of this device. Register it with the git server as a deploy key with write access. " +
            if (copied) "Copied to the clipboard." else "A tap on the key copies it.",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.testTag("settings-public-key-help"),
    )
    // A tap copies the whole key: selecting a line of some hundred characters on a touch screen does not work well.
    Surface(
        onClick = {
            scope.launch { clipboard.setClipEntry(plainText(publicKey)) }
            copied = true
        },
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth().testTag("settings-public-key"),
    ) {
        Text(publicKey, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(8.dp))
    }
    // The APIs for deploy keys need a login with the rights of an administrator; the page in the browser has that login already.
    if (deployKeyPage != null) {
        val (forge, page) = deployKeyPage
        OutlinedButton(
            onClick = {
                scope.launch { clipboard.setClipEntry(plainText(publicKey)) }
                copied = true
                uriHandler.openUri(page)
            },
            modifier = Modifier.testTag("settings-add-key"),
        ) { Text("Copy the key and open ${forge.name} to add it") }
        Text("On the page of ${forge.name}, ${forge.keySteps}.", style = MaterialTheme.typography.bodySmall)
    }
}
