package io.github.koppor.koppter.storage

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number

/** A ZIP archive of [files], by their path, all with the time [at]. */
// ponytail: stored without compression, which texts of a few MB do not need; at most 65535 files and 4 GB.
// [impl->dsn~web-export~1]
fun zipOf(files: Map<String, ByteArray>, at: LocalDateTime): ByteArray {
    val local = LittleEndian()
    val directory = LittleEndian()
    for ((path, bytes) in files) {
        val name = path.encodeToByteArray()
        val offset = local.bytes.size
        fun LittleEndian.header() {
            short(20) // the version needed to extract
            short(0x0800) // the name is UTF-8
            short(0) // stored
            short(at.hour shl 11 or (at.minute shl 5) or (at.second / 2))
            short((at.year - 1980) shl 9 or (at.month.number shl 5) or at.day)
            int(crc32(bytes))
            int(bytes.size)
            int(bytes.size)
            short(name.size)
            short(0) // no extra field
        }
        local.int(0x04034b50)
        local.header()
        local.bytes += name.asList()
        local.bytes += bytes.asList()
        directory.int(0x02014b50)
        directory.short(20)
        directory.header()
        repeat(3) { directory.short(0) } // no comment, disk 0, internal attributes
        directory.int(0)
        directory.int(offset)
        directory.bytes += name.asList()
    }
    val end = LittleEndian().apply {
        int(0x06054b50)
        int(0) // disk 0
        repeat(2) { short(files.size) }
        int(directory.bytes.size)
        int(local.bytes.size)
        short(0) // no comment
    }
    return (local.bytes + directory.bytes + end.bytes).toByteArray()
}

/** A file of a ZIP archive as it is stored there, compressed with Deflate if [deflated]. */
class ZipEntry(val path: String, val deflated: Boolean, val data: ByteArray, private val crc: Int) {
    /** Returns the [content] that the platform inflated, or [data], once its checksum was compared. */
    fun checked(content: ByteArray): ByteArray = content.also { require(crc32(it) == crc) { "The ZIP archive is damaged: $path" } }
}

/** The files of a ZIP archive without its folders; common code has no Deflate, so the platform inflates them. */
// [impl->dsn~web-import~1]
fun zipEntries(bytes: ByteArray): List<ZipEntry> = try {
    fun short(at: Int) = (bytes[at].toInt() and 0xff) or ((bytes[at + 1].toInt() and 0xff) shl 8)
    fun int(at: Int) = short(at) or (short(at + 2) shl 16)
    // The directory stands at the end, before a comment of any length.
    val end = (bytes.size - 22 downTo 0).first { int(it) == 0x06054b50 }
    var at = int(end + 16)
    List(short(end + 10)) {
        check(int(at) == 0x02014b50)
        val name = short(at + 28)
        val path = bytes.decodeToString(at + 46, at + 46 + name)
        val method = short(at + 10)
        require(method == 0 || method == 8) { "The ZIP archive uses a compression that is not supported: $path" }
        require(short(at + 8) and 1 == 0) { "The ZIP archive has a password" }
        val local = int(at + 42)
        val data = local + 30 + short(local + 26) + short(local + 28)
        ZipEntry(path, method == 8, bytes.copyOfRange(data, data + int(at + 20)), int(at + 16))
            .also { at += 46 + name + short(at + 30) + short(at + 32) }
    }.filterNot { it.path.endsWith('/') }
} catch (e: IllegalArgumentException) {
    throw e
} catch (e: Exception) {
    throw IllegalArgumentException("The ZIP archive is damaged", e)
}

private class LittleEndian {
    val bytes = ArrayList<Byte>()

    fun short(value: Int) = repeat(2) { bytes += (value shr 8 * it).toByte() }

    fun int(value: Int) = repeat(4) { bytes += (value shr 8 * it).toByte() }
}

private fun crc32(bytes: ByteArray): Int = bytes.fold(-1) { crc, byte ->
    var rest = crc xor (byte.toInt() and 0xff)
    repeat(8) { rest = if (rest and 1 != 0) (rest ushr 1) xor 0xEDB88320.toInt() else rest ushr 1 }
    rest
}.inv()
