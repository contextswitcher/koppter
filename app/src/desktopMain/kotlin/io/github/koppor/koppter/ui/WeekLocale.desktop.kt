package io.github.koppor.koppter.ui

import androidx.compose.foundation.ContextMenuDataProvider
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.material3.CalendarLocale
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.window.DialogProperties
import java.awt.datatransfer.StringSelection
import java.util.Locale

internal actual fun mondayFirstLocale(): CalendarLocale = Locale.Builder().setLocale(Locale.getDefault()).setUnicodeLocaleKeyword("fw", "mon").build()

@Composable
internal actual fun TextMenu(items: List<Pair<String, () -> Unit>>, content: @Composable () -> Unit) =
    ContextMenuDataProvider(items = { items.map { (label, action) -> ContextMenuItem(label, action) } }, content = content)

@OptIn(ExperimentalComposeUiApi::class)
internal actual fun plainText(text: String) = ClipEntry(StringSelection(text))

// [impl->dsn~dialog-without-animation~1]
@OptIn(ExperimentalComposeUiApi::class)
internal actual fun dialogProperties(usePlatformDefaultWidth: Boolean) = DialogProperties(usePlatformDefaultWidth = usePlatformDefaultWidth, animateTransition = false)
