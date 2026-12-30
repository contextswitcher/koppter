@file:OptIn(ExperimentalWasmJsInterop::class)

package io.github.koppor.koppter

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import io.github.koppor.koppter.storage.KeyValueStorage
import io.github.koppor.koppter.storage.KeyValues
import io.github.koppor.koppter.storage.TaskFlow
import io.github.koppor.koppter.storage.zipEntries
import io.github.koppor.koppter.storage.zipOf
import io.github.koppor.koppter.ui.App
import io.github.koppor.koppter.ui.BROWSER_FILE_NOTE
import io.github.koppor.koppter.ui.TodoController
import kotlinx.coroutines.await
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.io.encoding.Base64
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsArray
import kotlin.js.JsString
import kotlin.js.Promise
import kotlin.js.get
import kotlin.time.Clock

private fun getItem(key: String): String? = js("localStorage.getItem(key)")

/** Whether the browser kept the text; an exception of JavaScript would pass the handlers of the application, which expect one of Kotlin. */
private fun setItem(key: String, value: String): Boolean = js("{ try { localStorage.setItem(key, value); return true; } catch (e) { return false; } }")

private fun removeItem(key: String): Unit = js("localStorage.removeItem(key)")

// [impl->dsn~web-storage~1]
private object LocalStorage : KeyValues {
    override fun get(key: String): String? = getItem(key)

    override fun set(key: String, value: String) =
        check(setItem(key, value)) { "Not saved: the browser keeps no more data of this page" }

    override fun remove(key: String) = removeItem(key)

    override fun keys(): List<String> = (0 until keyCount()).mapNotNull(::keyAt)
}

/** The name and the content, in Base64, of a file that the user picks, or `null` if the user canceled. */
private fun pickFile(): Promise<JsArray<JsString>?> = js(
    """new Promise((resolve, reject) => {
        const input = document.createElement('input');
        input.type = 'file';
        input.accept = '.txt,.zip,.json,text/plain,application/zip,application/json';
        input.oncancel = () => resolve(null);
        input.onchange = () => {
            if (!input.files.length) return resolve(null);
            const reader = new FileReader();
            reader.onload = () => resolve([input.files[0].name, reader.result.slice(reader.result.indexOf(',') + 1)]);
            reader.onerror = () => reject(reader.error);
            reader.readAsDataURL(input.files[0]);
        };
        input.click();
    })""",
)

/** Decompresses Deflate, from Base64 to Base64; `null` for damaged data. */
private fun inflate(base64: String): Promise<JsString?> = js(
    """new Response(new Blob([Uint8Array.from(atob(base64), c => c.charCodeAt(0))]).stream().pipeThrough(new DecompressionStream('deflate-raw'))).blob()
        .then(blob => new Promise((resolve, reject) => {
            const reader = new FileReader();
            reader.onload = () => resolve(reader.result.slice(reader.result.indexOf(',') + 1));
            reader.onerror = () => reject(reader.error);
            reader.readAsDataURL(blob);
        })).catch(() => null)""",
)

/** The files that a picked file stands for: those of a ZIP archive, those made from an export of TaskFlow, or itself as the todo.txt file. */
// [impl->dsn~web-import~1]
private suspend fun filesOf(bytes: ByteArray): Map<String, ByteArray> = when {
    bytes.size >= 4 && bytes.decodeToString(0, 2) == "PK" && bytes[2] < 9 && bytes[3] < 9 -> zipEntries(bytes).associate { entry ->
        entry.path to entry.checked(
            if (!entry.deflated) entry.data
            else Base64.decode(requireNotNull(inflate(Base64.encode(entry.data)).await<JsString?>()) { "The ZIP archive is damaged: ${entry.path}" }.toString()),
        )
    }
    bytes.decodeToString().removePrefix("\uFEFF").trimStart().startsWith("{") -> TaskFlow.import(bytes.decodeToString(), now().date)
    else -> mapOf(KeyValueStorage.DEFAULT_FILE to bytes)
}

private fun keyCount(): Int = js("localStorage.length")

private fun keyAt(index: Int): String? = js("localStorage.key(index)")

/** Saves a file whose content is given in Base64, as an array of bytes does not pass to JavaScript. */
private fun download(name: String, base64: String): Unit = js(
    """{
        const link = document.createElement('a');
        link.href = URL.createObjectURL(new Blob([Uint8Array.from(atob(base64), c => c.charCodeAt(0))]));
        link.download = name;
        link.click();
        setTimeout(() => URL.revokeObjectURL(link.href), 60000);
    }""",
)

private fun logError(message: String): Unit = js("console.error(message)")

private fun hasKeyboard(): Boolean = js("matchMedia('(any-pointer: fine)').matches")

private fun now() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

// [impl->dsn~web-target~1]
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    fun fileOf(todoFile: String) = todoFile.ifBlank { KeyValueStorage.DEFAULT_FILE }
    lateinit var controller: TodoController
    fun shown() = KeyValueStorage(LocalStorage, fileOf(controller.settings.todoFile))
    controller = TodoController(
        settings = KeyValueStorage.loadSettings(LocalStorage),
        storageFor = { KeyValueStorage(LocalStorage, fileOf(it.todoFile)) },
        saveSettings = { KeyValueStorage.saveSettings(LocalStorage, it) },
        today = { now().date },
        minuteOfDay = { now().run { hour * 60 + minute } },
        log = { message, _ -> logError(message) },
    )
    ComposeViewport {
        App(
            controller,
            KeyValueStorage.DEFAULT_FILE,
            // [impl->dsn~web-files~1]
            chooseFile = {
                pickFile().await<JsArray<JsString>?>()?.let { file ->
                    KeyValueStorage.import(LocalStorage, file[0].toString().removeSuffix(".zip").removeSuffix(".json"), filesOf(Base64.decode(file[1].toString())))
                }
            },
            chooseFileNote = BROWSER_FILE_NOTE,
            // [impl->dsn~web-export~1]
            downloads = listOf(
                "Download todo.txt" to { download("todo.txt", Base64.encode(shown().read().encodeToByteArray())) },
                "Download all as ZIP" to { download("koppter-${now().date}.zip", Base64.encode(zipOf(shown().files(), now()))) },
                // [impl->dsn~taskflow-json~1]
                "Download for TaskFlow" to {
                    val json = TaskFlow.export(shown().files(), Clock.System.now(), TimeZone.currentSystemDefault().id)
                    download("taskflow-${now().date}.json", Base64.encode(json.encodeToByteArray()))
                },
            ),
            keyboard = hasKeyboard(),
        )
    }
}
