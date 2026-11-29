package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrightCyanAccent
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepPlumAccent
import kotlin.math.sin

@Composable
fun SiriFluidVisualizer(
    state: CoachVisualizerState,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "fluid_visualizer")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318530718f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = when (state) {
                CoachVisualizerState.IDLE -> 3500
                CoachVisualizerState.THINKING -> 1800
                CoachVisualizerState.GENERATING -> 1200
                CoachVisualizerState.ERROR -> 4000
            }, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_anim"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val colors = when (state) {
        CoachVisualizerState.IDLE -> listOf(primaryColor, BrightCyanAccent, DeepPlumAccent)
        CoachVisualizerState.THINKING -> listOf(BrightCyanAccent, DeepPlumAccent, primaryColor)
        CoachVisualizerState.GENERATING -> listOf(primaryColor, BrightCyanAccent, Color.White)
        CoachVisualizerState.ERROR -> listOf(DangerRed, Color(0xFFFB7185), DangerRed)
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val width = this.size.width
            val height = this.size.height
            val centerY = height / 2f

            // Central ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors[0].copy(alpha = if (state == CoachVisualizerState.GENERATING) 0.35f else 0.2f),
                        Color.Transparent
                    ),
                    center = Offset(width / 2f, centerY),
                    radius = (width / 2f) * pulseScale
                )
            )

            // Dynamic sine wave curves
            val waveCount = 3
            for (i in 0 until waveCount) {
                val path = Path()
                val wavePhase = phase + (i * 1.57f)
                val amplitude = (height * 0.18f) * (if (state == CoachVisualizerState.IDLE) 0.5f else 1f)
                val frequency = 2f + i

                path.moveTo(0f, centerY)
                var x = 0f
                val step = 4f
                while (x <= width) {
                    val normalizedX = x / width
                    // Windowing envelope to taper edges at start and end
                    val envelope = sin(normalizedX * Math.PI).toFloat()
                    val y = centerY + sin(normalizedX * frequency * Math.PI * 2 + wavePhase).toFloat() * amplitude * envelope
                    path.lineTo(x, y)
                    x += step
                }

                val strokeBrush = Brush.horizontalGradient(
                    colors = listOf(
                        colors[i % colors.size].copy(alpha = 0.3f),
                        colors[(i + 1) % colors.size],
                        colors[(i + 2) % colors.size].copy(alpha = 0.3f)
                    )
                )

                drawPath(
                    path = path,
                    brush = strokeBrush,
                    style = Stroke(
                        width = (3.5f - (i * 0.5f)).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
            }
        }
    }
}
