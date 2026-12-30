package io.github.koppor.koppter.caldav

import java.io.IOException
import java.io.StringReader
import java.util.concurrent.TimeUnit
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import okhttp3.Credentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.w3c.dom.Element
import org.xml.sax.InputSource

/** The part of CalDAV (RFC 4791) that koppter needs, for servers that take a username and a password (HTTP Basic). */
class HttpCalDav(private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() }) : CalDavBridge {
    // A redirect between https and http is not followed; one to another host loses the password, which OkHttp takes care of.
    private val client = OkHttpClient.Builder().followSslRedirects(false)
        .connectTimeout(15, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()

    /** An answer of the server that is no success. */
    private class Refused(val status: Int, host: String) : IOException(
        when (status) {
            401 -> "$host does not accept the username and the password"
            403 -> "$host does not allow this for the calendar"
            else -> "$host answers with the status $status"
        },
    )

    /** A resource in the answer of the server: its address and its properties. */
    private class Resource(val url: HttpUrl, val element: Element) {
        fun elements(namespace: String, name: String): List<Element> =
            element.getElementsByTagNameNS(namespace, name).let { list -> List(list.length) { list.item(it) as Element } }

        fun text(namespace: String, name: String): String? = elements(namespace, name).firstOrNull()?.textContent?.trim()

        /** The address that a property such as `current-user-principal` holds. */
        fun link(namespace: String, name: String): HttpUrl? =
            elements(namespace, name).firstOrNull()?.getElementsByTagNameNS(DAV, "href")?.item(0)?.textContent?.trim()?.let(url::resolve)
    }

    // [impl->dsn~caldav-setup~1]
    override fun calendars(setup: CalDavSetup): List<CalDavCalendar> {
        val server = address(if ("://" in setup.server) setup.server.trim() else "https://${setup.server.trim()}")
        var failure: IOException? = null
        // The address may be that of the server alone; RFC 6764 names the path that leads on from there.
        val principal = listOf(server, server.resolve("/.well-known/caldav")!!).firstNotNullOfOrNull { url ->
            try {
                propfind(setup, url, 0, "<d:current-user-principal/>").firstNotNullOfOrNull { it.link(DAV, "current-user-principal") }
            } catch (e: IOException) {
                // A refused password tells more than what the other address answers.
                if ((failure as? Refused)?.status != 401) failure = e
                null
            }
        } ?: throw failure ?: IOException("${server.host} names no calendars at this address")
        val home = propfind(setup, principal, 0, "<c:calendar-home-set/>").firstNotNullOfOrNull { it.link(CALDAV, "calendar-home-set") }
            ?: throw IOException("${server.host} names no calendars for this user")
        return propfind(setup, home, 1, "<d:resourcetype/><d:displayname/><c:supported-calendar-component-set/>")
            .filter { it.elements(CALDAV, "calendar").isNotEmpty() }
            // A list of tasks is a calendar as well; without the property, a calendar takes everything.
            .filter { calendar -> calendar.elements(CALDAV, "comp").let { kinds -> kinds.isEmpty() || kinds.any { it.getAttribute("name").equals("VEVENT", ignoreCase = true) } } }
            .map { CalDavCalendar(it.url.toString(), it.text(DAV, "displayname").orEmpty().ifEmpty { it.url.pathSegments.last(String::isNotEmpty) }) }
    }

    // [impl->dsn~caldav-busy~1]
    override fun events(setup: CalDavSetup, url: String, from: LocalDate): String =
        query(setup, url, LocalDateTime(from, LocalTime(0, 0))).joinToString("\r\n") { it.second }

    // [impl->dsn~caldav-blocks~1]
    override fun syncBlocks(setup: CalDavSetup, url: String, window: ClosedRange<LocalDateTime>, blocks: List<CalDavBlock>): String {
        // A block that started already stays, also if the server counts it into the window.
        val present = own(setup, url, window.start).filter { (_, block) -> block.start >= window.start && block.start < window.endInclusive }
        val wanted = blocks.associateBy { it.uid }
        val kept = present.filter { (_, block) -> wanted[block.uid]?.let { it.start == block.start && it.end == block.end } == true }.distinctBy { it.second.uid }
        val keptUids = kept.map { it.second.uid }.toSet()
        // A block with another end keeps its address, as a calendar takes a UID only once.
        val addresses = present.associate { (address, block) -> block.uid to address }
        val collection = address(url)
        val now = CalDav.utc(Clock.System.now().toLocalDateTime(TimeZone.UTC), TimeZone.UTC)
        val written = wanted.values.filter { it.uid !in keptUids }.map { block ->
            val address = addresses[block.uid] ?: collection.newBuilder().addPathSegment("koppter-${block.uid.substringBefore('@')}.ics").build()
            request(setup, address, "PUT", CalDav.resource(block, now, zone()), "text/calendar; charset=utf-8")
            address
        }.toSet()
        // The new blocks come first: what fails in between leaves a block too many, which the next plan removes, and not one too few.
        val obsolete = present.map { it.first } - kept.map { it.first }.toSet() - written
        obsolete.forEach { delete(setup, it) }
        return if (written.isEmpty() && obsolete.isEmpty()) "no changes" else "${written.size} blocks written, ${obsolete.size} removed"
    }

    // [impl->dsn~caldav-clear~1]
    override fun countBlocks(setup: CalDavSetup, url: String): Int = own(setup, url, null).size

    // [impl->dsn~caldav-clear~1]
    override fun clearBlocks(setup: CalDavSetup, url: String): Int = own(setup, url, null).onEach { delete(setup, it.first) }.size

    /** The blocks of koppter in the calendar with their addresses. */
    private fun own(setup: CalDavSetup, url: String, from: LocalDateTime?): List<Pair<HttpUrl, CalDavBlock>> =
        query(setup, url, from).mapNotNull { (address, ics) -> CalDav.blockOf(ics, zone())?.let { address to it } }

    private fun delete(setup: CalDavSetup, address: HttpUrl) {
        try {
            request(setup, address, "DELETE")
        } catch (e: Refused) {
            // Another device that planned meanwhile was first.
            if (e.status != 404 && e.status != 410) throw e
        }
    }

    /** The resources of the calendar with an event that takes time after [from], or all with an event, each with its iCalendar text. */
    private fun query(setup: CalDavSetup, url: String, from: LocalDateTime?): List<Pair<HttpUrl, String>> {
        val range = from?.let { "<c:time-range start=\"${CalDav.utc(it, zone())}\"/>" }.orEmpty()
        return resources(
            setup, address(url), "REPORT", 1,
            "<c:calendar-query xmlns:d=\"$DAV\" xmlns:c=\"$CALDAV\"><d:prop><d:getetag/><c:calendar-data/></d:prop>" +
                "<c:filter><c:comp-filter name=\"VCALENDAR\"><c:comp-filter name=\"VEVENT\">$range</c:comp-filter></c:comp-filter></c:filter></c:calendar-query>",
        ).mapNotNull { resource -> resource.text(CALDAV, "calendar-data")?.let { resource.url to it } }
    }

    private fun propfind(setup: CalDavSetup, url: HttpUrl, depth: Int, properties: String): List<Resource> =
        resources(setup, url, "PROPFIND", depth, "<d:propfind xmlns:d=\"$DAV\" xmlns:c=\"$CALDAV\"><d:prop>$properties</d:prop></d:propfind>")

    private fun resources(setup: CalDavSetup, url: HttpUrl, method: String, depth: Int, body: String): List<Resource> {
        val (base, xml) = request(setup, url, method, "<?xml version=\"1.0\" encoding=\"utf-8\"?>$body", "application/xml; charset=utf-8", depth)
        // An answer of WebDAV has no document type; one could name files of this computer.
        if ("<!DOCTYPE" in xml) throw IOException("${url.host} answers with a page, not with calendars")
        val document = try {
            DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder().parse(InputSource(StringReader(xml)))
        } catch (e: org.xml.sax.SAXException) {
            throw IOException("${url.host} answers with something else than calendars", e)
        }
        val responses = document.getElementsByTagNameNS(DAV, "response")
        return List(responses.length) { responses.item(it) as Element }.mapNotNull { response ->
            response.getElementsByTagNameNS(DAV, "href").item(0)?.textContent?.trim()?.let(base::resolve)?.let { Resource(it, response) }
        }
    }

    /** The answer of the server with the address that gave it, after redirects. */
    private fun request(setup: CalDavSetup, url: HttpUrl, method: String, body: String? = null, type: String = "", depth: Int? = null): Pair<HttpUrl, String> {
        requireProtected(url)
        val request = Request.Builder().url(url).method(method, body?.toByteArray()?.toRequestBody(type.toMediaType()))
            .header("Authorization", Credentials.basic(setup.user, setup.password, Charsets.UTF_8))
            .apply { if (depth != null) header("Depth", depth.toString()) }
            .build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw Refused(response.code, url.host)
            response.request.url to response.body.string()
        }
    }

    private fun address(text: String): HttpUrl = (text.toHttpUrlOrNull() ?: throw IOException("The address of the server is no web address")).also(::requireProtected)

    /** The password goes over https only, or to this computer. */
    private fun requireProtected(url: HttpUrl) {
        if (!url.isHttps && url.host !in LOOPBACK) throw IOException("The address of ${url.host} has to start with https://, as the password would be readable on the way")
    }

    private companion object {
        const val DAV = "DAV:"
        const val CALDAV = "urn:ietf:params:xml:ns:caldav"
        val LOOPBACK = setOf("localhost", "127.0.0.1", "::1")
    }
}
