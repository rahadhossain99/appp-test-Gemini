package com.lumi.ai.ui.icons

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object LumiIcons {

    val Menu: ImageVector by lazy {
        ImageVector.Builder("Menu", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(16f, 12f)
                moveTo(4f, 17f); lineTo(20f, 17f)
            }
        }.build()
    }

    val NewChat: ImageVector by lazy {
        ImageVector.Builder("NewChat", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }.build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder("Settings", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 15.2f)
                arcTo(3.2f, 3.2f, 0f, true, true, 12f, 8.8f)
                arcTo(3.2f, 3.2f, 0f, true, true, 12f, 15.2f)
                close()
                moveTo(19.4f, 15f)
                lineTo(20.9f, 16.2f); lineTo(19.4f, 18.8f); lineTo(17.5f, 18.1f)
                lineTo(15.9f, 19.1f); lineTo(15.5f, 21f); lineTo(12.5f, 21f)
                lineTo(12.1f, 19.1f); lineTo(10.5f, 18.1f); lineTo(8.6f, 18.8f)
                lineTo(7.1f, 16.2f); lineTo(8.6f, 15f); lineTo(8.6f, 13f)
                lineTo(7.1f, 11.8f); lineTo(8.6f, 9.2f); lineTo(10.5f, 9.9f)
                lineTo(12.1f, 8.9f); lineTo(12.5f, 7f); lineTo(15.5f, 7f)
                lineTo(15.9f, 8.9f); lineTo(17.5f, 9.9f); lineTo(19.4f, 9.2f)
                lineTo(20.9f, 11.8f); lineTo(19.4f, 13f); close()
            }
        }.build()
    }

    val Send: ImageVector by lazy {
        ImageVector.Builder("Send", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(4.2f, 19.8f)
                lineTo(20.8f, 12f)
                lineTo(4.2f, 4.2f)
                lineTo(6.8f, 10.7f)
                lineTo(14.5f, 12f)
                lineTo(6.8f, 13.3f)
                close()
            }
        }.build()
    }

    val Stop: ImageVector by lazy {
        ImageVector.Builder("Stop", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 7f); lineTo(17f, 7f)
                lineTo(17f, 17f); lineTo(7f, 17f); close()
            }
        }.build()
    }

    val Copy: ImageVector by lazy {
        ImageVector.Builder("Copy", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 9f); lineTo(19f, 9f); lineTo(19f, 20f); lineTo(9f, 20f); close()
                moveTo(15f, 9f); lineTo(15f, 5f); lineTo(5f, 5f); lineTo(5f, 16f); lineTo(9f, 16f)
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f); lineTo(9.8f, 17.2f); lineTo(19f, 7.2f)
            }
        }.build()
    }

    val Refresh: ImageVector by lazy {
        ImageVector.Builder("Refresh", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                arcTo(7f, 7f, 0f, true, true, 16.9f, 7.1f)
                moveTo(19f, 4.5f); lineTo(19f, 9f); lineTo(14.5f, 9f)
            }
        }.build()
    }

    val ThumbUp: ImageVector by lazy {
        ImageVector.Builder("ThumbUp", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 11f); lineTo(7f, 20f); lineTo(4f, 20f); lineTo(4f, 11f); close()
                moveTo(7f, 11f); lineTo(11f, 4.5f); lineTo(12.6f, 5.1f)
                lineTo(12f, 10f); lineTo(19f, 10f); lineTo(20f, 12.2f)
                lineTo(18.6f, 19.2f); lineTo(17.4f, 20f); lineTo(7f, 20f)
            }
        }.build()
    }

    val ThumbDown: ImageVector by lazy {
        ImageVector.Builder("ThumbDown", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 13f); lineTo(7f, 4f); lineTo(4f, 4f); lineTo(4f, 13f); close()
                moveTo(7f, 13f); lineTo(11f, 19.5f); lineTo(12.6f, 18.9f)
                lineTo(12f, 14f); lineTo(19f, 14f); lineTo(20f, 11.8f)
                lineTo(18.6f, 4.8f); lineTo(17.4f, 4f); lineTo(7f, 4f)
            }
        }.build()
    }

    val Delete: ImageVector by lazy {
        ImageVector.Builder("Delete", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(15f, 7f)
                moveTo(6.5f, 7f); lineTo(7.5f, 20f); lineTo(16.5f, 20f); lineTo(17.5f, 7f)
            }
        }.build()
    }

    val ArrowDown: ImageVector by lazy {
        ImageVector.Builder("ArrowDown", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(6f, 13f); lineTo(12f, 19f); lineTo(18f, 13f)
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder("Close", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }.build()
    }

    val ChatBubble: ImageVector by lazy {
        ImageVector.Builder("ChatBubble", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 6f); lineTo(19f, 6f); lineTo(19f, 16f)
                lineTo(10f, 16f); lineTo(5f, 20f); close()
            }
        }.build()
    }
}

@Composable
fun LumiSparkleIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    animated: Boolean = true,
    reduceMotion: Boolean = false
) {
    val shouldAnimate = animated && !reduceMotion
    val pulseScale: Float
    val rotation: Float

    if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "lumi_sparkle")
        val s by transition.animateFloat(
            initialValue = 0.9f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sparkle_scale"
        )
        val r by transition.animateFloat(
            initialValue = -6f,
            targetValue = 6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sparkle_rotate"
        )
        pulseScale = s
        rotation = r
    } else {
        pulseScale = 1f
        rotation = 0f
    }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = (minOf(cx, cy) * 0.92f) * pulseScale
        val inner = radius * 0.22f

        rotate(degrees = rotation, pivot = Offset(cx, cy)) {
            val path = Path().apply {
                moveTo(cx, cy - radius)
                quadraticTo(cx + inner * 0.7f, cy - inner * 0.7f, cx + radius, cy)
                quadraticTo(cx + inner * 0.7f, cy + inner * 0.7f, cx, cy + radius)
                quadraticTo(cx - inner * 0.7f, cy + inner * 0.7f, cx - radius, cy)
                quadraticTo(cx - inner * 0.7f, cy - inner * 0.7f, cx, cy - radius)
                close()
            }
            drawPath(path = path, color = tint)
        }
    }
}
