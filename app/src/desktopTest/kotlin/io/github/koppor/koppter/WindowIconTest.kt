package io.github.koppor.koppter

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class WindowIconTest {
    // [utest->dsn~application-icon~1]
    @Test
    fun theIconLoadsBeforeComposeStarts() {
        // `main` loads the icon before `application` registers the graphics of Compose.
        // The other tests of this JVM may have registered them, so the icon loads in a fresh one.
        val java = File(System.getProperty("java.home"), "bin/java").path
        val process = ProcessBuilder(java, "-cp", System.getProperty("java.class.path"), LoadWindowIcon::class.java.name)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        assertEquals(0, process.waitFor(), output)
        assertEquals("256.0 256.0", output.trim())
    }
}

object LoadWindowIcon {
    @JvmStatic
    fun main(args: Array<String>) {
        val size = windowIcon().intrinsicSize
        println("${size.width} ${size.height}")
    }
}
