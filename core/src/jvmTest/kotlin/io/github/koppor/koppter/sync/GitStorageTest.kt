package io.github.koppor.koppter.sync

import io.github.koppor.koppter.storage.defaultCommitterEmail
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.transport.URIish
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.appendText
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class GitStorageTest {
    private val root = Files.createTempDirectory("koppter-git")
    private val remote = root.resolve("remote.git").also {
        Git.init().setBare(true).setInitialBranch("main").setDirectory(it.toFile()).call().close()
    }

    /** A device: a repository of its own with the shared remote. */
    private fun device(name: String): GitStorage {
        val directory = root.resolve(name)
        val git = Git.init().setInitialBranch("main").setDirectory(directory.toFile()).call()
        git.remoteAdd().setName("origin").setUri(URIish(remote.toUri().toString())).call()
        return storage(directory)
    }

    private fun storage(directory: Path): GitStorage {
        val file = directory.resolve("todo.txt")
        return GitStorage(file, assertNotNull(GitStorage.repositoryOf(file)))
    }

    private fun messages(directory: String): List<String> =
        Git.open(root.resolve(directory).toFile()).use { git -> git.log().call().map { it.shortMessage } }

    // [utest->dsn~commit-per-change~1]
    @Test
    fun everyChangeIsACommitWithTheChangeAsMessage() {
        val phone = device("phone")
        phone.write("Call Mom\n", "Add task: Call Mom")
        phone.write("x Call Mom\n", "Complete task: Call Mom")
        phone.write("x Call Mom\n", "Nothing changed")
        assertEquals(listOf("Complete task: Call Mom", "Add task: Call Mom"), messages("phone"))
    }

    // [utest->dsn~commit-per-change~1]
    @Test
    fun aChangeIsCommittedWhileTheRemoteIsNotReachableAndPushedLater() {
        val phone = device("phone")
        val gone = root.resolve("gone.git")
        Files.move(remote, gone)
        phone.write("Read the shared article\n", "Add task: Read the shared article")
        assertEquals(listOf("Add task: Read the shared article"), messages("phone"))
        Files.move(gone, remote)
        phone.synchronizeNow()
        assertEquals(listOf("Add task: Read the shared article"), Git.open(remote.toFile()).use { git -> git.log().call().map { it.shortMessage } })
    }

    // [utest->dsn~committer~1]
    @Test
    fun theCommitterOfTheSettingsComesBeforeThatOfTheGitConfiguration() {
        val directory = root.resolve("laptop")
        Git.init().setInitialBranch("main").setDirectory(directory.toFile()).call().use { git ->
            // Set in the repository, so that the configuration of the user who runs the test does not count.
            git.repository.config.apply {
                setString("user", null, "name", "Repo User")
                setString("user", null, "email", "repo@example.org")
            }.save()
        }
        val file = directory.resolve("todo.txt")
        val repository = assertNotNull(GitStorage.repositoryOf(file))
        GitStorage(file, repository).write("Call Mom\n", "Add task: Call Mom")
        GitStorage(file, repository, committerName = "Ada").write("x Call Mom\n", "Complete task: Call Mom")

        val idents = Git.open(directory.toFile()).use { git -> git.log().call().map { "${it.committerIdent.name} <${it.committerIdent.emailAddress}>" } }
        assertEquals(listOf("Ada <repo@example.org>", "Repo User <repo@example.org>"), idents)
    }

    // [utest->dsn~reflog-email~1]
    @Test
    fun theReflogNamesTheEmailAddressOfTheApplicationWhereGitHasNone() {
        device("phone").write("Call Mom\n", "Add task: Call Mom")
        Git.open(root.resolve("phone").toFile()).use { git ->
            assertEquals(defaultCommitterEmail, git.reflog().call().first().who.emailAddress)
        }
    }

    // [utest->dsn~templates-file~1]
    @Test
    fun templatesEditedInAnotherProgramAreCommittedAtTheNextSynchronization() {
        val desktop = device("desktop")
        desktop.write("Call Mom\n", "Add task: Call Mom")
        root.resolve("desktop/task-templates.md").toFile().writeText("# Trip\nBook the train\n")
        desktop.synchronizeNow()
        assertEquals("Update todo.txt", messages("desktop").first())
        assertEquals("# Trip\nBook the train\n", device("phone").also { it.synchronizeNow() }.let { root.resolve("phone/task-templates.md").toFile().readText() })
    }

    // [utest->dsn~git-sync~1]
    @Test
    fun aSecondDeviceReceivesTheChanges() {
        val phone = device("phone")
        phone.write("Call Mom\n", "Add task: Call Mom")
        phone.synchronizeNow()

        val desktop = device("desktop")
        desktop.synchronizeNow()
        assertEquals("Call Mom\n", desktop.read())

        desktop.write("x Call Mom\n", "Complete task: Call Mom")
        desktop.synchronizeNow()
        phone.synchronizeNow()
        assertEquals("x Call Mom\n", phone.read())
    }

    // [utest->dsn~git-sync~1]
    @Test
    fun concurrentChangesOnTwoDevicesAreMergedWithoutConflict() {
        val phone = device("phone")
        phone.write("Call Mom\nBuy milk\n", "Add tasks")
        phone.synchronizeNow()
        val desktop = device("desktop")
        desktop.synchronizeNow()

        // Both change adjacent lines, which a textual merge reports as a conflict.
        phone.write("x Call Mom\nBuy milk\n", "Complete task: Call Mom")
        desktop.write("Call Mom\nBuy milk +shop\nWater plants\n", "Edit and add")
        phone.synchronizeNow()
        desktop.synchronizeNow()
        phone.synchronizeNow()

        assertEquals("x Call Mom\nBuy milk +shop\nWater plants\n", desktop.read())
        assertEquals(desktop.read(), phone.read())
        assertEquals("Merge remote changes", messages("desktop").first())
    }

    // [utest->dsn~member-lists~1]
    @Test
    fun theListsInTheDirectoriesOfARepositoryAreMergedByLineAsWell() {
        fun member(device: GitStorage, name: String): GitStorage {
            val file = root.resolve("$name/anna/todo.txt").also { Files.createDirectories(it.parent) }
            return GitStorage(file, assertNotNull(GitStorage.repositoryOf(file)))
        }
        val tablet = device("tablet")
        val annaOnTablet = member(tablet, "tablet")
        tablet.write("Buy milk\n", "Add task: Buy milk")
        annaOnTablet.write("Feed the cat\nTidy the room\n", "Add tasks")
        tablet.synchronizeNow()
        val phone = device("phone")
        phone.synchronizeNow()
        val annaOnPhone = member(phone, "phone")
        assertEquals("Feed the cat\nTidy the room\n", annaOnPhone.read())

        // Both change adjacent lines of the list of the member, which a textual merge reports as a conflict.
        annaOnTablet.write("x Feed the cat\nTidy the room\n", "Complete task: Feed the cat")
        annaOnPhone.write("Feed the cat\nTidy the room stars:2\n", "Edit task: Tidy the room")
        // The storage of the main file merges, which has no change of its own.
        tablet.synchronizeNow()
        phone.synchronizeNow()
        tablet.synchronizeNow()

        assertEquals("x Feed the cat\nTidy the room stars:2\n", annaOnPhone.read())
        assertEquals(annaOnPhone.read(), annaOnTablet.read())
        assertEquals("Buy milk\n", phone.read())
    }

    // [utest->dsn~git-sync~1]
    @Test
    fun aChangeByAnotherProgramIsCommittedOnSynchronization() {
        val phone = device("phone")
        phone.write("Call Mom\n", "Add task: Call Mom")
        root.resolve("phone/todo.txt").appendText("Typed in an editor\n")
        phone.synchronizeNow()
        assertEquals("Update todo.txt", messages("phone").first())
        assertEquals("Call Mom\nTyped in an editor\n", root.resolve("phone/todo.txt").readText())
    }

    // [utest->dsn~dates-from-history~1]
    @Test
    fun theDatesOfATaskComeFromTheCommits() {
        val phone = device("phone")
        assertEquals(emptyMap(), phone.dates())
        phone.write("Call Mom\nBuy milk\n", "Add tasks")
        phone.write("x Call Mom\nBuy milk\n", "Complete task: Call Mom")
        val today = java.time.LocalDate.now().toString()
        val dates = phone.dates()
        assertEquals(today, dates.getValue("x Call Mom").added.toString())
        assertEquals(today, dates.getValue("x Call Mom").completed.toString())
        assertNull(dates.getValue("Buy milk").completed)
    }

    // [utest->dsn~git-detection~1]
    @Test
    fun aFileOutsideARepositoryHasNone() {
        // The temporary directory itself could lie in a repository only on an unusual machine.
        assertNull(GitStorage.repositoryOf(Files.createTempDirectory("koppter-plain").resolve("todo.txt")))
        assertNotNull(GitStorage.repositoryOf(root.resolve("phone").also { Git.init().setDirectory(it.toFile()).call() }.resolve("sub/../todo.txt")))
    }

    /** Two devices with the same files, of which each then changes its own. */
    private fun twoDevices(companions: Map<String, String>): Pair<GitStorage, GitStorage> {
        val phone = device("phone")
        companions.forEach(phone::writeCompanion)
        phone.write("Call Mom\nBuy milk\n", "Add tasks")
        phone.synchronizeNow()
        val desktop = device("desktop")
        desktop.synchronizeNow()
        return phone to desktop
    }

    // [utest->dsn~companion-files~1]
    @Test
    fun anImageOfANoteReachesTheOtherDeviceByteForByte() {
        val (phone, desktop) = twoDevices(emptyMap())
        // With the bytes of line ends, which a conversion of text would change.
        val image = byteArrayOf(-1, -40, -1, 0, 13, 10, 26, 10, -128)

        phone.writeCompanionBytes("notes/a1b-1.jpg", image)
        phone.writeCompanion("notes/a1b.md", "![](a1b-1.jpg)\n")
        phone.write("Call Mom note:a1b.md\nBuy milk\n", "Edit task: Call Mom")
        phone.synchronizeNow()
        desktop.synchronizeNow()

        assertEquals(image.toList(), desktop.readCompanionBytes("notes/a1b-1.jpg")?.toList())
    }

    // [utest->dsn~merge-of-companions~1]
    @Test
    fun theScheduleIsMergedLineByLine() {
        val (phone, desktop) = twoDevices(mapOf("ice_recur.txt" to "daily - Check the mail\nweekly ; day Monday - Plan the week\n"))

        // Both change adjacent lines, which a textual merge reports as a conflict.
        phone.writeCompanion("ice_recur.txt", "daily - (A) Check the mail\nweekly ; day Monday - Plan the week\n")
        phone.write("Call Mom\nBuy milk\nWater plants\n", "Add task: Water plants")
        desktop.writeCompanion("ice_recur.txt", "daily - Check the mail\nweekly ; day Friday - Plan the week\nmonthly - Check the account\n")
        desktop.write("x Call Mom\nBuy milk\n", "Complete task: Call Mom")
        phone.synchronizeNow()
        desktop.synchronizeNow()
        phone.synchronizeNow()

        assertEquals("daily - (A) Check the mail\nweekly ; day Friday - Plan the week\nmonthly - Check the account\n", desktop.readCompanion("ice_recur.txt"))
        assertEquals(desktop.readCompanion("ice_recur.txt"), phone.readCompanion("ice_recur.txt"))
        assertEquals("x Call Mom\nBuy milk\nWater plants\n", phone.read())
    }

    // [utest->dsn~merge-of-companions~1]
    @Test
    fun ofTwoPlansTheNewerOneIsTaken() {
        org.junit.Assume.assumeFalse("on Windows the merged calendar.txt has CRLF line ends", System.getProperty("os.name").startsWith("Windows"))
        val (phone, desktop) = twoDevices(mapOf("calendar.txt" to "2026-11-12 09:00-10:00 Call Mom\n", "calendar.ics" to "BEGIN:VCALENDAR\r\nEND:VCALENDAR\r\n"))

        phone.writeCompanion("calendar.txt", "2026-11-12 11:00-12:00 Call Mom\n")
        phone.writeCompanion("calendar.ics", "BEGIN:VCALENDAR\r\nX-PLAN:phone\r\nEND:VCALENDAR\r\n")
        phone.write("Call Mom\nBuy milk\nWater plants\n", "Plan")
        // The time of a commit counts in seconds.
        Thread.sleep(1100)
        desktop.writeCompanion("calendar.txt", "2026-11-12 14:00-15:00 Call Mom\n")
        desktop.writeCompanion("calendar.ics", "BEGIN:VCALENDAR\r\nX-PLAN:desktop\r\nEND:VCALENDAR\r\n")
        desktop.write("x Call Mom\nBuy milk\n", "Plan")
        // The device with the older plan merges as well as the one with the newer plan.
        desktop.synchronizeNow()
        phone.synchronizeNow()
        desktop.synchronizeNow()

        for (device in listOf(phone, desktop)) {
            assertEquals("2026-11-12 14:00-15:00 Call Mom\n", device.readCompanion("calendar.txt"))
            assertEquals("BEGIN:VCALENDAR\r\nX-PLAN:desktop\r\nEND:VCALENDAR\r\n", device.readCompanion("calendar.ics"))
            assertEquals("x Call Mom\nBuy milk\nWater plants\n", device.read())
        }
    }

    // [utest->dsn~git-sync~1]
    @Test
    fun anOrderChangedOnOneDeviceIsKeptWhenTheOtherChangedAnotherFile() {
        val (phone, desktop) = twoDevices(mapOf("notes/abc.txt" to "Ask about the recipe\n"))

        phone.write("Buy milk\nCall Mom\n", "Move task up: Buy milk")
        desktop.writeCompanion("notes/abc.txt", "Ask about the recipe and the photos\n")
        desktop.write("Call Mom\nBuy milk\n", "Edit note")
        desktop.synchronizeNow()
        phone.synchronizeNow()

        assertEquals("Buy milk\nCall Mom\n", phone.read())
        assertEquals("Ask about the recipe and the photos\n", phone.readCompanion("notes/abc.txt"))
    }

    // [utest->dsn~companion-files~1]
    @Test
    fun aCompanionFileIsCommittedWithTheNextChange() {
        val phone = device("phone")
        assertNull(phone.readCompanion("notes/abc.txt"))
        phone.writeCompanion("notes/abc.txt", "Ask about the recipe\n")
        phone.write("Call Mom note:abc.txt\n", "Add task: Call Mom")
        assertEquals("Ask about the recipe\n", phone.readCompanion("notes/abc.txt"))
        phone.synchronizeNow()

        val desktop = device("desktop")
        desktop.synchronizeNow()
        assertEquals("Ask about the recipe\n", desktop.readCompanion("notes/abc.txt"))
        assertEquals(listOf("Add task: Call Mom"), messages("desktop"))
    }

    // [utest->dsn~companion-files~1]
    @Test
    fun aDeletedCompanionFileIsDeletedOnTheOtherDevice() {
        val phone = device("phone")
        phone.writeCompanion("notes/abc.md", "Oat milk\n")
        phone.write("Buy milk note:abc.md\n", "Add task: Buy milk")
        phone.synchronizeNow()
        val desktop = device("desktop")
        desktop.synchronizeNow()

        phone.deleteCompanion("notes/abc.md")
        phone.write("Buy milk\n", "Move task: Buy milk")
        phone.synchronizeNow()
        desktop.synchronizeNow()

        assertNull(desktop.readCompanion("notes/abc.md"))
        assertEquals("Buy milk\n", desktop.read())
    }

    /** The application was stopped between the write of a file next to todo.txt and the commit of it. */
    // [utest->dsn~git-sync~1]
    @Test
    fun aCompanionFileLeftUncommittedByAnEarlierRunDoesNotBlockTheSynchronization() {
        val (phone, desktop) = twoDevices(mapOf("koppter.yml" to "a: 1\nb: 1\nc: 1\nd: 1\ne: 1\n"))
        desktop.writeCompanion("koppter.yml", "a: 2\nb: 1\nc: 1\nd: 1\ne: 1\n")
        desktop.write("Call Mom\nFrom the desktop\n", "Add task")
        desktop.synchronizeNow()

        phone.writeCompanion("koppter.yml", "a: 1\nb: 1\nc: 1\nd: 1\ne: 2\n")
        val restarted = storage(root.resolve("phone"))
        restarted.write("Call Mom\nFrom the phone\n", "Add task")
        restarted.synchronizeNow()
        desktop.synchronizeNow()
        assertEquals(restarted.read(), desktop.read())
        assertEquals("a: 2\nb: 1\nc: 1\nd: 1\ne: 2\n", desktop.readCompanion("koppter.yml"))
    }

    /** The application was stopped while it moved the remote-tracking branch. */
    // [utest->dsn~git-sync~1]
    @Test
    fun aLeftoverLockOfTheRemoteTrackingBranchDoesNotBlockTheSynchronization() {
        val (phone, desktop) = twoDevices(emptyMap())
        desktop.write("Call Mom\nFrom the desktop\n", "Add task")
        desktop.synchronizeNow()
        Files.createFile(root.resolve("phone/.git/refs/remotes/origin/main.lock"))
        phone.write("Call Mom\nFrom the phone\n", "Add task")
        phone.synchronizeNow()
        desktop.synchronizeNow()
        assertEquals(phone.read(), desktop.read())
        assertEquals(setOf("Call Mom", "From the desktop", "From the phone"), phone.read().lines().filter { it.isNotEmpty() }.toSet())
    }

    /** A file that is not one of the application is not committed, and no commit pretends that the remote changes were merged. */
    // [utest->dsn~git-sync~1]
    @Test
    fun aRefusedMergeFailsWithTheFileThatBlocksIt() {
        val (phone, desktop) = twoDevices(mapOf("other.txt" to "a\n"))
        desktop.writeCompanion("other.txt", "b\n")
        desktop.write("Call Mom\nFrom the desktop\n", "Add task")
        desktop.synchronizeNow()
        root.resolve("phone/other.txt").toFile().writeText("c\n")
        phone.write("Call Mom\nFrom the phone\n", "Add task")
        assertContains(assertFailsWith<IllegalStateException> { phone.synchronizeNow() }.message!!, "other.txt")
        assertEquals("Add task", messages("phone").first())
        assertEquals("c\n", root.resolve("phone/other.txt").toFile().readText())
    }

    /** Earlier versions committed a refused merge without its second parent, with the lines of the remote in it. */
    // [utest->dsn~git-sync~1]
    @Test
    fun aDeviceWithMergesThatLackTheirSecondParentRecovers() {
        val (phone, desktop) = twoDevices(emptyMap())
        desktop.write("Call Mom\nBuy milk\nFrom the desktop\n", "Add task")
        desktop.synchronizeNow()
        val lines = setOf("Call Mom", "Buy milk", "From the desktop", "From the phone")
        phone.write(mergeLines(listOf("Call Mom", "Buy milk"), listOf("Call Mom", "Buy milk", "From the phone"), listOf("Call Mom", "Buy milk", "From the desktop")).joinToString("\n", postfix = "\n"), "Merge remote changes")
        phone.synchronizeNow()
        assertEquals(lines.sorted(), phone.read().lines().filter { it.isNotEmpty() }.sorted())
    }

    // [utest->dsn~rescue-branch~1]
    @Test
    fun changesThatCannotBeMergedGoToABranchOfTheDeviceUntilItIsMerged() {
        val (_, desktop) = twoDevices(mapOf("koppter.yml" to "a: 1\n"))
        val file = root.resolve("phone/todo.txt")
        val phone = GitStorage(file, assertNotNull(GitStorage.repositoryOf(file)), device = "Ada's Phone")
        fun branches() = Git.open(remote.toFile()).use { git -> git.branchList().call().map { it.name } }

        desktop.writeCompanion("koppter.yml", "a: desktop\n")
        desktop.write("Call Mom\nFrom the desktop\n", "Add task")
        desktop.synchronizeNow()
        phone.writeCompanion("koppter.yml", "a: phone\n")
        phone.write("Call Mom\nFrom the phone\n", "Add task")
        // The second one finds the branch there.
        repeat(2) {
            assertContains(assertFailsWith<IllegalStateException> { phone.synchronizeNow() }.message!!, "koppter-Ada-s-Phone")
            assertEquals(listOf("refs/heads/koppter-Ada-s-Phone", "refs/heads/main"), branches())
        }

        Git.open(root.resolve("desktop").toFile()).use { git ->
            git.fetch().call()
            git.merge().include(git.repository.resolve("refs/remotes/origin/koppter-Ada-s-Phone")).setCommit(false).call()
            root.resolve("desktop/koppter.yml").toFile().writeText("a: both\n")
            root.resolve("desktop/todo.txt").toFile().writeText("Call Mom\nFrom the desktop\nFrom the phone\n")
            git.add().addFilepattern(".").call()
            git.commit().setMessage("Merge the phone").call()
        }
        desktop.synchronizeNow()
        // Another device leaves the branch alone.
        assertEquals(2, branches().size)

        phone.synchronizeNow()
        assertEquals("a: both\n", phone.readCompanion("koppter.yml"))
        assertEquals("Call Mom\nFrom the desktop\nFrom the phone\n", phone.read())
        assertEquals(listOf("refs/heads/main"), branches())
    }
}
