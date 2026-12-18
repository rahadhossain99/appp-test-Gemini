package com.lumi.ai.ui.components

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * M3E-inspired 7-shape morphing indicator:
 * smoothly interpolates polar radii between 7 expressive silhouettes
 * (Circle, Soft Square, Clover, 5-Petal, Hexagon, Starburst, Scallop).
 */
@Composable
fun LumiMorphingLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    reduceMotion: Boolean = false
) {
    val phase: Float
    val rotation: Float

    if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "m3e_morph")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 7f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "morph_phase"
        )
        val r by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "morph_rotation"
        )
        phase = p
        rotation = r
    } else {
        phase = 0f
        rotation = 0f
    }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val baseRadius = minOf(cx, cy) * 0.78f

        val shapeA = phase.toInt() % 7
        val shapeB = (shapeA + 1) % 7
        val t = phase - phase.toInt()
        val smoothT = t * t * (3f - 2f * t)

        val steps = 64
        val path = Path()

        for (i in 0..steps) {
            val theta = (i.toDouble() / steps) * 2.0 * PI
            val rA = shapeRadius(shapeA, theta)
            val rB = shapeRadius(shapeB, theta)
            val r = baseRadius * (rA + (rB - rA) * smoothT)
            val x = cx + (r * cos(theta)).toFloat()
            val y = cy + (r * sin(theta)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        rotate(degrees = rotation, pivot = Offset(cx, cy)) {
            drawPath(path = path, color = color)
        }
    }
}

private fun shapeRadius(shapeIndex: Int, theta: Double): Float {
    return when (shapeIndex) {
        0 -> 0.92f
        1 -> (0.86 + 0.12 * cos(4.0 * theta)).toFloat()
        2 -> (0.78 + 0.22 * cos(4.0 * theta + PI)).toFloat()
        3 -> (0.82 + 0.18 * cos(5.0 * theta)).toFloat()
        4 -> (0.88 + 0.10 * cos(6.0 * theta)).toFloat()
        5 -> (0.76 + 0.24 * cos(7.0 * theta)).toFloat()
        else -> (0.84 + 0.14 * cos(8.0 * theta)).toFloat()
    }
}
