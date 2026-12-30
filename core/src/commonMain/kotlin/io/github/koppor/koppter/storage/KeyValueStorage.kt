package io.github.koppor.koppter.storage

import kotlin.io.encoding.Base64

/** Texts by key, as the local storage of a browser keeps them. */
interface KeyValues {
    operator fun get(key: String): String?

    /** Throws an [Exception] if the text is not kept, such as when the storage is full. */
    operator fun set(key: String, value: String)

    fun remove(key: String)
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

    override fun readCompanionBytes(path: String): ByteArray? = values[key(path)]?.let(Base64::decode)

    override fun writeCompanionBytes(path: String, bytes: ByteArray) = values.set(key(path), Base64.encode(bytes))

    override fun deleteCompanion(path: String) = values.remove(key(path))

    // The files next to a todo.txt file belong to it alone; the slash at the end keeps `a` and `a/b` apart.
    private fun key(companion: String) = "koppter/file/$file/$companion"

    companion object {
        const val DEFAULT_FILE = "todo.txt"

        /** Keeps [text] as a file of its own, never over an existing one, and returns the name it got: [name], or `name (2)` and so on. */
        fun import(values: KeyValues, name: String, text: String): String {
            val free = generateSequence(1) { it + 1 }.map { if (it == 1) name else "$name ($it)" }
                .first { it != DEFAULT_FILE && KeyValueStorage(values, it).version() == null }
            KeyValueStorage(values, free).write(text, "Import $name")
            return free
        }

        private const val SETTING = "koppter/setting/"

        fun loadSettings(values: KeyValues): Settings =
            Settings.fromProperties(Settings().toProperties().keys.mapNotNull { key -> values[SETTING + key]?.let { key to it } }.toMap())

        fun saveSettings(values: KeyValues, settings: Settings) =
            settings.toProperties().forEach { (key, value) -> if (values[SETTING + key] != value) values[SETTING + key] = value }
    }
}
