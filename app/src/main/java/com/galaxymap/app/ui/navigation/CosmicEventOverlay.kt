package com.galaxymap.app.ui.navigation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.galaxymap.app.data.model.EventCategory
import com.galaxymap.app.domain.navigation.ActiveCosmicEvent
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.NebulaPink
import com.galaxymap.app.ui.theme.NebulaViolet
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.WarningOrange
import com.galaxymap.app.ui.theme.WarningRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CosmicEventOverlay(
    activeEvent: ActiveCosmicEvent?,
    modifier: Modifier = Modifier,
) {
    if (activeEvent == null) return
    val effect = activeEvent.event.visualEffect
    val severity = activeEvent.event.severity
    val accent = when (activeEvent.event.category) {
        EventCategory.NATURAL -> if (effect == "gamma" || effect == "radiation") WarningRed else NebulaViolet
        EventCategory.TRAFFIC -> WarningOrange
        EventCategory.COMEDY -> NebulaPink
    }
    val transition = rememberInfiniteTransition(label = "event-overlay")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "event-phase",
    )
    Canvas(modifier = modifier) {
        drawRect(color = Color.Black.copy(alpha = 0.04f + severity * 0.012f))
        when (effect) {
            "storm" -> drawStorm(accent, phase)
            "gamma" -> drawGamma(accent, phase)
            "blackhole" -> drawBlackhole(accent, phase)
            "asteroid" -> drawAsteroids(accent, phase)
            "traffic", "station", "construction", "customs" -> drawTraffic(accent, phase)
            "comedy" -> drawComedy(accent, phase)
            "flare" -> drawSolarFlare(accent, phase)
            "wormhole", "curvature" -> drawWormhole(accent, phase)
            "radiation" -> drawRadiation(accent, phase)
            else -> drawGeneric(accent, phase)
        }
        drawEdgeWarning(accent, phase, severity)
    }
}

private fun DrawScope.drawStorm(accent: Color, phase: Float) {
    val center = Offset(size.width * (0.64f + 0.05f * sin(phase * 2f * PI).toFloat()), size.height * 0.42f)
    repeat(5) { index ->
        val radius = size.maxDimension * (0.22f + index * 0.12f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.16f - index * 0.025f),
                    Color(0xFFFF4D6D).copy(alpha = 0.07f),
                    Color.Transparent,
                ),
                center = center + Offset(
                    cos(index * 1.7f + phase * 2f * PI).toFloat() * 30f,
                    sin(index * 1.7f + phase * 2f * PI).toFloat() * 24f,
                ),
                radius = radius,
            ),
            radius = radius,
            center = center + Offset(
                cos(index * 1.7f + phase * 2f * PI).toFloat() * 30f,
                sin(index * 1.7f + phase * 2f * PI).toFloat() * 24f,
            ),
        )
    }
    repeat(7) { index ->
        val start = Offset(size.width * 0.65f, size.height * 0.12f + index * 28f)
        val path = Path().apply {
            moveTo(start.x, start.y)
            lineTo(start.x - 24f, start.y + 32f)
            lineTo(start.x + 9f, start.y + 27f)
            lineTo(start.x - 19f, start.y + 64f)
        }
        drawPath(path, color = Color(0xFFD5C2FF).copy(alpha = 0.16f + 0.04f * sin(index + phase * 10f).toFloat()), style = Stroke(1f))
    }
}

private fun DrawScope.drawGamma(accent: Color, phase: Float) {
    rotate(degrees = 24f + phase * 8f, pivot = Offset(size.width * 0.7f, size.height * 0.2f)) {
        repeat(9) { index ->
            val width = 3f + index * 2.5f
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, WarningRed.copy(alpha = 0.12f), Color.White.copy(alpha = 0.16f), Color.Transparent),
                ),
                start = Offset(-size.width * 0.3f, size.height * 0.04f + index * 21f),
                end = Offset(size.width * 1.3f, size.height * 0.22f + index * 21f),
                strokeWidth = width,
            )
        }
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(WarningRed.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(size.width * 0.72f, size.height * 0.2f),
            radius = size.maxDimension * 0.5f,
        ),
        radius = size.maxDimension * 0.5f,
        center = Offset(size.width * 0.72f, size.height * 0.2f),
    )
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color.Transparent, accent.copy(alpha = 0.06f), Color.Transparent),
            startY = 0f,
            endY = size.height,
        ),
    )
}

private fun DrawScope.drawBlackhole(accent: Color, phase: Float) {
    val center = Offset(size.width * 0.82f, size.height * 0.3f)
    val radius = size.minDimension * 0.2f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.24f), Color.Transparent),
            center = center,
            radius = radius * 2.4f,
        ),
        radius = radius * 2.4f,
        center = center,
    )
    rotate(degrees = phase * 35f, pivot = center) {
        drawOval(
            brush = Brush.sweepGradient(
                listOf(
                    Color.Transparent,
                    WarningOrange.copy(alpha = 0.45f),
                    Color.White.copy(alpha = 0.55f),
                    NebulaViolet.copy(alpha = 0.35f),
                    Color.Transparent,
                ),
                center = center,
            ),
            topLeft = Offset(center.x - radius * 2f, center.y - radius * 0.42f),
            size = Size(radius * 4f, radius * 0.84f),
            style = Stroke(width = 6f),
        )
        drawOval(
            color = NebulaPink.copy(alpha = 0.22f),
            topLeft = Offset(center.x - radius * 2.5f, center.y - radius * 0.7f),
            size = Size(radius * 5f, radius * 1.4f),
            style = Stroke(width = 1.2f),
        )
    }
    drawCircle(Color.Black, radius, center)
    drawCircle(Color.White.copy(alpha = 0.2f), radius * 1.02f, center, style = Stroke(1.4f))
    drawArc(
        color = Color(0xFFFFDCA8).copy(alpha = 0.32f),
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 2.3f, center.y - radius * 1.2f),
        size = Size(radius * 4.6f, radius * 2.4f),
        style = Stroke(width = 1f),
    )
}

private fun DrawScope.drawAsteroids(accent: Color, phase: Float) {
    val random = Random(14)
    repeat(26) { index ->
        val startX = (random.nextFloat() * 1.5f - 0.25f) * size.width
        val y = random.nextFloat() * size.height
        val progress = (phase + random.nextFloat()) % 1f
        val x = startX + progress * size.width * 0.55f
        val length = 20f + random.nextFloat() * 60f
        drawLine(
            color = Color(0xFFD3B9A4).copy(alpha = 0.18f + random.nextFloat() * 0.22f),
            start = Offset(x, y),
            end = Offset(x + length, y + length * 0.22f),
            strokeWidth = 1.2f + index % 3,
            cap = StrokeCap.Round,
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.13f), Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.5f),
            radius = size.maxDimension * 0.5f,
        ),
        radius = size.maxDimension * 0.5f,
        center = Offset(size.width * 0.85f, size.height * 0.5f),
    )
}

private fun DrawScope.drawTraffic(accent: Color, phase: Float) {
    repeat(6) { lane ->
        val y = size.height * (0.25f + lane * 0.1f)
        repeat(8) { index ->
            val x = ((phase + index / 8f) % 1f) * size.width
            drawLine(
                color = accent.copy(alpha = 0.08f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 14f,
            )
            drawLine(
                color = accent.copy(alpha = 0.28f),
                start = Offset(x, y),
                end = Offset(x + 30f + index * 3f, y),
                strokeWidth = 2f,
                cap = StrokeCap.Round,
            )
        }
    }
    repeat(3) { index ->
        val x = size.width * (0.3f + index * 0.2f)
        val y = size.height * (0.42f + index * 0.05f)
        drawCircle(color = accent.copy(alpha = 0.06f), radius = 80f, center = Offset(x, y))
    }
}

private fun DrawScope.drawComedy(accent: Color, phase: Float) {
    val colors = listOf(Cyan, StellarGold, NebulaPink, WarningOrange, Color(0xFFB69CFF))
    val random = Random(88)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(NebulaPink.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(size.width * 0.7f, size.height * 0.18f),
            radius = size.maxDimension * 0.55f,
        ),
        radius = size.maxDimension * 0.55f,
        center = Offset(size.width * 0.7f, size.height * 0.18f),
    )
    repeat(64) { index ->
        val x = random.nextFloat() * size.width
        val baseY = random.nextFloat() * size.height
        val y = (baseY + phase * size.height * 0.42f + index * 17f) % size.height
        rotate(degrees = phase * 360f + index * 35f, pivot = Offset(x, y)) {
            drawRoundRect(
                color = colors[index % colors.size].copy(alpha = 0.36f),
                topLeft = Offset(x, y),
                size = Size(8f + index % 7, 3f + index % 4),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5f),
            )
        }
    }
    repeat(5) { index ->
        val x = size.width * (0.18f + index * 0.16f)
        val y = size.height * (0.25f + (index % 2) * 0.08f)
        drawCircle(
            color = colors[index % colors.size].copy(alpha = 0.06f),
            radius = 34f + index * 9f,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawSolarFlare(accent: Color, phase: Float) {
    val center = Offset(size.width * 0.9f, size.height * 0.08f)
    val radius = size.minDimension * 0.22f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF4C9).copy(alpha = 0.35f), StellarGold.copy(alpha = 0.2f), Color.Transparent),
            center = center,
            radius = radius * 3f,
        ),
        radius = radius * 3f,
        center = center,
    )
    repeat(12) { index ->
        val angle = 1.4f + index * 0.13f + phase * 0.05f
        drawLine(
            color = accent.copy(alpha = 0.16f),
            start = center + Offset(cos(angle) * radius, sin(angle) * radius),
            end = center + Offset(cos(angle) * radius * 3.5f, sin(angle) * radius * 3.5f),
            strokeWidth = 1.4f,
        )
    }
}

private fun DrawScope.drawWormhole(accent: Color, phase: Float) {
    val center = Offset(size.width * 0.5f, size.height * 0.4f)
    rotate(degrees = phase * 25f, pivot = center) {
        repeat(5) { index ->
            drawOval(
                color = accent.copy(alpha = 0.08f + index * 0.025f),
                topLeft = Offset(center.x - 200f + index * 26f, center.y - 95f + index * 12f),
                size = Size(400f - index * 52f, 190f - index * 24f),
                style = Stroke(width = 1.4f),
            )
        }
    }
    drawCircle(Color.Black.copy(alpha = 0.35f), size.minDimension * 0.1f, center)
    drawCircle(accent.copy(alpha = 0.2f), size.minDimension * 0.13f, center, style = Stroke(1f))
}

private fun DrawScope.drawRadiation(accent: Color, phase: Float) {
    val center = Offset(size.width * 0.1f, size.height * 0.46f)
    repeat(13) { index ->
        val radius = (size.minDimension * 0.08f) + index * size.minDimension * 0.045f
        drawCircle(
            color = WarningRed.copy(alpha = 0.07f + 0.02f * sin(phase * 2f * PI + index).toFloat()),
            radius = radius,
            center = center,
            style = Stroke(1f),
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.18f), Color.Transparent),
            center = center,
            radius = size.minDimension * 0.55f,
        ),
        radius = size.minDimension * 0.55f,
        center = center,
    )
}

private fun DrawScope.drawGeneric(accent: Color, phase: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.15f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.3f),
            radius = size.maxDimension * 0.6f,
        ),
        radius = size.maxDimension * 0.6f,
        center = Offset(size.width * 0.5f, size.height * 0.3f),
    )
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color.Transparent, Color.Black.copy(alpha = 0.3f + 0.04f * sin(phase * 2f * PI).toFloat())),
        ),
    )
}

private fun DrawScope.drawEdgeWarning(accent: Color, phase: Float, severity: Int) {
    val pulse = 0.35f + 0.25f * sin(phase * 2f * PI).toFloat()
    drawRect(
        brush = Brush.verticalGradient(
            listOf(accent.copy(alpha = 0.09f * severity * pulse), Color.Transparent),
        ),
        size = Size(size.width, size.height * 0.38f),
    )
    val thickness = 1.2f
    drawRect(
        color = accent.copy(alpha = 0.14f + 0.08f * pulse),
        topLeft = Offset.Zero,
        size = Size(size.width, thickness),
    )
    drawRect(
        color = accent.copy(alpha = 0.14f + 0.08f * pulse),
        topLeft = Offset(0f, size.height - thickness),
        size = Size(size.width, thickness),
    )
}
