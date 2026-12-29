package io.github.koppor.koppter.todotxt

// The address ends before a mark that ends a sentence or closes a bracket around it.
private val WEB_ADDRESS = Regex("https?://\\S*[^\\s.,;:!?)\\]]")

// A path stands at the start of a word: a drive (`C:\`), a share (`\\server`), the home (`~/`) or the root (`/`).
// It has no blanks and, like an address, ends before a mark that ends a sentence or closes a bracket.
private val FOLDER_PATH = Regex("(?<![^\\s(\\[])(?:[A-Za-z]:\\\\|\\\\\\\\|~?/)\\S*[^\\s.,;:!?)\\]]")

/** The parts of a text that are paths of a folder or file, such as `C:\Users\me` or `/home/me`. */
// [impl->dsn~folder-links~1]
fun folderPaths(text: String): List<IntRange> = FOLDER_PATH.findAll(text).map { it.range }.toList()

// Only the programs that koppter works with: a click must not start whatever else has registered a scheme.
private const val APP_SCHEME = "(?:anchor://|contextswitcher://|onenote:(?:https?:)?//)"

private val APP_ADDRESS = Regex("(?<!\\w)$APP_SCHEME\\S*[^\\s.,;:!?)\\]]")

// An address with a parenthesis stands in angle brackets.
private val MARKDOWN_LINK = Regex("\\[([^\\]]*)]\\((?:<((?:https?://|$APP_SCHEME)[^>\\s]+)>|((?:https?://|$APP_SCHEME)[^)\\s]+))\\)")

/** The parts of a text that are addresses of the web, also those inside a Markdown link. */
// [impl->dsn~links~1]
fun webAddresses(text: String): List<IntRange> = WEB_ADDRESS.findAll(text).map { it.range }.toList()

/** A Markdown link `[label](address)` of a text: where it stands, what it shows and where it leads. */
data class MarkdownLink(val range: IntRange, val label: String, val address: String)

// [impl->dsn~link-titles~1]
fun markdownLinks(text: String): List<MarkdownLink> =
    MARKDOWN_LINK.findAll(text).map { MarkdownLink(it.range, it.groupValues[1], it.groupValues[2].ifEmpty { it.groupValues[3] }) }.toList()

/** The addresses of AnchorHub, ContextSwitcher and OneNote that are not part of a Markdown link. */
// [impl->dsn~app-addresses~1]
fun appAddresses(text: String): List<IntRange> {
    val links = markdownLinks(text).map { it.range }
    return APP_ADDRESS.findAll(text).map { it.range }.filter { address -> links.none { address.first in it } }.toList()
}

/** The title that a link of AnchorHub carries, such as the subject of a mail; `null` for another address or one without a title. */
// [impl->dsn~app-addresses~1]
fun anchorTitle(address: String): String? =
    if (address.startsWith("anchor://")) linkValues(address.substringAfter('?', "")).lastOrNull { it.first == "title" }?.second?.ifBlank { null } else null

/** The addresses of the web that are part neither of a Markdown link nor of an address such as `onenote:https://…`. */
// [impl->dsn~link-titles~1]
fun bareAddresses(text: String): List<IntRange> {
    val links = markdownLinks(text).map { it.range } + appAddresses(text)
    return webAddresses(text).filter { address -> links.none { address.first in it } }
}

/** A tag `key:value` of a line and where it stands. */
data class TagPlace(val range: IntRange, val key: String, val value: String)

private val TAG_PLACE = Regex("(?<![^ ])([^ :]+):([^ ]+)")

/** The tags of a line with one of the [keys]. */
// [impl->dsn~edit-line-links~1]
fun tagPlaces(line: String, keys: Set<String>): List<TagPlace> =
    TAG_PLACE.findAll(line).map { TagPlace(it.range, it.groupValues[1], it.groupValues[2]) }.filter { it.key in keys }.toList()

private val TITLE = Regex("<title[^>]*>([^<]*)</title>", RegexOption.IGNORE_CASE)

/**
 * The title of an HTML page as a task can keep it: on one line, without brackets that would end the Markdown link,
 * and without words that the task would read as a project, context, hashtag or tag.
 * `null` for a page without a title.
 */
// [impl->dsn~link-titles~1]
fun pageTitle(html: String): String? {
    val raw = TITLE.find(html)?.groupValues?.get(1) ?: return null
    val title = decodeEntities(raw).replace('[', '(').replace(']', ')').trim().split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .joinToString(" ") { word -> if (Task(body = word).description.isNotEmpty()) word else word.trimStart('+', '@', '#').replaceFirst(":", ": ").trim() }
    return title.ifBlank { null }
}

private fun decodeEntities(text: String): String =
    Regex("&(#x[0-9a-fA-F]+|#\\d+|amp|lt|gt|quot|apos|nbsp);").replace(text) { match ->
        when (val name = match.groupValues[1]) {
            "amp" -> "&"
            "lt" -> "<"
            "gt" -> ">"
            "quot" -> "\""
            "apos" -> "'"
            "nbsp" -> " "
            else -> (if (name[1] == 'x') name.drop(2).toIntOrNull(16) else name.drop(1).toIntOrNull())
                ?.let { code -> if (code in 0..0x10FFFF) buildString { appendCodePoint(code) } else null } ?: match.value
        }
    }

private fun StringBuilder.appendCodePoint(code: Int) {
    if (code < 0x10000) append(code.toChar()) else {
        append((0xD800 + ((code - 0x10000) shr 10)).toChar())
        append((0xDC00 + ((code - 0x10000) and 0x3FF)).toChar())
    }
}

/** The text with each bare occurrence of [address] as the Markdown link `[title](address)`. */
// [impl->dsn~link-titles~1]
fun withLinkTitle(text: String, address: String, title: String): String =
    bareAddresses(text).filter { text.substring(it) == address }.reversed()
        .fold(text) { result, range -> result.replaceRange(range, "[$title]($address)") }
