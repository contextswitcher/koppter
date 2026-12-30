@file:OptIn(ExperimentalWasmJsInterop::class)

package io.github.koppor.koppter

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import io.github.koppor.koppter.storage.KeyValueStorage
import io.github.koppor.koppter.storage.KeyValues
import io.github.koppor.koppter.ui.App
import io.github.koppor.koppter.ui.BROWSER_FILE_NOTE
import io.github.koppor.koppter.ui.TodoController
import kotlinx.coroutines.await
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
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
}

/** The name and the text of a file that the user picks, or `null` if the user canceled. */
private fun pickTextFile(): Promise<JsArray<JsString>?> = js(
    """new Promise((resolve, reject) => {
        const input = document.createElement('input');
        input.type = 'file';
        input.accept = '.txt,text/plain';
        input.oncancel = () => resolve(null);
        input.onchange = () => input.files.length ? input.files[0].text().then(text => resolve([input.files[0].name, text]), reject) : resolve(null);
        input.click();
    })""",
)

private fun downloadText(name: String, text: String): Unit = js(
    """{
        const link = document.createElement('a');
        link.href = URL.createObjectURL(new Blob([text], { type: 'text/plain' }));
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
    val controller = TodoController(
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
            chooseFile = { pickTextFile().await()?.let { file -> KeyValueStorage.import(LocalStorage, file[0].toString(), file[1].toString()) } },
            chooseFileNote = BROWSER_FILE_NOTE,
            downloadFile = { fileOf(controller.settings.todoFile).let { downloadText(it, KeyValueStorage(LocalStorage, it).read()) } },
            keyboard = hasKeyboard(),
        )
    }
}
