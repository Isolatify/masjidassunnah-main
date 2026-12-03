package com.masjidassunnah.app.ui.icons

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lucide icons - https://lucide.dev (ISC licence).
 * Vendored from lucide-static SVGs and converted to Compose ImageVectors:
 * the same 24-unit grid, 2px stroke, round caps and joins. They tint with the
 * surrounding content colour like any other Compose icon.
 */
object Lucide {

    val ArrowLeft: ImageVector by lazy {
        ImageVector.Builder(
            name = "arrow-left", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 19f)
                lineTo(5f, 12f)
                lineTo(12f, 5f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19f, 12f)
                lineTo(5f, 12f)
            }
        }.build()
    }

    val ArrowRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "arrow-right", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 5f)
                lineTo(19f, 12f)
                lineTo(12f, 19f)
            }
        }.build()
    }

    val ArrowUpDown: ImageVector by lazy {
        ImageVector.Builder(
            name = "arrow-up-down", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 16f)
                lineTo(17f, 20f)
                lineTo(13f, 16f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(17f, 20f)
                lineTo(17f, 4f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 8f)
                lineTo(7f, 4f)
                lineTo(11f, 8f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(7f, 4f)
                lineTo(7f, 20f)
            }
        }.build()
    }

    val ArrowUpRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "arrow-up-right", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(7f, 7f)
                lineTo(17f, 7f)
                lineTo(17f, 17f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(7f, 17f)
                lineTo(17f, 7f)
            }
        }.build()
    }

    val Banknote: ImageVector by lazy {
        ImageVector.Builder(
            name = "banknote", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 6f)
                lineTo(20f, 6f)
                curveTo(21.105f, 6f, 22f, 6.895f, 22f, 8f)
                lineTo(22f, 16f)
                curveTo(22f, 17.105f, 21.105f, 18f, 20f, 18f)
                lineTo(4f, 18f)
                curveTo(2.895f, 18f, 2f, 17.105f, 2f, 16f)
                lineTo(2f, 8f)
                curveTo(2f, 6.895f, 2.895f, 6f, 4f, 6f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(14f, 12f)
                curveTo(14f, 13.105f, 13.105f, 14f, 12f, 14f)
                curveTo(10.895f, 14f, 10f, 13.105f, 10f, 12f)
                curveTo(10f, 10.895f, 10.895f, 10f, 12f, 10f)
                curveTo(13.105f, 10f, 14f, 10.895f, 14f, 12f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 12f)
                lineTo(6.01f, 12f)
                moveTo(18f, 12f)
                lineTo(18.01f, 12f)
            }
        }.build()
    }

    val BellRing: ImageVector by lazy {
        ImageVector.Builder(
            name = "bell-ring", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(10.268f, 21f)
                curveTo(10.625f, 21.619f, 11.286f, 22f, 12f, 22f)
                curveTo(12.714f, 22f, 13.375f, 21.619f, 13.732f, 21f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 8f)
                curveTo(22f, 5.7f, 21.2f, 3.7f, 20f, 2f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3.262f, 15.326f)
                curveTo(2.995f, 15.619f, 2.926f, 16.041f, 3.086f, 16.403f)
                curveTo(3.245f, 16.766f, 3.604f, 17f, 4f, 17f)
                lineTo(20f, 17f)
                curveTo(20.396f, 17f, 20.755f, 16.767f, 20.915f, 16.405f)
                curveTo(21.075f, 16.042f, 21.006f, 15.62f, 20.74f, 15.327f)
                curveTo(19.41f, 13.956f, 18f, 12.499f, 18f, 8f)
                curveTo(18f, 4.686f, 15.314f, 2f, 12f, 2f)
                curveTo(8.686f, 2f, 6f, 4.686f, 6f, 8f)
                curveTo(6f, 12.499f, 4.589f, 13.956f, 3.262f, 15.326f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 2f)
                curveTo(2.8f, 3.7f, 2f, 5.7f, 2f, 8f)
            }
        }.build()
    }

    val BookOpen: ImageVector by lazy {
        ImageVector.Builder(
            name = "book-open", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 7f)
                lineTo(12f, 21f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 18f)
                curveTo(2.448f, 18f, 2f, 17.552f, 2f, 17f)
                lineTo(2f, 4f)
                curveTo(2f, 3.448f, 2.448f, 3f, 3f, 3f)
                lineTo(8f, 3f)
                curveTo(10.209f, 3f, 12f, 4.791f, 12f, 7f)
                curveTo(12f, 4.791f, 13.791f, 3f, 16f, 3f)
                lineTo(21f, 3f)
                curveTo(21.552f, 3f, 22f, 3.448f, 22f, 4f)
                lineTo(22f, 17f)
                curveTo(22f, 17.552f, 21.552f, 18f, 21f, 18f)
                lineTo(15f, 18f)
                curveTo(13.343f, 18f, 12f, 19.343f, 12f, 21f)
                curveTo(12f, 19.343f, 10.657f, 18f, 9f, 18f)
                close()
            }
        }.build()
    }

    val CalendarCheck: ImageVector by lazy {
        ImageVector.Builder(
            name = "calendar-check", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 2f)
                lineTo(8f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 2f)
                lineTo(16f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 4f)
                lineTo(19f, 4f)
                curveTo(20.105f, 4f, 21f, 4.895f, 21f, 6f)
                lineTo(21f, 20f)
                curveTo(21f, 21.105f, 20.105f, 22f, 19f, 22f)
                lineTo(5f, 22f)
                curveTo(3.895f, 22f, 3f, 21.105f, 3f, 20f)
                lineTo(3f, 6f)
                curveTo(3f, 4.895f, 3.895f, 4f, 5f, 4f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 10f)
                lineTo(21f, 10f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 16f)
                lineTo(11f, 18f)
                lineTo(15f, 14f)
            }
        }.build()
    }

    val CalendarDays: ImageVector by lazy {
        ImageVector.Builder(
            name = "calendar-days", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 2f)
                lineTo(8f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 2f)
                lineTo(16f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 4f)
                lineTo(19f, 4f)
                curveTo(20.105f, 4f, 21f, 4.895f, 21f, 6f)
                lineTo(21f, 20f)
                curveTo(21f, 21.105f, 20.105f, 22f, 19f, 22f)
                lineTo(5f, 22f)
                curveTo(3.895f, 22f, 3f, 21.105f, 3f, 20f)
                lineTo(3f, 6f)
                curveTo(3f, 4.895f, 3.895f, 4f, 5f, 4f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 10f)
                lineTo(21f, 10f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 14f)
                lineTo(8.01f, 14f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 14f)
                lineTo(12.01f, 14f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 14f)
                lineTo(16.01f, 14f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 18f)
                lineTo(8.01f, 18f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 18f)
                lineTo(12.01f, 18f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 18f)
                lineTo(16.01f, 18f)
            }
        }.build()
    }

    val Calendar: ImageVector by lazy {
        ImageVector.Builder(
            name = "calendar", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 2f)
                lineTo(8f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 2f)
                lineTo(16f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 4f)
                lineTo(19f, 4f)
                curveTo(20.105f, 4f, 21f, 4.895f, 21f, 6f)
                lineTo(21f, 20f)
                curveTo(21f, 21.105f, 20.105f, 22f, 19f, 22f)
                lineTo(5f, 22f)
                curveTo(3.895f, 22f, 3f, 21.105f, 3f, 20f)
                lineTo(3f, 6f)
                curveTo(3f, 4.895f, 3.895f, 4f, 5f, 4f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 10f)
                lineTo(21f, 10f)
            }
        }.build()
    }

    val ChevronLeft: ImageVector by lazy {
        ImageVector.Builder(
            name = "chevron-left", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 18f)
                lineTo(9f, 12f)
                lineTo(15f, 6f)
            }
        }.build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "chevron-right", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 18f)
                lineTo(15f, 12f)
                lineTo(9f, 6f)
            }
        }.build()
    }

    val CircleCheck: ImageVector by lazy {
        ImageVector.Builder(
            name = "circle-check", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 12f)
                curveTo(22f, 17.523f, 17.523f, 22f, 12f, 22f)
                curveTo(6.477f, 22f, 2f, 17.523f, 2f, 12f)
                curveTo(2f, 6.477f, 6.477f, 2f, 12f, 2f)
                curveTo(17.523f, 2f, 22f, 6.477f, 22f, 12f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 12f)
                lineTo(11f, 14f)
                lineTo(15f, 10f)
            }
        }.build()
    }

    val Clock4: ImageVector by lazy {
        ImageVector.Builder(
            name = "clock-4", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 12f)
                curveTo(22f, 17.523f, 17.523f, 22f, 12f, 22f)
                curveTo(6.477f, 22f, 2f, 17.523f, 2f, 12f)
                curveTo(2f, 6.477f, 6.477f, 2f, 12f, 2f)
                curveTo(17.523f, 2f, 22f, 6.477f, 22f, 12f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 6f)
                lineTo(12f, 12f)
                lineTo(16f, 14f)
            }
        }.build()
    }

    val Clock: ImageVector by lazy {
        ImageVector.Builder(
            name = "clock", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 12f)
                curveTo(22f, 17.523f, 17.523f, 22f, 12f, 22f)
                curveTo(6.477f, 22f, 2f, 17.523f, 2f, 12f)
                curveTo(2f, 6.477f, 6.477f, 2f, 12f, 2f)
                curveTo(17.523f, 2f, 22f, 6.477f, 22f, 12f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 6f)
                lineTo(12f, 12f)
                lineTo(16f, 14f)
            }
        }.build()
    }

    val Compass: ImageVector by lazy {
        ImageVector.Builder(
            name = "compass", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16.24f, 7.76f)
                lineTo(14.436f, 13.171f)
                curveTo(14.237f, 13.768f, 13.768f, 14.237f, 13.171f, 14.436f)
                lineTo(7.76f, 16.24f)
                lineTo(9.564f, 10.829f)
                curveTo(9.763f, 10.232f, 10.232f, 9.763f, 10.829f, 9.564f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 12f)
                curveTo(22f, 17.523f, 17.523f, 22f, 12f, 22f)
                curveTo(6.477f, 22f, 2f, 17.523f, 2f, 12f)
                curveTo(2f, 6.477f, 6.477f, 2f, 12f, 2f)
                curveTo(17.523f, 2f, 22f, 6.477f, 22f, 12f)
                close()
            }
        }.build()
    }

    val ExternalLink: ImageVector by lazy {
        ImageVector.Builder(
            name = "external-link", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 3f)
                lineTo(21f, 3f)
                lineTo(21f, 9f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(10f, 14f)
                lineTo(21f, 3f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(18f, 13f)
                lineTo(18f, 19f)
                curveTo(18f, 20.105f, 17.105f, 21f, 16f, 21f)
                lineTo(5f, 21f)
                curveTo(3.895f, 21f, 3f, 20.105f, 3f, 19f)
                lineTo(3f, 8f)
                curveTo(3f, 6.895f, 3.895f, 6f, 5f, 6f)
                lineTo(11f, 6f)
            }
        }.build()
    }

    val Globe: ImageVector by lazy {
        ImageVector.Builder(
            name = "globe", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 12f)
                curveTo(22f, 17.523f, 17.523f, 22f, 12f, 22f)
                curveTo(6.477f, 22f, 2f, 17.523f, 2f, 12f)
                curveTo(2f, 6.477f, 6.477f, 2f, 12f, 2f)
                curveTo(17.523f, 2f, 22f, 6.477f, 22f, 12f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 2f)
                curveTo(6.667f, 7.6f, 6.667f, 16.4f, 12f, 22f)
                curveTo(17.333f, 16.4f, 17.333f, 7.6f, 12f, 2f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 12f)
                lineTo(22f, 12f)
            }
        }.build()
    }

    val Hand: ImageVector by lazy {
        ImageVector.Builder(
            name = "hand", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(18f, 11f)
                lineTo(18f, 6f)
                curveTo(18f, 4.895f, 17.105f, 4f, 16f, 4f)
                curveTo(14.895f, 4f, 14f, 4.895f, 14f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(14f, 10f)
                lineTo(14f, 4f)
                curveTo(14f, 2.895f, 13.105f, 2f, 12f, 2f)
                curveTo(10.895f, 2f, 10f, 2.895f, 10f, 4f)
                lineTo(10f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(10f, 10.5f)
                lineTo(10f, 6f)
                curveTo(10f, 4.895f, 9.105f, 4f, 8f, 4f)
                curveTo(6.895f, 4f, 6f, 4.895f, 6f, 6f)
                lineTo(6f, 14f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(18f, 8f)
                curveTo(18f, 6.895f, 18.895f, 6f, 20f, 6f)
                curveTo(21.105f, 6f, 22f, 6.895f, 22f, 8f)
                lineTo(22f, 14f)
                curveTo(22f, 18.418f, 18.418f, 22f, 14f, 22f)
                lineTo(12f, 22f)
                curveTo(9.2f, 22f, 7.5f, 21.14f, 6.01f, 19.66f)
                lineTo(2.41f, 16.06f)
                curveTo(1.695f, 15.269f, 1.727f, 14.056f, 2.483f, 13.303f)
                curveTo(3.238f, 12.55f, 4.451f, 12.523f, 5.24f, 13.24f)
                lineTo(7f, 15f)
            }
        }.build()
    }

    val HeartHandshake: ImageVector by lazy {
        ImageVector.Builder(
            name = "heart-handshake", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19f, 14f)
                curveTo(20.49f, 12.54f, 22f, 10.79f, 22f, 8.5f)
                curveTo(22f, 5.462f, 19.538f, 3f, 16.5f, 3f)
                curveTo(14.74f, 3f, 13.5f, 3.5f, 12f, 5f)
                curveTo(10.5f, 3.5f, 9.26f, 3f, 7.5f, 3f)
                curveTo(4.462f, 3f, 2f, 5.462f, 2f, 8.5f)
                curveTo(2f, 10.8f, 3.5f, 12.55f, 5f, 14f)
                lineTo(12f, 21f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 5f)
                lineTo(9.04f, 7.96f)
                curveTo(8.63f, 8.367f, 8.399f, 8.922f, 8.399f, 9.5f)
                curveTo(8.399f, 10.078f, 8.63f, 10.633f, 9.04f, 11.04f)
                curveTo(9.86f, 11.86f, 11.17f, 11.89f, 12.04f, 11.11f)
                lineTo(14.11f, 9.21f)
                curveTo(15.185f, 8.235f, 16.825f, 8.235f, 17.9f, 9.21f)
                lineTo(20.86f, 11.87f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(18f, 15f)
                lineTo(16f, 13f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 18f)
                lineTo(13f, 16f)
            }
        }.build()
    }

    val House: ImageVector by lazy {
        ImageVector.Builder(
            name = "house", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 21f)
                lineTo(15f, 13f)
                curveTo(15f, 12.448f, 14.552f, 12f, 14f, 12f)
                lineTo(10f, 12f)
                curveTo(9.448f, 12f, 9f, 12.448f, 9f, 13f)
                lineTo(9f, 21f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 10f)
                curveTo(3f, 9.411f, 3.259f, 8.852f, 3.709f, 8.472f)
                lineTo(10.709f, 2.473f)
                curveTo(11.454f, 1.843f, 12.546f, 1.843f, 13.291f, 2.473f)
                lineTo(20.291f, 8.472f)
                curveTo(20.741f, 8.852f, 21f, 9.411f, 21f, 10f)
                lineTo(21f, 19f)
                curveTo(21f, 20.105f, 20.105f, 21f, 19f, 21f)
                lineTo(5f, 21f)
                curveTo(3.895f, 21f, 3f, 20.105f, 3f, 19f)
                close()
            }
        }.build()
    }

    val Info: ImageVector by lazy {
        ImageVector.Builder(
            name = "info", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 12f)
                curveTo(22f, 17.523f, 17.523f, 22f, 12f, 22f)
                curveTo(6.477f, 22f, 2f, 17.523f, 2f, 12f)
                curveTo(2f, 6.477f, 6.477f, 2f, 12f, 2f)
                curveTo(17.523f, 2f, 22f, 6.477f, 22f, 12f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 16f)
                lineTo(12f, 12f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 8f)
                lineTo(12.01f, 8f)
            }
        }.build()
    }

    val Landmark: ImageVector by lazy {
        ImageVector.Builder(
            name = "landmark", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 22f)
                lineTo(21f, 22f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 18f)
                lineTo(6f, 11f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(10f, 18f)
                lineTo(10f, 11f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(14f, 18f)
                lineTo(14f, 11f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(18f, 18f)
                lineTo(18f, 11f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 2f)
                lineTo(20f, 7f)
                lineTo(4f, 7f)
                close()
            }
        }.build()
    }

    val Mail: ImageVector by lazy {
        ImageVector.Builder(
            name = "mail", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 4f)
                lineTo(20f, 4f)
                curveTo(21.105f, 4f, 22f, 4.895f, 22f, 6f)
                lineTo(22f, 18f)
                curveTo(22f, 19.105f, 21.105f, 20f, 20f, 20f)
                lineTo(4f, 20f)
                curveTo(2.895f, 20f, 2f, 19.105f, 2f, 18f)
                lineTo(2f, 6f)
                curveTo(2f, 4.895f, 2.895f, 4f, 4f, 4f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 7f)
                lineTo(13.03f, 12.7f)
                curveTo(12.4f, 13.095f, 11.6f, 13.095f, 10.97f, 12.7f)
                lineTo(2f, 7f)
            }
        }.build()
    }

    val MapPin: ImageVector by lazy {
        ImageVector.Builder(
            name = "map-pin", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 10f)
                curveTo(20f, 14.993f, 14.461f, 20.193f, 12.601f, 21.799f)
                curveTo(12.245f, 22.067f, 11.755f, 22.067f, 11.399f, 21.799f)
                curveTo(9.539f, 20.193f, 4f, 14.993f, 4f, 10f)
                curveTo(4f, 5.582f, 7.582f, 2f, 12f, 2f)
                curveTo(16.418f, 2f, 20f, 5.582f, 20f, 10f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 10f)
                curveTo(15f, 11.657f, 13.657f, 13f, 12f, 13f)
                curveTo(10.343f, 13f, 9f, 11.657f, 9f, 10f)
                curveTo(9f, 8.343f, 10.343f, 7f, 12f, 7f)
                curveTo(13.657f, 7f, 15f, 8.343f, 15f, 10f)
                close()
            }
        }.build()
    }

    val MoonStar: ImageVector by lazy {
        ImageVector.Builder(
            name = "moon-star", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3f)
                curveTo(9.515f, 5.485f, 9.515f, 9.515f, 12f, 12f)
                curveTo(14.485f, 14.485f, 18.515f, 14.485f, 21f, 12f)
                curveTo(21f, 16.971f, 16.971f, 21f, 12f, 21f)
                curveTo(7.029f, 21f, 3f, 16.971f, 3f, 12f)
                curveTo(3f, 7.029f, 7.029f, 3f, 12f, 3f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 3f)
                lineTo(20f, 7f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 5f)
                lineTo(18f, 5f)
            }
        }.build()
    }

    val Moon: ImageVector by lazy {
        ImageVector.Builder(
            name = "moon", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3f)
                curveTo(9.515f, 5.485f, 9.515f, 9.515f, 12f, 12f)
                curveTo(14.485f, 14.485f, 18.515f, 14.485f, 21f, 12f)
                curveTo(21f, 16.971f, 16.971f, 21f, 12f, 21f)
                curveTo(7.029f, 21f, 3f, 16.971f, 3f, 12f)
                curveTo(3f, 7.029f, 7.029f, 3f, 12f, 3f)
                close()
            }
        }.build()
    }

    val Navigation: ImageVector by lazy {
        ImageVector.Builder(
            name = "navigation", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 11f)
                lineTo(22f, 2f)
                lineTo(13f, 21f)
                lineTo(11f, 13f)
                lineTo(3f, 11f)
                close()
            }
        }.build()
    }

    val Phone: ImageVector by lazy {
        ImageVector.Builder(
            name = "phone", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 16.92f)
                lineTo(22f, 19.92f)
                curveTo(22.002f, 20.483f, 21.767f, 21.021f, 21.352f, 21.402f)
                curveTo(20.937f, 21.783f, 20.381f, 21.971f, 19.82f, 21.92f)
                curveTo(16.743f, 21.586f, 13.787f, 20.534f, 11.19f, 18.85f)
                curveTo(8.774f, 17.315f, 6.725f, 15.266f, 5.19f, 12.85f)
                curveTo(3.5f, 10.241f, 2.448f, 7.271f, 2.12f, 4.18f)
                curveTo(2.069f, 3.621f, 2.256f, 3.066f, 2.635f, 2.652f)
                curveTo(3.013f, 2.237f, 3.549f, 2.001f, 4.11f, 2f)
                lineTo(7.11f, 2f)
                curveTo(8.114f, 1.99f, 8.97f, 2.726f, 9.11f, 3.72f)
                curveTo(9.237f, 4.68f, 9.471f, 5.623f, 9.81f, 6.53f)
                curveTo(10.085f, 7.261f, 9.909f, 8.085f, 9.36f, 8.64f)
                lineTo(8.09f, 9.91f)
                curveTo(9.514f, 12.414f, 11.586f, 14.486f, 14.09f, 15.91f)
                lineTo(15.36f, 14.64f)
                curveTo(15.915f, 14.091f, 16.739f, 13.915f, 17.47f, 14.19f)
                curveTo(18.377f, 14.529f, 19.32f, 14.763f, 20.28f, 14.89f)
                curveTo(21.286f, 15.032f, 22.025f, 15.905f, 22f, 16.92f)
                close()
            }
        }.build()
    }

    val Plus: ImageVector by lazy {
        ImageVector.Builder(
            name = "plus", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
            }
        }.build()
    }

    val RefreshCw: ImageVector by lazy {
        ImageVector.Builder(
            name = "refresh-cw", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 12f)
                curveTo(3f, 7.029f, 7.029f, 3f, 12f, 3f)
                curveTo(14.516f, 3.009f, 16.931f, 3.991f, 18.74f, 5.74f)
                lineTo(21f, 8f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 3f)
                lineTo(21f, 8f)
                lineTo(16f, 8f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 12f)
                curveTo(21f, 16.971f, 16.971f, 21f, 12f, 21f)
                curveTo(9.484f, 20.991f, 7.069f, 20.009f, 5.26f, 18.26f)
                lineTo(3f, 16f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 16f)
                lineTo(3f, 16f)
                lineTo(3f, 21f)
            }
        }.build()
    }

    val Repeat: ImageVector by lazy {
        ImageVector.Builder(
            name = "repeat", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(17f, 2f)
                lineTo(21f, 6f)
                lineTo(17f, 10f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 11f)
                lineTo(3f, 10f)
                curveTo(3f, 7.791f, 4.791f, 6f, 7f, 6f)
                lineTo(21f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(7f, 22f)
                lineTo(3f, 18f)
                lineTo(7f, 14f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 13f)
                lineTo(21f, 14f)
                curveTo(21f, 16.209f, 19.209f, 18f, 17f, 18f)
                lineTo(3f, 18f)
            }
        }.build()
    }

    val Search: ImageVector by lazy {
        ImageVector.Builder(
            name = "search", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19f, 11f)
                curveTo(19f, 15.418f, 15.418f, 19f, 11f, 19f)
                curveTo(6.582f, 19f, 3f, 15.418f, 3f, 11f)
                curveTo(3f, 6.582f, 6.582f, 3f, 11f, 3f)
                curveTo(15.418f, 3f, 19f, 6.582f, 19f, 11f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 21f)
                lineTo(16.7f, 16.7f)
            }
        }.build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder(
            name = "settings", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12.22f, 2f)
                lineTo(11.78f, 2f)
                curveTo(10.675f, 2f, 9.78f, 2.895f, 9.78f, 4f)
                lineTo(9.78f, 4.18f)
                curveTo(9.779f, 4.894f, 9.398f, 5.553f, 8.78f, 5.91f)
                lineTo(8.35f, 6.16f)
                curveTo(7.731f, 6.517f, 6.969f, 6.517f, 6.35f, 6.16f)
                lineTo(6.2f, 6.08f)
                curveTo(5.244f, 5.529f, 4.023f, 5.855f, 3.47f, 6.81f)
                lineTo(3.25f, 7.19f)
                curveTo(2.699f, 8.146f, 3.025f, 9.367f, 3.98f, 9.92f)
                lineTo(4.13f, 10.02f)
                curveTo(4.745f, 10.375f, 5.126f, 11.03f, 5.13f, 11.74f)
                lineTo(5.13f, 12.25f)
                curveTo(5.133f, 12.967f, 4.751f, 13.631f, 4.13f, 13.99f)
                lineTo(3.98f, 14.08f)
                curveTo(3.025f, 14.633f, 2.699f, 15.854f, 3.25f, 16.81f)
                lineTo(3.47f, 17.19f)
                curveTo(4.023f, 18.145f, 5.244f, 18.471f, 6.2f, 17.92f)
                lineTo(6.35f, 17.84f)
                curveTo(6.969f, 17.483f, 7.731f, 17.483f, 8.35f, 17.84f)
                lineTo(8.78f, 18.09f)
                curveTo(9.398f, 18.447f, 9.779f, 19.106f, 9.78f, 19.82f)
                lineTo(9.78f, 20f)
                curveTo(9.78f, 21.105f, 10.675f, 22f, 11.78f, 22f)
                lineTo(12.22f, 22f)
                curveTo(13.325f, 22f, 14.22f, 21.105f, 14.22f, 20f)
                lineTo(14.22f, 19.82f)
                curveTo(14.221f, 19.106f, 14.602f, 18.447f, 15.22f, 18.09f)
                lineTo(15.65f, 17.84f)
                curveTo(16.269f, 17.483f, 17.031f, 17.483f, 17.65f, 17.84f)
                lineTo(17.8f, 17.92f)
                curveTo(18.756f, 18.471f, 19.977f, 18.145f, 20.53f, 17.19f)
                lineTo(20.75f, 16.8f)
                curveTo(21.301f, 15.844f, 20.975f, 14.623f, 20.02f, 14.07f)
                lineTo(19.87f, 13.99f)
                curveTo(19.249f, 13.631f, 18.867f, 12.967f, 18.87f, 12.25f)
                lineTo(18.87f, 11.75f)
                curveTo(18.867f, 11.033f, 19.249f, 10.369f, 19.87f, 10.01f)
                lineTo(20.02f, 9.92f)
                curveTo(20.975f, 9.367f, 21.301f, 8.146f, 20.75f, 7.19f)
                lineTo(20.53f, 6.81f)
                curveTo(19.977f, 5.855f, 18.756f, 5.529f, 17.8f, 6.08f)
                lineTo(17.65f, 6.16f)
                curveTo(17.031f, 6.517f, 16.269f, 6.517f, 15.65f, 6.16f)
                lineTo(15.22f, 5.91f)
                curveTo(14.602f, 5.553f, 14.221f, 4.894f, 14.22f, 4.18f)
                lineTo(14.22f, 4f)
                curveTo(14.22f, 2.895f, 13.325f, 2f, 12.22f, 2f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 12f)
                curveTo(15f, 13.657f, 13.657f, 15f, 12f, 15f)
                curveTo(10.343f, 15f, 9f, 13.657f, 9f, 12f)
                curveTo(9f, 10.343f, 10.343f, 9f, 12f, 9f)
                curveTo(13.657f, 9f, 15f, 10.343f, 15f, 12f)
                close()
            }
        }.build()
    }

    val Share2: ImageVector by lazy {
        ImageVector.Builder(
            name = "share-2", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 5f)
                curveTo(21f, 6.657f, 19.657f, 8f, 18f, 8f)
                curveTo(16.343f, 8f, 15f, 6.657f, 15f, 5f)
                curveTo(15f, 3.343f, 16.343f, 2f, 18f, 2f)
                curveTo(19.657f, 2f, 21f, 3.343f, 21f, 5f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 12f)
                curveTo(9f, 13.657f, 7.657f, 15f, 6f, 15f)
                curveTo(4.343f, 15f, 3f, 13.657f, 3f, 12f)
                curveTo(3f, 10.343f, 4.343f, 9f, 6f, 9f)
                curveTo(7.657f, 9f, 9f, 10.343f, 9f, 12f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 19f)
                curveTo(21f, 20.657f, 19.657f, 22f, 18f, 22f)
                curveTo(16.343f, 22f, 15f, 20.657f, 15f, 19f)
                curveTo(15f, 17.343f, 16.343f, 16f, 18f, 16f)
                curveTo(19.657f, 16f, 21f, 17.343f, 21f, 19f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8.59f, 13.51f)
                lineTo(15.42f, 17.49f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15.41f, 6.51f)
                lineTo(8.59f, 10.49f)
            }
        }.build()
    }

    val SlidersHorizontal: ImageVector by lazy {
        ImageVector.Builder(
            name = "sliders-horizontal", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 4f)
                lineTo(14f, 4f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(10f, 4f)
                lineTo(3f, 4f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 12f)
                lineTo(12f, 12f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 12f)
                lineTo(3f, 12f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 20f)
                lineTo(16f, 20f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 20f)
                lineTo(3f, 20f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(14f, 2f)
                lineTo(14f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 10f)
                lineTo(8f, 14f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 18f)
                lineTo(16f, 22f)
            }
        }.build()
    }

    val Star: ImageVector by lazy {
        ImageVector.Builder(
            name = "star", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(11.525f, 2.295f)
                curveTo(11.614f, 2.114f, 11.798f, 2f, 12f, 2f)
                curveTo(12.202f, 2f, 12.386f, 2.114f, 12.475f, 2.295f)
                lineTo(14.785f, 6.974f)
                curveTo(15.094f, 7.599f, 15.69f, 8.033f, 16.38f, 8.134f)
                lineTo(21.546f, 8.89f)
                curveTo(21.746f, 8.919f, 21.912f, 9.059f, 21.974f, 9.251f)
                curveTo(22.036f, 9.442f, 21.984f, 9.653f, 21.84f, 9.794f)
                lineTo(18.104f, 13.432f)
                curveTo(17.604f, 13.919f, 17.375f, 14.622f, 17.493f, 15.31f)
                lineTo(18.375f, 20.45f)
                curveTo(18.41f, 20.65f, 18.329f, 20.852f, 18.165f, 20.971f)
                curveTo(18.001f, 21.09f, 17.783f, 21.105f, 17.604f, 21.01f)
                lineTo(12.986f, 18.582f)
                curveTo(12.368f, 18.258f, 11.631f, 18.258f, 11.013f, 18.582f)
                lineTo(6.396f, 21.01f)
                curveTo(6.217f, 21.105f, 6f, 21.089f, 5.836f, 20.97f)
                curveTo(5.673f, 20.851f, 5.591f, 20.649f, 5.626f, 20.45f)
                lineTo(6.507f, 15.311f)
                curveTo(6.625f, 14.622f, 6.397f, 13.92f, 5.896f, 13.432f)
                lineTo(2.16f, 9.795f)
                curveTo(2.014f, 9.654f, 1.962f, 9.443f, 2.024f, 9.25f)
                curveTo(2.087f, 9.058f, 2.253f, 8.917f, 2.454f, 8.889f)
                lineTo(7.619f, 8.134f)
                curveTo(8.31f, 8.034f, 8.907f, 7.6f, 9.216f, 6.974f)
                close()
            }
        }.build()
    }

    val Sun: ImageVector by lazy {
        ImageVector.Builder(
            name = "sun", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 12f)
                curveTo(16f, 14.209f, 14.209f, 16f, 12f, 16f)
                curveTo(9.791f, 16f, 8f, 14.209f, 8f, 12f)
                curveTo(8f, 9.791f, 9.791f, 8f, 12f, 8f)
                curveTo(14.209f, 8f, 16f, 9.791f, 16f, 12f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 2f)
                lineTo(12f, 4f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 20f)
                lineTo(12f, 22f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4.93f, 4.93f)
                lineTo(6.34f, 6.34f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(17.66f, 17.66f)
                lineTo(19.07f, 19.07f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 12f)
                lineTo(4f, 12f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 12f)
                lineTo(22f, 12f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6.34f, 17.66f)
                lineTo(4.93f, 19.07f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19.07f, 4.93f)
                lineTo(17.66f, 6.34f)
            }
        }.build()
    }

    val Sunrise: ImageVector by lazy {
        ImageVector.Builder(
            name = "sunrise", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 2f)
                lineTo(12f, 10f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4.93f, 10.93f)
                lineTo(6.34f, 12.34f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 18f)
                lineTo(4f, 18f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 18f)
                lineTo(22f, 18f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19.07f, 10.93f)
                lineTo(17.66f, 12.34f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 22f)
                lineTo(2f, 22f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 6f)
                lineTo(12f, 2f)
                lineTo(16f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 18f)
                curveTo(16f, 15.791f, 14.209f, 14f, 12f, 14f)
                curveTo(9.791f, 14f, 8f, 15.791f, 8f, 18f)
            }
        }.build()
    }

    val Sunset: ImageVector by lazy {
        ImageVector.Builder(
            name = "sunset", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 10f)
                lineTo(12f, 2f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4.93f, 10.93f)
                lineTo(6.34f, 12.34f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 18f)
                lineTo(4f, 18f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 18f)
                lineTo(22f, 18f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19.07f, 10.93f)
                lineTo(17.66f, 12.34f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 22f)
                lineTo(2f, 22f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 6f)
                lineTo(12f, 10f)
                lineTo(8f, 6f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 18f)
                curveTo(16f, 15.791f, 14.209f, 14f, 12f, 14f)
                curveTo(9.791f, 14f, 8f, 15.791f, 8f, 18f)
            }
        }.build()
    }

    val Ticket: ImageVector by lazy {
        ImageVector.Builder(
            name = "ticket", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 9f)
                curveTo(3.657f, 9f, 5f, 10.343f, 5f, 12f)
                curveTo(5f, 13.657f, 3.657f, 15f, 2f, 15f)
                lineTo(2f, 17f)
                curveTo(2f, 18.105f, 2.895f, 19f, 4f, 19f)
                lineTo(20f, 19f)
                curveTo(21.105f, 19f, 22f, 18.105f, 22f, 17f)
                lineTo(22f, 15f)
                curveTo(20.343f, 15f, 19f, 13.657f, 19f, 12f)
                curveTo(19f, 10.343f, 20.343f, 9f, 22f, 9f)
                lineTo(22f, 7f)
                curveTo(22f, 5.895f, 21.105f, 5f, 20f, 5f)
                lineTo(4f, 5f)
                curveTo(2.895f, 5f, 2f, 5.895f, 2f, 7f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(13f, 5f)
                lineTo(13f, 7f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(13f, 17f)
                lineTo(13f, 19f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(13f, 11f)
                lineTo(13f, 13f)
            }
        }.build()
    }

    val Type: ImageVector by lazy {
        ImageVector.Builder(
            name = "type", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 7f)
                lineTo(4f, 4f)
                lineTo(20f, 4f)
                lineTo(20f, 7f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 20f)
                lineTo(15f, 20f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 4f)
                lineTo(12f, 20f)
            }
        }.build()
    }

    val UserRound: ImageVector by lazy {
        ImageVector.Builder(
            name = "user-round", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(17f, 8f)
                curveTo(17f, 10.761f, 14.761f, 13f, 12f, 13f)
                curveTo(9.239f, 13f, 7f, 10.761f, 7f, 8f)
                curveTo(7f, 5.239f, 9.239f, 3f, 12f, 3f)
                curveTo(14.761f, 3f, 17f, 5.239f, 17f, 8f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 21f)
                curveTo(20f, 16.582f, 16.418f, 13f, 12f, 13f)
                curveTo(7.582f, 13f, 4f, 16.582f, 4f, 21f)
            }
        }.build()
    }

    val Users: ImageVector by lazy {
        ImageVector.Builder(
            name = "users", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 21f)
                lineTo(16f, 19f)
                curveTo(16f, 16.791f, 14.209f, 15f, 12f, 15f)
                lineTo(6f, 15f)
                curveTo(3.791f, 15f, 2f, 16.791f, 2f, 19f)
                lineTo(2f, 21f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(13f, 7f)
                curveTo(13f, 9.209f, 11.209f, 11f, 9f, 11f)
                curveTo(6.791f, 11f, 5f, 9.209f, 5f, 7f)
                curveTo(5f, 4.791f, 6.791f, 3f, 9f, 3f)
                curveTo(11.209f, 3f, 13f, 4.791f, 13f, 7f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 21f)
                lineTo(22f, 19f)
                curveTo(21.999f, 17.177f, 20.765f, 15.586f, 19f, 15.13f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16f, 3.13f)
                curveTo(17.77f, 3.583f, 19.008f, 5.178f, 19.008f, 7.005f)
                curveTo(19.008f, 8.832f, 17.77f, 10.427f, 16f, 10.88f)
            }
        }.build()
    }

    val WifiOff: ImageVector by lazy {
        ImageVector.Builder(
            name = "wifi-off", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 20f)
                lineTo(12.01f, 20f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8.5f, 16.429f)
                curveTo(10.444f, 14.523f, 13.556f, 14.523f, 15.5f, 16.429f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 12.859f)
                curveTo(6.418f, 11.469f, 8.218f, 10.532f, 10.17f, 10.169f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19f, 12.859f)
                curveTo(18.398f, 12.269f, 17.724f, 11.757f, 16.993f, 11.336f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 8.82f)
                curveTo(3.237f, 7.714f, 4.648f, 6.821f, 6.177f, 6.177f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 8.82f)
                curveTo(18.917f, 6.063f, 14.833f, 4.701f, 10.712f, 5.056f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 2f)
                lineTo(22f, 22f)
            }
        }.build()
    }

    val X: ImageVector by lazy {
        ImageVector.Builder(
            name = "x", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
            path(
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
            }
        }.build()
    }
}
