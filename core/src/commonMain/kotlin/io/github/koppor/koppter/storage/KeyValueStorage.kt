package io.github.koppor.koppter.storage

import kotlin.io.encoding.Base64

/** Texts by key, as the local storage of a browser keeps them. */
interface KeyValues {
    operator fun get(key: String): String?

    /** Throws an [Exception] if the text is not kept, such as when the storage is full. */
    operator fun set(key: String, value: String)

    fun remove(key: String)

    fun keys(): List<String>
}

/** A todo.txt file named [file] and the files next to it, each as one text of [values]. */
// [impl->dsn~web-storage~1]
class KeyValueStorage(private val values: KeyValues, private val file: String = DEFAULT_FILE) : TodoStorage, CompanionFiles {
    override fun read(): String = values[key("")].orEmpty()

    override fun write(text: String, change: String) = values.set(key(""), text)

    /** The text itself: another tab of the browser writes the same key, and the storage knows no time of a change. */
    override fun version(): Any? = values[key("")]

    override fun readCompanion(path: String): String? = values[key(path)]

    override fun writeCompanion(path: String, text: String) = values.set(key(path), text)

    override fun readCompanionBytes(path: String): ByteArray? = values[key(path)]?.let(::bytesOf)

    override fun writeCompanionBytes(path: String, bytes: ByteArray) = values.set(key(path), textOf(bytes))

    override fun deleteCompanion(path: String) = values.remove(key(path))

    /** The todo.txt file, under that name whatever this storage calls it, and the files next to it, by their path. */
    // [impl->dsn~web-export~1]
    fun files(): Map<String, ByteArray> = values.keys().filter { it.startsWith(key("")) }.sorted()
        .associate { key -> key.removePrefix(key("")).ifEmpty { DEFAULT_FILE } to bytesOf(values[key].orEmpty()) }

    private fun bytesOf(text: String) = if (text.startsWith(BINARY)) Base64.decode(text.removePrefix(BINARY)) else text.encodeToByteArray()

    /** The bytes as their text, or marked and in Base64 if they are none. */
    private fun textOf(bytes: ByteArray): String =
        runCatching { bytes.decodeToString(throwOnInvalidSequence = true) }.getOrNull()?.takeUnless { it.startsWith(BINARY) } ?: (BINARY + Base64.encode(bytes))

    // The files next to a todo.txt file belong to it alone; the slash at the end keeps `a` and `a/b` apart.
    private fun key(companion: String) = "koppter/file/$file/$companion"

    companion object {
        const val DEFAULT_FILE = "todo.txt"

        /** Tells a file that is no text from a text. */
        private const val BINARY = "data:;base64,"

        /**
         * Keeps the todo.txt file among [files] and the files next to it as a list of its own, never over an existing one,
         * and returns the name it got: [name], or `name (2)` and so on.
         * The files may lie in a folder of an archive; hidden ones, such as those of git, are left out.
         */
        // [impl->dsn~web-import~1]
        fun import(values: KeyValues, name: String, files: Map<String, ByteArray>): String {
            val main = files.keys.filter { it.substringAfterLast('/') == DEFAULT_FILE }.minByOrNull { path -> path.count { it == '/' } }
            requireNotNull(main) { "The file has no $DEFAULT_FILE" }
            val folder = main.removeSuffix(DEFAULT_FILE)

            val free = generateSequence(1) { it + 1 }.map { if (it == 1) name else "$name ($it)" }
                .first { it != DEFAULT_FILE && KeyValueStorage(values, it).version() == null }
            val storage = KeyValueStorage(values, free)
            try {
                // The todo.txt file is a text even if its encoding is damaged somewhere.
                storage.write(files.getValue(main).decodeToString(), "Import $name")
                for ((path, bytes) in files) {
                    val companion = path.removePrefix(folder)
                    if (path != main && path.startsWith(folder) && companion.split('/').none { it.startsWith('.') || it == "__MACOSX" }) storage.writeCompanionBytes(companion, bytes)
                }
            } catch (e: Exception) {
                // No half of a list when the storage is full.
                values.keys().filter { it.startsWith(storage.key("")) }.forEach(values::remove)
                throw e
            }
            return free
        }

        private const val SETTING = "koppter/setting/"

        fun loadSettings(values: KeyValues): Settings =
            Settings.fromProperties(Settings().toProperties().keys.mapNotNull { key -> values[SETTING + key]?.let { key to it } }.toMap())

        fun saveSettings(values: KeyValues, settings: Settings) =
            settings.toProperties().forEach { (key, value) -> if (values[SETTING + key] != value) values[SETTING + key] = value }
    }
}
