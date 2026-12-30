package io.github.koppor.koppter.caldav

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import io.github.koppor.koppter.plan.busyTimes
import io.github.koppor.koppter.plan.Span
import java.io.IOException
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import java.util.Base64
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone

/**
 * The client against a server with the answers of CalDAV. With `KOPPTER_CALDAV_TEST_URL=http://localhost:5232`, the test of the blocks
 * runs against that server, with the user and password `koppter`, whose calendars are emptied.
 */
class HttpCalDavTest {
    private val files = sortedMapOf<String, String>()
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/", ::answer)
        start()
    }
    private val root = "http://${server.address.address.hostAddress}:${server.address.port}"
    private val zone = TimeZone.of("Europe/Berlin")
    private val client = HttpCalDav { zone }
    private val setup = CalDavSetup(root, "koppter", "koppter")

    @AfterTest
    fun stop() = server.stop(0)

    private fun answer(exchange: HttpExchange) {
        val path = exchange.requestURI.path
        val body = exchange.requestBody.readBytes().decodeToString()
        val authorized = exchange.requestHeaders.getFirst("Authorization") == "Basic " + Base64.getEncoder().encodeToString("koppter:koppter".toByteArray())
        fun link(href: String, name: String, prefix: String) = multistatus(response(href, "<$prefix:$name><d:href>/dav/user/</d:href></$prefix:$name>"))
        val (status, text) = when {
            path == "/doctype" -> 207 to "<!DOCTYPE x [<!ENTITY e SYSTEM \"file:///etc/hostname\">]><x>&e;</x>"
            !authorized -> 401 to ""
            path == "/" -> 405 to ""
            path == "/.well-known/caldav" -> 301 to ""
            exchange.requestMethod == "PROPFIND" && "current-user-principal" in body -> 207 to link(path, "current-user-principal", "d")
            exchange.requestMethod == "PROPFIND" && "calendar-home-set" in body -> 207 to link(path, "calendar-home-set", "c")
            exchange.requestMethod == "PROPFIND" -> 207 to multistatus(
                response("/dav/user/", "<d:resourcetype><d:collection/></d:resourcetype>") +
                    calendar("/dav/user/work/", "Work &amp; more", "VEVENT") + calendar("/dav/user/tasks/", "Tasks", "VTODO") + calendar("/dav/user/plan/", "", null),
            )
            exchange.requestMethod == "REPORT" -> 207 to multistatus(files.filterKeys { it.startsWith(path) }.map { (name, ics) -> response(name, "<c:calendar-data>${ics.replace("&", "&amp;")}</c:calendar-data>") }.joinToString(""))
            exchange.requestMethod == "PUT" -> 201.also { files[path] = body } to ""
            else -> (if (files.remove(path) == null) 404 else 204) to ""
        }
        if (status == 301) exchange.responseHeaders.add("Location", "/dav/")
        val bytes = text.toByteArray()
        exchange.sendResponseHeaders(status, if (bytes.isEmpty()) -1 else bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }

    private fun multistatus(responses: String) = "<d:multistatus xmlns:d=\"DAV:\" xmlns:c=\"urn:ietf:params:xml:ns:caldav\">$responses</d:multistatus>"
    private fun response(href: String, properties: String) = "<d:response><d:href>$href</d:href><d:propstat><d:prop>$properties</d:prop></d:propstat></d:response>"
    private fun calendar(href: String, name: String, kind: String?) = response(
        href,
        "<d:resourcetype><d:collection/><c:calendar/></d:resourcetype><d:displayname>$name</d:displayname>" +
            kind?.let { "<c:supported-calendar-component-set><c:comp name=\"$it\"/></c:supported-calendar-component-set>" }.orEmpty(),
    )

    // [utest->dsn~caldav-setup~1]
    @Test
    fun theCalendarsForEventsAreFoundFromTheAddressOfTheServer() {
        assertEquals(
            listOf(CalDavCalendar("$root/dav/user/work/", "Work & more"), CalDavCalendar("$root/dav/user/plan/", "plan")),
            client.calendars(setup),
        )
    }

    // [utest->dsn~caldav-setup~1]
    @Test
    fun aWrongPasswordIsNamedAndAppearsInNoMessage() {
        val e = assertFailsWith<IOException> { client.calendars(setup.copy(password = "secret")) }
        assertTrue("does not accept the username and the password" in e.message.orEmpty(), e.message)
        assertFalse("secret" in "$e ${setup.copy(password = "secret")}")
    }

    // [utest->dsn~caldav-setup~1]
    @Test
    fun thePasswordIsNotSentWithoutEncryptionToAnotherComputer() {
        val e = assertFailsWith<IOException> { client.calendars(setup.copy(server = "http://cloud.example.org")) }
        assertTrue("https://" in e.message.orEmpty(), e.message)
    }

    @Test
    fun aDocumentTypeIsRefused() {
        assertFailsWith<IOException> { client.events(setup, "$root/doctype", LocalDate(2026, 11, 1)) }
    }

    // [utest->dsn~caldav-busy~1]
    // [utest->dsn~caldav-blocks~1]
    // [utest->dsn~caldav-clear~1]
    @Test
    fun theBlocksFollowThePlanAndOtherEventsStay() {
        val real = System.getenv("KOPPTER_CALDAV_TEST_URL")
        val setup = if (real == null) setup else setup.copy(server = real)
        val url = client.calendars(setup).last().url
        fun event(uid: String, start: String, end: String) =
            "BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//test//EN\r\nBEGIN:VEVENT\r\nUID:$uid\r\nDTSTAMP:20261101T000000Z\r\nDTSTART:$start\r\nDTEND:$end\r\nSUMMARY:Seminar\r\nEND:VEVENT\r\nEND:VCALENDAR\r\n"
        put("${url}seminar.ics", event("seminar", "20261116T090000Z", "20261116T100000Z"))
        // It runs at the start of the window, and so it stays although the plan does not have it.
        put("${url}running.ics", event("20261116-420-1@koppter", "20261116T060000Z", "20261116T080000Z"))

        val window = LocalDateTime(2026, 11, 16, 8, 0)..LocalDateTime(2026, 12, 7, 0, 0)
        fun block(id: String, from: Int, to: Int) = CalDavBlock("$id@koppter", LocalDateTime(2026, 11, 16, from, 0), LocalDateTime(2026, 11, 16, to, 0), "Write; the paper, +Fair")
        fun sync(vararg blocks: CalDavBlock) = client.syncBlocks(setup, url, window, blocks.toList())
        assertEquals("2 blocks written, 0 removed", sync(block("a", 12, 13), block("b", 14, 15)))
        assertEquals("no changes", sync(block("a", 12, 13), block("b", 14, 15)))
        // Another end is another event under the same UID.
        assertEquals("1 blocks written, 1 removed", sync(block("a", 12, 14)))
        assertEquals(2, client.countBlocks(setup, url))

        val ics = client.events(setup, url, LocalDate(2026, 11, 1))
        assertTrue("CLASS:CONFIDENTIAL" in ics && "DTSTART:20261116T110000Z" in ics, ics)
        // 10:00 to 11:00 in Berlin; the blocks of koppter do not keep the next plan away from themselves.
        assertEquals(mapOf(LocalDate(2026, 11, 16) to listOf(Span(600, 660))), busyTimes(ics, LocalDate(2026, 11, 16), LocalDate(2026, 11, 17), zone))

        assertEquals(2, client.clearBlocks(setup, url))
        assertEquals(0, client.countBlocks(setup, url))
        assertTrue("UID:seminar" in client.events(setup, url, LocalDate(2026, 11, 1)))
    }

    private fun put(address: String, ics: String) {
        val connection = URI(address).toURL().openConnection() as HttpURLConnection
        connection.requestMethod = "PUT"
        connection.doOutput = true
        connection.setRequestProperty("Authorization", "Basic " + Base64.getEncoder().encodeToString("koppter:koppter".toByteArray()))
        connection.setRequestProperty("Content-Type", "text/calendar")
        connection.outputStream.use { it.write(ics.toByteArray()) }
        assertTrue(connection.responseCode in 200..299)
    }
}
