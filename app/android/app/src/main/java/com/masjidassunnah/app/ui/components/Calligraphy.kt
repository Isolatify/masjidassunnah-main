package com.masjidassunnah.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import com.masjidassunnah.app.R

/**
 * The masjid's own square-Kufic calligraphy texture — `background.png`, a
 * near-transparent tile whose strokes are built as an alpha mask so the same
 * asset dresses every surface: white strokes over brand green, green strokes
 * on cream, white over the deep panel.
 *
 * Drawn with mirror-tiling so any panel size fills seamlessly.
 */
@Composable
fun Calligraphy(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    opacity: Float = 0.12f,
    /** Accepted and ignored — same signature surface as the old girih art. */
    spacing: Float = 0f,
) {
    if (opacity <= 0f) return
    val image = ImageBitmap.imageResource(R.drawable.calligraphy)

    Canvas(modifier = modifier) {
        if (size.width < 2f || size.height < 2f) return@Canvas
        // Tile about 300dp wide, keeping the source's 16:9 aspect.
        val tileH = size.height.coerceAtMost(190f)
        val tileW = tileH * (image.width.toFloat() / image.height.toFloat())
        val cols = (size.width / tileW).toInt() + 1
        val rows = (size.height / tileH).toInt() + 1

        val canvas = drawContext.canvas
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val mirrorX = col % 2 == 1
                val mirrorY = row % 2 == 1
                canvas.save()
                canvas.translate(
                    col * tileW + (if (mirrorX) tileW else 0f),
                    row * tileH + (if (mirrorY) tileH else 0f),
                )
                canvas.scale(if (mirrorX) -1f else 1f, if (mirrorY) -1f else 1f)
                drawImage(
                    image = image,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(image.width, image.height),
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(tileW.toInt().coerceAtLeast(1), tileH.toInt().coerceAtLeast(1)),
                    alpha = opacity,
                    colorFilter = ColorFilter.tint(tint),
                    filterQuality = FilterQuality.Low,
                )
                canvas.restore()
            }
        }
    }
}
