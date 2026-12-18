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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive 7-shape morphing loading indicator:
 * smoothly interpolates polar radii across 7 organic geometric silhouettes
 * (circle, soft-burst, 4-leaf clover, diamond, rounded-square, pentagon, pill/arch).
 */
@Composable
fun LumiMorphingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    reducedMotion: Boolean = false
) {
    val phase: Float
    val rotationDeg: Float
    if (reducedMotion) {
        phase = 0f
        rotationDeg = 0f
    } else {
        val transition = rememberInfiniteTransition(label = "m3e_morph_loader")
        val animatedPhase by transition.animateFloat(
            initialValue = 0f,
            targetValue = SHAPE_COUNT.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        val animatedRotation by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rotation"
        )
        phase = animatedPhase
        rotationDeg = animatedRotation
    }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val baseR = minOf(cx, cy) * 0.84f

        val idxA = phase.toInt() % SHAPE_COUNT
        val idxB = (idxA + 1) % SHAPE_COUNT
        val frac = phase - phase.toInt()
        val smoothT = frac * frac * (3f - 2f * frac)

        val samples = 60
        val path = Path()
        for (i in 0 until samples) {
            val theta = (2.0 * PI * i / samples).toFloat()
            val rA = polarRadiusForShape(idxA, theta)
            val rB = polarRadiusForShape(idxB, theta)
            val r = baseR * (rA + (rB - rA) * smoothT)
            val x = cx + r * cos(theta)
            val y = cy + r * sin(theta)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        rotate(degrees = rotationDeg, pivot = androidx.compose.ui.geometry.Offset(cx, cy)) {
            drawPath(path = path, color = color)
        }
    }
}

private const val SHAPE_COUNT = 7

private fun polarRadiusForShape(shapeIndex: Int, theta: Float): Float = when (shapeIndex) {
    0 -> 0.90f // Circle
    1 -> 0.78f + 0.16f * cos(6f * theta) // Soft burst
    2 -> 0.74f + 0.22f * cos(4f * theta) // 4-leaf clover
    3 -> 0.76f + 0.18f * cos(4f * (theta + (PI / 4f).toFloat())) // Rounded diamond
    4 -> 0.82f + 0.11f * cos(4f * theta) // Squircle
    5 -> 0.80f + 0.13f * cos(5f * theta) // Pentagon flower
    else -> 0.80f + 0.16f * cos(2f * theta) // Pill / oval
}
