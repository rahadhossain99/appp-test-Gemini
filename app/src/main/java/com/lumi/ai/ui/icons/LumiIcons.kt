package com.lumi.ai.ui.icons

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object LumiIcons {

    private fun strokedIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    val Menu: ImageVector by lazy {
        strokedIcon("Menu") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(16f, 12f)
                moveTo(4f, 17f); lineTo(20f, 17f)
            }
        }
    }

    val Add: ImageVector by lazy {
        strokedIcon("Add") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val Send: ImageVector by lazy {
        strokedIcon("Send") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3.5f, 20.5f)
                lineTo(21f, 12f)
                lineTo(3.5f, 3.5f)
                lineTo(3.5f, 10.2f)
                lineTo(14.5f, 12f)
                lineTo(3.5f, 13.8f)
                close()
            }
        }
    }

    val Stop: ImageVector by lazy {
        strokedIcon("Stop") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 6.5f)
                lineTo(17f, 6.5f)
                quadTo(17.5f, 6.5f, 17.5f, 7f)
                lineTo(17.5f, 17f)
                quadTo(17.5f, 17.5f, 17f, 17.5f)
                lineTo(7f, 17.5f)
                quadTo(6.5f, 17.5f, 6.5f, 17f)
                lineTo(6.5f, 7f)
                quadTo(6.5f, 6.5f, 7f, 6.5f)
                close()
            }
        }
    }

    val Copy: ImageVector by lazy {
        strokedIcon("Copy") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 9f)
                lineTo(18f, 9f)
                quadTo(20f, 9f, 20f, 11f)
                lineTo(20f, 19f)
                quadTo(20f, 21f, 18f, 21f)
                lineTo(11f, 21f)
                quadTo(9f, 21f, 9f, 19f)
                close()
                moveTo(15f, 9f)
                lineTo(15f, 5f)
                quadTo(15f, 3f, 13f, 3f)
                lineTo(6f, 3f)
                quadTo(4f, 3f, 4f, 5f)
                lineTo(4f, 13f)
                quadTo(4f, 15f, 6f, 15f)
                lineTo(9f, 15f)
            }
        }
    }

    val Check: ImageVector by lazy {
        strokedIcon("Check") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f)
                lineTo(9.8f, 17.2f)
                lineTo(19f, 7.5f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokedIcon("Refresh") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 12f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 17.6f, 6.3f)
                moveTo(20f, 4f)
                lineTo(20f, 8.5f)
                lineTo(15.5f, 8.5f)
            }
        }
    }

    val ThumbUp: ImageVector by lazy {
        strokedIcon("ThumbUp") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 10f); lineTo(7f, 20f)
                moveTo(3f, 11f); lineTo(3f, 19f)
                quadTo(3f, 20f, 4f, 20f)
                lineTo(16.5f, 20f)
                quadTo(18.5f, 20f, 19f, 18f)
                lineTo(20.5f, 12f)
                quadTo(20.8f, 10f, 18.8f, 10f)
                lineTo(13.5f, 10f)
                lineTo(14.5f, 5.5f)
                quadTo(14.7f, 3.5f, 12.8f, 3.5f)
                lineTo(12f, 3.5f)
                lineTo(7f, 10f)
                lineTo(4f, 10f)
                quadTo(3f, 10f, 3f, 11f)
                close()
            }
        }
    }

    val ThumbDown: ImageVector by lazy {
        strokedIcon("ThumbDown") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17f, 14f); lineTo(17f, 4f)
                moveTo(21f, 13f); lineTo(21f, 5f)
                quadTo(21f, 4f, 20f, 4f)
                lineTo(7.5f, 4f)
                quadTo(5.5f, 4f, 5f, 6f)
                lineTo(3.5f, 12f)
                quadTo(3.2f, 14f, 5.2f, 14f)
                lineTo(10.5f, 14f)
                lineTo(9.5f, 18.5f)
                quadTo(9.3f, 20.5f, 11.2f, 20.5f)
                lineTo(12f, 20.5f)
                lineTo(17f, 14f)
                lineTo(20f, 14f)
                quadTo(21f, 14f, 21f, 13f)
                close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        strokedIcon("Settings") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 8.8f)
                arcTo(3.2f, 3.2f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 15.2f)
                arcTo(3.2f, 3.2f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 8.8f)
                moveTo(12f, 2.8f); lineTo(12f, 5f)
                moveTo(12f, 19f); lineTo(12f, 21.2f)
                moveTo(2.8f, 12f); lineTo(5f, 12f)
                moveTo(19f, 12f); lineTo(21.2f, 12f)
                moveTo(5.5f, 5.5f); lineTo(7.1f, 7.1f)
                moveTo(16.9f, 16.9f); lineTo(18.5f, 18.5f)
                moveTo(18.5f, 5.5f); lineTo(16.9f, 7.1f)
                moveTo(7.1f, 16.9f); lineTo(5.5f, 18.5f)
            }
        }
    }

    val ArrowDown: ImageVector by lazy {
        strokedIcon("ArrowDown") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(6.5f, 13.5f); lineTo(12f, 19f); lineTo(17.5f, 13.5f)
            }
        }
    }

    val Close: ImageVector by lazy {
        strokedIcon("Close") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val Delete: ImageVector by lazy {
        strokedIcon("Delete") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(15f, 7f)
                moveTo(6.5f, 7f); lineTo(7.5f, 20f); lineTo(16.5f, 20f); lineTo(17.5f, 7f)
                moveTo(10.5f, 11f); lineTo(10.5f, 16.5f)
                moveTo(13.5f, 11f); lineTo(13.5f, 16.5f)
            }
        }
    }

    val ChatBubble: ImageVector by lazy {
        strokedIcon("ChatBubble") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 5f); lineTo(19f, 5f)
                quadTo(21f, 5f, 21f, 7f)
                lineTo(21f, 15f)
                quadTo(21f, 17f, 19f, 17f)
                lineTo(9f, 17f)
                lineTo(4f, 20f)
                lineTo(4f, 7f)
                quadTo(4f, 5f, 5f, 5f)
                close()
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        strokedIcon("Sparkle") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2.5f)
                curveTo(12.9f, 8.2f, 15.8f, 11.1f, 21.5f, 12f)
                curveTo(15.8f, 12.9f, 12.9f, 15.8f, 12f, 21.5f)
                curveTo(11.1f, 15.8f, 8.2f, 12.9f, 2.5f, 12f)
                curveTo(8.2f, 11.1f, 11.1f, 8.2f, 12f, 2.5f)
                close()
            }
        }
    }

    val Code: ImageVector by lazy {
        strokedIcon("Code") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.5f, 7f); lineTo(3.5f, 12f); lineTo(8.5f, 17f)
                moveTo(15.5f, 7f); lineTo(20.5f, 12f); lineTo(15.5f, 17f)
                moveTo(13.5f, 5.5f); lineTo(10.5f, 18.5f)
            }
        }
    }

    val Lightbulb: ImageVector by lazy {
        strokedIcon("Lightbulb") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 18f); lineTo(15f, 18f)
                moveTo(10f, 21f); lineTo(14f, 21f)
                moveTo(8.5f, 14.5f)
                curveTo(6.5f, 13f, 6f, 10.2f, 7.3f, 7.8f)
                curveTo(8.4f, 5.8f, 10.2f, 4.8f, 12f, 4.8f)
                curveTo(13.8f, 4.8f, 15.6f, 5.8f, 16.7f, 7.8f)
                curveTo(18f, 10.2f, 17.5f, 13f, 15.5f, 14.5f)
                lineTo(15f, 16f); lineTo(9f, 16f); close()
            }
        }
    }

    val Edit: ImageVector by lazy {
        strokedIcon("Edit") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 20f); lineTo(8.2f, 19.2f); lineTo(19f, 8.4f)
                lineTo(15.6f, 5f); lineTo(4.8f, 15.8f); close()
                moveTo(13.8f, 6.8f); lineTo(17.2f, 10.2f)
            }
        }
    }

    val Eye: ImageVector by lazy {
        strokedIcon("Eye") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.5f, 12f)
                curveTo(5.2f, 7.2f, 8.6f, 5.5f, 12f, 5.5f)
                curveTo(15.4f, 5.5f, 18.8f, 7.2f, 21.5f, 12f)
                curveTo(18.8f, 16.8f, 15.4f, 18.5f, 12f, 18.5f)
                curveTo(8.6f, 18.5f, 5.2f, 16.8f, 2.5f, 12f)
                close()
                moveTo(12f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 14.5f)
                arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 9.5f)
            }
        }
    }

    val EyeOff: ImageVector by lazy {
        strokedIcon("EyeOff") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 3f); lineTo(21f, 21f)
                moveTo(10.5f, 6f)
                curveTo(11f, 5.8f, 11.5f, 5.7f, 12f, 5.7f)
                curveTo(15.5f, 5.7f, 18.8f, 7.5f, 21.5f, 12f)
                curveTo(20.6f, 13.6f, 19.6f, 14.9f, 18.4f, 15.8f)
                moveTo(6f, 8.2f)
                curveTo(4.7f, 9.2f, 3.5f, 10.5f, 2.5f, 12f)
                curveTo(5.2f, 16.5f, 8.5f, 18.3f, 12f, 18.3f)
                curveTo(13.2f, 18.3f, 14.4f, 18f, 15.5f, 17.5f)
            }
        }
    }
}

@Composable
fun LumiSparkleBadge(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
    secondaryTint: Color = MaterialTheme.colorScheme.tertiary,
    reducedMotion: Boolean = false
) {
    val scale: Float
    val rotation: Float
    if (reducedMotion) {
        scale = 1f
        rotation = 0f
    } else {
        val transition = rememberInfiniteTransition(label = "lumi_sparkle")
        val animatedScale by transition.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )
        val animatedRotation by transition.animateFloat(
            initialValue = -6f,
            targetValue = 6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "rotation"
        )
        scale = animatedScale
        rotation = animatedRotation
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        withTransform({
            scale(scale, scale, pivot = Offset(cx, cy))
            rotate(rotation, pivot = Offset(cx, cy))
        }) {
            val mainStar = Path().apply {
                moveTo(cx, h * 0.08f)
                cubicTo(cx + w * 0.06f, h * 0.36f, w * 0.64f, cy - h * 0.06f, w * 0.90f, cy)
                cubicTo(w * 0.64f, cy + h * 0.06f, cx + w * 0.06f, h * 0.64f, cx, h * 0.92f)
                cubicTo(cx - w * 0.06f, h * 0.64f, w * 0.36f, cy + h * 0.06f, w * 0.10f, cy)
                cubicTo(w * 0.36f, cy - h * 0.06f, cx - w * 0.06f, h * 0.36f, cx, h * 0.08f)
                close()
            }
            drawPath(mainStar, color = tint)

            val scx = w * 0.78f
            val scy = h * 0.22f
            val sr = w * 0.14f
            val accentStar = Path().apply {
                moveTo(scx, scy - sr)
                cubicTo(scx + sr * 0.2f, scy - sr * 0.2f, scx + sr * 0.2f, scy - sr * 0.2f, scx + sr, scy)
                cubicTo(scx + sr * 0.2f, scy + sr * 0.2f, scx + sr * 0.2f, scy + sr * 0.2f, scx, scy + sr)
                cubicTo(scx - sr * 0.2f, scy + sr * 0.2f, scx - sr * 0.2f, scy + sr * 0.2f, scx - sr, scy)
                cubicTo(scx - sr * 0.2f, scy - sr * 0.2f, scx - sr * 0.2f, scy - sr * 0.2f, scx, scy - sr)
                close()
            }
            drawPath(accentStar, color = secondaryTint)
        }
    }
}
