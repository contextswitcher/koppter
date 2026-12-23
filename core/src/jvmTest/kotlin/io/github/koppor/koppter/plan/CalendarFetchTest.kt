package io.github.koppor.koppter.plan

import com.sun.net.httpserver.HttpServer
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CalendarFetchTest {
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/") { exchange ->
            val path = exchange.requestURI.path
            val status = path.removePrefix("/").toIntOrNull() ?: 200
            val location = when (path) {
                "/loop" -> "/loop"
                "/file" -> "file:///etc/hostname"
                else -> if (status == 200) null else "/page"
            }
            location?.let { exchange.responseHeaders.add("Location", it) }
            val body = (if (location == null) "the page" else "Moved").encodeToByteArray()
            exchange.sendResponseHeaders(if (location != null && status == 200) 302 else status, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        start()
    }
    private val root = "http://${server.address.address.hostAddress}:${server.address.port}"

    @AfterTest
    fun stop() = server.stop(0)

    // [utest->dsn~link-titles~1]
    @Test
    fun redirectsAreFollowed() {
        for (status in listOf(301, 302, 303, 307, 308)) assertEquals("the page", fetchCalendar("$root/$status"), "HTTP $status")
    }

    // [utest->dsn~link-titles~1]
    @Test
    fun aRedirectWithoutEndOrToAFileFails() {
        assertFailsWith<IllegalStateException> { fetchCalendar("$root/loop") }
        assertFailsWith<IllegalArgumentException> { fetchCalendar("$root/file") }
    }
}
