package io.github.koppor.koppter

import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPainter
import javax.imageio.ImageIO

// [impl->dsn~application-icon~1]
// `main` loads the icon before `application` starts Compose, and since Compose 1.13 `decodeToImageBitmap` fails before that; AWT decodes without it.
internal fun windowIcon(): Painter =
    ImageIO.read(object {}.javaClass.getResource("/koppter.png")!!).toPainter()
