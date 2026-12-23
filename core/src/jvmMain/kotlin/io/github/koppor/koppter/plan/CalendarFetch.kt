package io.github.koppor.koppter.plan

import java.net.HttpURLConnection
import java.net.URI

private const val MAX_REDIRECTS = 10

/**
 * Reads the iCalendar file at the address, which is one that a calendar service publishes for a calendar, or a web page.
 * Blocks until the file is read; `webcal:` is read as `https:`.
 */
// [impl->dsn~busy-times~1]
// [impl->dsn~link-titles~1]
fun fetchCalendar(address: String): String {
    var uri = URI(address.trim().replaceFirst(Regex("^webcal:", RegexOption.IGNORE_CASE), "https:"))
    repeat(MAX_REDIRECTS + 1) {
        // Not a file of this computer or another scheme that the platform would open, also not after a redirect.
        require(uri.scheme.equals("https", ignoreCase = true) || uri.scheme.equals("http", ignoreCase = true)) { "not a web address" }
        val connection = uri.toURL().openConnection() as HttpURLConnection
        // The platform follows neither a redirect from http to https nor the status 308, and returns the page of the redirect instead.
        connection.instanceFollowRedirects = false
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        val status = connection.responseCode
        if (status !in 300..399) return connection.inputStream.use { it.readBytes().decodeToString() }
        val location = connection.getHeaderField("Location")
        connection.disconnect()
        uri = uri.resolve(checkNotNull(location) { "HTTP $status without an address" })
    }
    error("too many redirects")
}
