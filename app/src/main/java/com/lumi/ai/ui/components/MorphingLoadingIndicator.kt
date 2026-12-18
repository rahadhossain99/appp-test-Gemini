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

@Composable
fun MorphingLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val transition = rememberInfiniteTransition(label = "lumiMorph")
    val shapePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7 * 650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shapePhase"
    )
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4666, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val harmonics = listOf(
        Pair(8, 0.18f),
        Pair(4, 0.24f),
        Pair(6, 0.16f),
        Pair(2, 0.20f),
        Pair(4, 0.14f),
        Pair(3, 0.19f),
        Pair(5, 0.15f)
    )

    Canvas(modifier = modifier.size(size)) {
        val idxA = shapePhase.toInt() % harmonics.size
        val idxB = (idxA + 1) % harmonics.size
        val rawT = shapePhase - shapePhase.toInt()
        val t = rawT * rawT * (3f - 2f * rawT)

        val (freqA, ampA) = harmonics[idxA]
        val (freqB, ampB) = harmonics[idxB]

        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val baseRadius = this.size.minDimension * 0.36f
        val path = Path()
        val steps = 64

        for (i in 0..steps) {
            val angle = (i.toFloat() / steps) * (2f * PI.toFloat())
            val rA = 1f + ampA * cos(freqA * angle)
            val rB = 1f + ampB * cos(freqB * angle)
            val r = baseRadius * (rA + (rB - rA) * t)
            val x = center.x + r * cos(angle)
            val y = center.y + r * sin(angle)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        rotate(degrees = rotation, pivot = center) {
            drawPath(path = path, color = color)
        }
    }
}
