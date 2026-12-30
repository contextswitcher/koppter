package io.github.koppor.koppter.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.contextmenu.builder.item
import androidx.compose.foundation.text.contextmenu.modifier.appendTextContextMenuComponents
import androidx.compose.material3.CalendarLocale
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.window.DialogProperties

// The calendar of Material asks the browser for the first day of its weeks, whatever the locale; index.html answers.
internal actual fun mondayFirstLocale(): CalendarLocale = Locale.current

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal actual fun TextMenu(items: List<Pair<String, () -> Unit>>, content: @Composable () -> Unit) =
    Box(Modifier.appendTextContextMenuComponents { for ((label, action) in items) item(key = label, label = label) { action(); close() } }) { content() }

@OptIn(ExperimentalComposeUiApi::class)
internal actual fun plainText(text: String) = ClipEntry.withPlainText(text)

// [impl->dsn~dialog-without-animation~1]
@OptIn(ExperimentalComposeUiApi::class)
internal actual fun dialogProperties(usePlatformDefaultWidth: Boolean) = DialogProperties(usePlatformDefaultWidth = usePlatformDefaultWidth, animateTransition = false)
