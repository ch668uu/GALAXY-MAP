package com.galaxymap.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.NebulaViolet
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class BackgroundStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val phase: Float,
    val warm: Boolean,
)

@Composable
fun StarfieldBackground(
    modifier: Modifier = Modifier,
    showNebula: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val stars = remember {
        val random = Random(20260712)
        List(150) {
            BackgroundStar(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = random.nextFloat() * 1.3f + 0.25f,
                alpha = random.nextFloat() * 0.62f + 0.2f,
                phase = random.nextFloat() * 6.28f,
                warm = random.nextFloat() > 0.78f,
            )
        }
    }
    val dust = remember {
        val random = Random(771)
        List(70) {
            Offset(random.nextFloat(), random.nextFloat())
        }
    }
    val transition = rememberInfiniteTransition(label = "deep-space")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "star-twinkle",
    )

    Box(modifier = modifier.background(DeepSpace)) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF030713),
                        Color(0xFF071222),
                        Color(0xFF02040A),
                    ),
                ),
                size = size,
            )
            if (showNebula) {
                drawNebulaBackdrop(size.width, size.height, time)
            }
            stars.forEachIndexed { index, star ->
                val pulse = 0.68f + 0.32f * sin((time * 2.2 * PI + star.phase).toFloat())
                val alpha = (star.alpha * pulse).coerceIn(0.05f, 0.9f)
                val color = if (star.warm) {
                    Color(0xFFFFE6B3).copy(alpha = alpha)
                } else {
                    Color(0xFFD7F6FF).copy(alpha = alpha)
                }
                drawCircle(
                    color = color,
                    radius = star.radius,
                    center = Offset(star.x * size.width, star.y * size.height),
                )
                if (index % 37 == 0) {
                    drawStarFlare(
                        center = Offset(star.x * size.width, star.y * size.height),
                        radius = 7f,
                        color = color.copy(alpha = alpha * 0.55f),
                    )
                }
            }
            dust.forEachIndexed { index, offset ->
                drawCircle(
                    color = Color(0xFF83A7C4).copy(alpha = 0.05f + (index % 5) * 0.008f),
                    radius = 1.1f,
                    center = Offset(offset.x * size.width, offset.y * size.height),
                )
            }
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.46f)),
                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                    radius = size.maxDimension * 0.8f,
                ),
                size = size,
            )
        }
        content()
    }
}

private fun DrawScope.drawNebulaBackdrop(width: Float, height: Float, time: Float) {
    val driftX = sin(time * 2f * PI).toFloat() * width * 0.025f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                NebulaViolet.copy(alpha = 0.16f),
                Color(0xFF234C8F).copy(alpha = 0.07f),
                Color.Transparent,
            ),
            center = Offset(width * 0.82f + driftX, height * 0.16f),
            radius = width * 0.65f,
        ),
        radius = width * 0.65f,
        center = Offset(width * 0.82f + driftX, height * 0.16f),
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF00C2FF).copy(alpha = 0.09f),
                Color.Transparent,
            ),
            center = Offset(width * 0.12f, height * 0.76f),
            radius = width * 0.55f,
        ),
        topLeft = Offset(-width * 0.32f, height * 0.5f),
        size = Size(width * 0.9f, height * 0.6f),
    )
}

fun DrawScope.drawStarFlare(
    center: Offset,
    radius: Float,
    color: Color,
) {
    drawLine(color, center - Offset(radius, 0f), center + Offset(radius, 0f), strokeWidth = 0.8f)
    drawLine(color, center - Offset(0f, radius), center + Offset(0f, radius), strokeWidth = 0.8f)
    drawCircle(color.copy(alpha = color.alpha * 0.35f), radius * 0.6f, center)
}
