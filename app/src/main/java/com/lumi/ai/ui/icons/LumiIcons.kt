package com.lumi.ai.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object LumiIcons {
    private fun vec(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    val Menu: ImageVector by lazy {
        vec("Menu") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(15f, 12f)
                moveTo(4f, 17f); lineTo(20f, 17f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        vec("Settings") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 15f)
                curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
                curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
                curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
                curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                close()
                moveTo(19.4f, 15f)
                lineTo(20.6f, 17f); lineTo(18.6f, 19.6f); lineTo(16.4f, 18.8f)
                lineTo(14.8f, 20f); lineTo(14.2f, 22f); lineTo(9.8f, 22f)
                lineTo(9.2f, 20f); lineTo(7.6f, 18.8f); lineTo(5.4f, 19.6f)
                lineTo(3.4f, 17f); lineTo(4.6f, 15f); lineTo(4f, 12f)
                lineTo(4.6f, 9f); lineTo(3.4f, 7f); lineTo(5.4f, 4.4f)
                lineTo(7.6f, 5.2f); lineTo(9.2f, 4f); lineTo(9.8f, 2f)
                lineTo(14.2f, 2f); lineTo(14.8f, 4f); lineTo(16.4f, 5.2f)
                lineTo(18.6f, 4.4f); lineTo(20.6f, 7f); lineTo(19.4f, 9f)
                lineTo(20f, 12f); close()
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        vec("Sparkle") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2.5f)
                curveTo(13.2f, 8.2f, 15.8f, 10.8f, 21.5f, 12f)
                curveTo(15.8f, 13.2f, 13.2f, 15.8f, 12f, 21.5f)
                curveTo(10.8f, 15.8f, 8.2f, 13.2f, 2.5f, 12f)
                curveTo(8.2f, 10.8f, 10.8f, 8.2f, 12f, 2.5f)
                close()
            }
        }
    }

    val Send: ImageVector by lazy {
        vec("Send") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 19f); lineTo(12f, 5f)
                moveTo(6.5f, 10.5f); lineTo(12f, 5f); lineTo(17.5f, 10.5f)
            }
        }
    }

    val Mic: ImageVector by lazy {
        vec("Mic") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                curveTo(10.3f, 3f, 9f, 4.3f, 9f, 6f)
                lineTo(9f, 11f)
                curveTo(9f, 12.7f, 10.3f, 14f, 12f, 14f)
                curveTo(13.7f, 14f, 15f, 12.7f, 15f, 11f)
                lineTo(15f, 6f)
                curveTo(15f, 4.3f, 13.7f, 3f, 12f, 3f)
                close()
                moveTo(6f, 11f)
                curveTo(6f, 14.3f, 8.7f, 17f, 12f, 17f)
                curveTo(15.3f, 17f, 18f, 14.3f, 18f, 11f)
                moveTo(12f, 17f); lineTo(12f, 21f)
                moveTo(9f, 21f); lineTo(15f, 21f)
            }
        }
    }

    val Attach: ImageVector by lazy {
        vec("Attach") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.5f, 6.5f)
                lineTo(8.5f, 13.5f)
                curveTo(7.4f, 14.6f, 7.4f, 16.4f, 8.5f, 17.5f)
                curveTo(9.6f, 18.6f, 11.4f, 18.6f, 12.5f, 17.5f)
                lineTo(19f, 11f)
                curveTo(20.9f, 9.1f, 20.9f, 6f, 19f, 4.1f)
                curveTo(17.1f, 2.2f, 14f, 2.2f, 12.1f, 4.1f)
                lineTo(5.6f, 10.6f)
                curveTo(3f, 13.2f, 3f, 17.4f, 5.6f, 20f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        vec("Copy") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 9f); lineTo(18f, 9f); lineTo(18f, 20f); lineTo(9f, 20f); close()
                moveTo(6f, 15f); lineTo(5f, 15f); lineTo(5f, 4f); lineTo(14f, 4f); lineTo(14f, 6f)
            }
        }
    }

    val Check: ImageVector by lazy {
        vec("Check") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f); lineTo(9.5f, 17f); lineTo(19f, 7.5f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        vec("Refresh") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 12f)
                curveTo(20f, 16.4f, 16.4f, 20f, 12f, 20f)
                curveTo(7.6f, 20f, 4f, 16.4f, 4f, 12f)
                curveTo(4f, 7.6f, 7.6f, 4f, 12f, 4f)
                curveTo(14.7f, 4f, 17.1f, 5.3f, 18.5f, 7.4f)
                moveTo(19f, 3.5f); lineTo(19f, 8f); lineTo(14.5f, 8f)
            }
        }
    }

    val ThumbUp: ImageVector by lazy {
        vec("ThumbUp") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 10f); lineTo(7f, 20f); lineTo(3f, 20f); lineTo(3f, 10f); close()
                moveTo(7f, 10f); lineTo(11f, 3.5f)
                curveTo(12.2f, 3.5f, 13f, 4.5f, 13f, 6f)
                lineTo(13f, 9f); lineTo(19f, 9f)
                curveTo(20.4f, 9f, 21.3f, 10.3f, 21f, 11.7f)
                lineTo(19.6f, 18.2f)
                curveTo(19.3f, 19.3f, 18.4f, 20f, 17.2f, 20f)
                lineTo(7f, 20f)
            }
        }
    }

    val ThumbDown: ImageVector by lazy {
        vec("ThumbDown") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17f, 14f); lineTo(17f, 4f); lineTo(21f, 4f); lineTo(21f, 14f); close()
                moveTo(17f, 14f); lineTo(13f, 20.5f)
                curveTo(11.8f, 20.5f, 11f, 19.5f, 11f, 18f)
                lineTo(11f, 15f); lineTo(5f, 15f)
                curveTo(3.6f, 15f, 2.7f, 13.7f, 3f, 12.3f)
                lineTo(4.4f, 5.8f)
                curveTo(4.7f, 4.7f, 5.6f, 4f, 6.8f, 4f)
                lineTo(17f, 4f)
            }
        }
    }

    val Code: ImageVector by lazy {
        vec("Code") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 7f); lineTo(3f, 12f); lineTo(8f, 17f)
                moveTo(16f, 7f); lineTo(21f, 12f); lineTo(16f, 17f)
                moveTo(13.5f, 5f); lineTo(10.5f, 19f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        vec("Edit") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 20f); lineTo(8.5f, 19f); lineTo(19f, 8.5f)
                lineTo(15.5f, 5f); lineTo(5f, 15.5f); close()
                moveTo(13.5f, 7f); lineTo(17f, 10.5f)
            }
        }
    }

    val Book: ImageVector by lazy {
        vec("Book") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 5f); lineTo(10f, 5f); curveTo(11.1f, 5f, 12f, 5.9f, 12f, 7f)
                lineTo(12f, 19f); curveTo(12f, 17.9f, 11.1f, 17f, 10f, 17f); lineTo(4f, 17f); close()
                moveTo(20f, 5f); lineTo(14f, 5f); curveTo(12.9f, 5f, 12f, 5.9f, 12f, 7f)
                lineTo(12f, 19f); curveTo(12f, 17.9f, 12.9f, 17f, 14f, 17f); lineTo(20f, 17f); close()
            }
        }
    }

    val Lightbulb: ImageVector by lazy {
        vec("Lightbulb") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 18f); lineTo(15f, 18f)
                moveTo(10f, 21f); lineTo(14f, 21f)
                moveTo(12f, 3f)
                curveTo(8.7f, 3f, 6f, 5.7f, 6f, 9f)
                curveTo(6f, 11.4f, 7.4f, 13.4f, 9f, 14.5f)
                lineTo(9f, 16f); lineTo(15f, 16f); lineTo(15f, 14.5f)
                curveTo(16.6f, 13.4f, 18f, 11.4f, 18f, 9f)
                curveTo(18f, 5.7f, 15.3f, 3f, 12f, 3f)
                close()
            }
        }
    }

    val Add: ImageVector by lazy {
        vec("Add") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        vec("ChevronDown") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9.5f); lineTo(12f, 15.5f); lineTo(18f, 9.5f)
            }
        }
    }

    val Delete: ImageVector by lazy {
        vec("Delete") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 7f)
                moveTo(6f, 7f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 7f)
            }
        }
    }
}
