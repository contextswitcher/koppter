package io.github.koppor.koppter.sync

import org.apache.sshd.common.config.keys.KeyUtils
import org.apache.sshd.common.config.keys.PublicKeyEntry
import org.apache.sshd.common.keyprovider.KeyPairProvider
import org.apache.sshd.server.auth.pubkey.PublickeyAuthenticator
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.junit.ssh.SshTestGitServer
import java.nio.file.Files
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** The key and the host key handling of [GitSetup] against an SSH server in the same process. */
class SshTransportTest {
    private val root = Files.createTempDirectory("koppter-ssh")
    private val setup = GitSetup(root.resolve("app"))
    private val served = Git.init().setInitialBranch("main").setDirectory(root.resolve("served").toFile()).call().also { git ->
        root.resolve("served/todo.txt").writeText("Call Mom\n")
        git.add().addFilepattern("todo.txt").call()
        git.commit().setMessage("Add task: Call Mom").call()
        // The server updates the checked-out branch on a push.
        git.repository.config.apply { setString("receive", null, "denyCurrentBranch", "ignore"); save() }
    }
    /** The keys that the server lets in, and those that were offered to it, in their order. */
    private val known = mutableListOf(setup.publicKey())
    private val offered = mutableListOf<String>()
    private val server = object : SshTestGitServer("git", key(setup.publicKey()), served.repository, KeyUtils.generateKeyPair(KeyPairProvider.ECDSA_SHA2_NISTP256, 256)) {
        init {
            server.publickeyAuthenticator = PublickeyAuthenticator { _, offer, _ ->
                val text = known.plus(offered).firstOrNull { KeyUtils.compareKeys(key(it), offer) } ?: "unknown"
                offered += text
                text in known
            }
        }
    }

    private fun key(text: String) = PublicKeyEntry.parsePublicKeyEntry(text).resolvePublicKey(null, null, null)

    @AfterTest
    fun stop() {
        server.stop()
        served.close()
    }

    // [utest->dsn~ssh-key~1]
    // [utest->dsn~host-keys~1]
    // [utest->dsn~clone~1]
    // The build runs the tests without a home folder of the user, as on Android.
    // [utest->dsn~ssh-home~1]
    @Test
    fun clonesAndPushesOverSshWithTheGeneratedKey() {
        val port = server.start()
        setup.check("ssh://git@localhost:$port/served")
        // A device whose key the server does not know is not let in.
        assertFailsWith<Exception> { GitSetup(root.resolve("stranger")).check("ssh://git@localhost:$port/served") }
        val file = setup.clone("ssh://git@localhost:$port/served")
        assertEquals("Call Mom\n", file.readText())
        assertTrue("localhost" in root.resolve("app/ssh/known_hosts").readText())

        val storage = GitStorage(file, GitStorage.repositoryOf(file)!!, setup.ssh)
        storage.write("x Call Mom\n", "Complete task: Call Mom")
        storage.synchronizeNow()
        assertEquals("Complete task: Call Mom", served.log().call().first().shortMessage)
    }

    // [utest->dsn~key-per-repository~1]
    @Test
    fun aRepositoryWithAKeyOfItsOwnIsAskedWithThatKeyFirstAndWithTheKeyOfTheDeviceAfterIt() {
        val port = server.start()
        val url = "ssh://git@localhost:$port/served"
        setup.check(url)

        // The key is created after the first connection and used from then on; the address in its other form has the same key.
        val own = setup.publicKey(url)
        assertEquals(own, setup.publicKey("git@localhost:served.git"))
        assertTrue(own != setup.publicKey() && own != setup.publicKey("ssh://git@localhost:$port/other"))
        assertTrue(own.startsWith("ecdsa-sha2-nistp256 AAAA"), own)

        // A server that knows both keys, as one that has the key of the device for another repository, gets the key of the repository.
        known += own
        offered.clear()
        setup.check(url)
        assertEquals(own, offered.first())

        // The key of the device still opens a repository whose own key is not registered, and a repository without a key of its own.
        known -= own
        setup.check(url)
        known.clear()
        assertFailsWith<Exception> { setup.check(url) }
        known += own
        setup.check(url)
        assertFailsWith<Exception> { setup.check("ssh://git@localhost:$port/other") }
    }
}
