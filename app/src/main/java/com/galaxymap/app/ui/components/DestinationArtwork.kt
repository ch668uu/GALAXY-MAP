package com.galaxymap.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.NebulaPink
import com.galaxymap.app.ui.theme.StellarGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private data class ArtStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val flare: Boolean,
)

private data class CloudBlob(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val reverse: Boolean,
)

@Composable
fun DestinationArtwork(
    destination: Destination,
    modifier: Modifier = Modifier,
    animate: Boolean = false,
) {
    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "art-${destination.id}")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(32000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "art-phase",
        )
        animated
    } else {
        (destination.id.hashCode() and 0xFF) / 255f * 0.3f
    }

    val stars = remember(destination.id) {
        val random = Random(destination.id.hashCode())
        List(64) {
            ArtStar(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = random.nextFloat() * 1.7f + 0.35f,
                alpha = random.nextFloat() * 0.65f + 0.15f,
                flare = random.nextFloat() > 0.9f,
            )
        }
    }
    val clouds = remember(destination.id) {
        val random = Random(destination.id.hashCode() * 31 + 7)
        List(18) {
            CloudBlob(
                x = 0.2f + random.nextFloat() * 0.6f,
                y = 0.22f + random.nextFloat() * 0.56f,
                radius = random.nextFloat() * 0.28f + 0.08f,
                alpha = random.nextFloat() * 0.2f + 0.06f,
                reverse = random.nextBoolean(),
            )
        }
    }

    val accentStart = parseColor(destination.accentStart)
    val accentEnd = parseColor(destination.accentEnd)
    val visual = destination.visual

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val shortest = size.minDimension
        val center = Offset(width * 0.54f, height * 0.48f)
        drawBackground(accentStart, accentEnd, stars, phase)
        when (visual) {
            "galaxy" -> drawGalaxy(center, shortest, accentStart, accentEnd, phase)
            "supercluster" -> drawSupercluster(center, shortest, accentStart, accentEnd, stars, phase)
            "nebula" -> drawNebula(center, shortest, accentStart, accentEnd, clouds, phase)
            "star" -> drawStar(center, shortest, accentStart, accentEnd, phase)
            "earth" -> drawEarth(center, shortest, phase)
            "mars" -> drawMars(center, shortest, phase)
            "gasgiant" -> drawGasGiant(center, shortest, phase, accentStart, accentEnd)
            "titan" -> drawTitan(center, shortest, phase)
            "moon" -> drawMoon(center, shortest, phase)
            "exoplanet" -> drawExoplanet(center, shortest, accentStart, accentEnd, phase)
            "blackhole" -> drawBlackHole(center, shortest, accentStart, accentEnd, phase)
            "system" -> drawStarSystem(center, shortest, accentStart, accentEnd, phase)
            "station" -> drawStation(center, shortest, accentStart, accentEnd, phase)
            "trade" -> drawStation(center, shortest, accentStart, accentEnd, phase, trade = true)
            "tourist" -> drawTouristRing(center, shortest, accentStart, accentEnd, phase)
            "dyson" -> drawDyson(center, shortest, accentStart, accentEnd, phase)
            "relic" -> drawRelic(center, shortest, accentStart, accentEnd, phase)
            "danger" -> drawDangerRift(center, shortest, accentStart, accentEnd, phase)
            else -> drawOrb(center, shortest * 0.32f, accentStart, accentEnd, phase)
        }
        drawVignette()
    }
}

private fun DrawScope.drawBackground(
    accentStart: Color,
    accentEnd: Color,
    stars: List<ArtStar>,
    phase: Float,
) {
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                DeepSpace,
                accentEnd.copy(alpha = 0.16f).compositeOver(Color(0xFF040914)),
                Color(0xFF02040A),
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
        ),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentEnd.copy(alpha = 0.2f), Color.Transparent),
            center = Offset(size.width * 0.72f, size.height * 0.2f),
            radius = size.maxDimension * 0.75f,
        ),
        radius = size.maxDimension * 0.75f,
        center = Offset(size.width * 0.72f, size.height * 0.2f),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentStart.copy(alpha = 0.1f), Color.Transparent),
            center = Offset(size.width * 0.18f, size.height * 0.78f),
            radius = size.maxDimension * 0.6f,
        ),
        radius = size.maxDimension * 0.6f,
        center = Offset(size.width * 0.18f, size.height * 0.78f),
    )
    stars.forEachIndexed { index, star ->
        val pulse = 0.65f + 0.35f * sin((phase * 2f * PI + index).toFloat())
        val color = if (index % 5 == 0) {
            StellarGold.copy(alpha = (star.alpha * pulse).coerceIn(0.04f, 0.85f))
        } else {
            Color.White.copy(alpha = (star.alpha * pulse).coerceIn(0.04f, 0.75f))
        }
        val point = Offset(star.x * size.width, star.y * size.height)
        drawCircle(color, star.radius, point)
        if (star.flare) {
            drawLine(color.copy(alpha = 0.35f), point - Offset(5f, 0f), point + Offset(5f, 0f))
            drawLine(color.copy(alpha = 0.35f), point - Offset(0f, 5f), point + Offset(0f, 5f))
        }
    }
}

private fun DrawScope.drawGalaxy(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
) {
    val radius = shortest * 0.46f
    val tilt = 0.52f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accentStart.copy(alpha = 0.46f),
                accentEnd.copy(alpha = 0.17f),
                Color.Transparent,
            ),
            center = center,
            radius = radius * 1.45f,
        ),
        radius = radius * 1.45f,
        center = center,
    )
    rotate(degrees = -17f, pivot = center) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentEnd.copy(alpha = 0.13f),
                    accentStart.copy(alpha = 0.07f),
                    Color.Transparent,
                ),
                center = center,
                radius = radius,
            ),
            topLeft = Offset(center.x - radius * 1.15f, center.y - radius * tilt * 1.15f),
            size = Size(radius * 2.3f, radius * tilt * 2.3f),
        )
        for (arm in 0 until 2) {
            val armPath = Path()
            for (i in 0..68) {
                val t = i / 68f
                val theta = arm * PI.toFloat() + t * 4.9f * PI.toFloat() + phase * PI.toFloat() * 0.12f
                val r = radius * (0.05f + t * 0.96f)
                val x = center.x + cos(theta) * r
                val y = center.y + sin(theta) * r * tilt
                if (i == 0) armPath.moveTo(x, y) else armPath.lineTo(x, y)
                val starRadius = shortest * (0.0034f + (1f - t) * 0.0062f)
                val color = when {
                    i < 10 -> StellarGold.copy(alpha = 0.8f)
                    i % 11 == 0 -> Color(0xFFFF9EC8).copy(alpha = 0.56f)
                    i % 3 == 0 -> accentStart.copy(alpha = 0.82f - t * 0.4f)
                    else -> Color.White.copy(alpha = 0.48f - t * 0.25f)
                }
                drawCircle(color, starRadius, Offset(x, y))
            }
            drawPath(
                path = armPath,
                color = accentStart.copy(alpha = 0.13f),
                style = Stroke(width = shortest * 0.035f, cap = StrokeCap.Round),
            )
            drawPath(
                path = armPath,
                color = Color.White.copy(alpha = 0.08f),
                style = Stroke(width = shortest * 0.008f, cap = StrokeCap.Round),
            )
        }
        repeat(3) { index ->
            val theta = 0.8f + index * 2.2f + phase * PI.toFloat() * 0.1f
            val r = radius * (0.42f + index * 0.18f)
            val point = Offset(center.x + cos(theta) * r, center.y + sin(theta) * r * tilt)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, accentStart.copy(alpha = 0.55f), Color.Transparent),
                    center = point,
                    radius = shortest * 0.035f,
                ),
                radius = shortest * 0.035f,
                center = point,
            )
            drawLine(
                color = Color.White.copy(alpha = 0.34f),
                start = point - Offset(shortest * 0.02f, 0f),
                end = point + Offset(shortest * 0.02f, 0f),
                strokeWidth = 0.8f,
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFFFFEDBD),
                    StellarGold,
                    accentStart.copy(alpha = 0.28f),
                    Color.Transparent,
                ),
                center = center,
                radius = radius * 0.26f,
            ),
            radius = radius * 0.26f,
            center = center,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = radius * 0.045f,
            center = center,
        )
        drawCircle(
            color = accentStart.copy(alpha = 0.17f),
            radius = radius * 0.8f,
            center = center,
            style = Stroke(width = 1.4f),
        )
        drawCircle(
            color = accentEnd.copy(alpha = 0.1f),
            radius = radius * 1.02f,
            center = center,
            style = Stroke(width = 0.9f),
        )
    }
}

private fun DrawScope.drawSupercluster(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    stars: List<ArtStar>,
    phase: Float,
) {
    val radius = shortest * 0.4f
    val nodes = stars.take(32)
    nodes.forEachIndexed { index, star ->
        val angle = (star.x * 2f * PI).toFloat()
        val distance = radius * (0.12f + star.y * 0.82f)
        val point = Offset(center.x + cos(angle) * distance, center.y + sin(angle) * distance * 0.7f)
        if (index > 0) {
            val previous = nodes[index - 1]
            val previousAngle = (previous.x * 2f * PI).toFloat()
            val previousDistance = radius * (0.12f + previous.y * 0.82f)
            val previousPoint = Offset(
                center.x + cos(previousAngle) * previousDistance,
                center.y + sin(previousAngle) * previousDistance * 0.7f,
            )
            drawLine(
                brush = Brush.linearGradient(
                    listOf(accentStart.copy(alpha = 0.22f), accentEnd.copy(alpha = 0.12f)),
                ),
                start = previousPoint,
                end = point,
                strokeWidth = 1f,
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White, accentStart.copy(alpha = 0.55f), Color.Transparent),
                center = point,
                radius = 10f + index % 4 * 3f,
            ),
            radius = 10f + index % 4 * 3f,
            center = point,
        )
        drawCircle(accentEnd.copy(alpha = 0.25f), 2f + index % 3, point)
    }
    drawCircle(
        color = accentStart.copy(alpha = 0.18f + 0.04f * sin(phase * 2f * PI).toFloat()),
        radius = radius * 0.72f,
        center = center,
        style = Stroke(width = 1f),
    )
}

private fun DrawScope.drawNebula(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    clouds: List<CloudBlob>,
    phase: Float,
) {
    val radius = shortest * 0.38f
    clouds.forEachIndexed { index, cloud ->
        val drift = sin((phase * 2f * PI + index * 0.4f).toFloat()) * 5f
        val point = Offset(
            center.x + (cloud.x - 0.5f) * radius * 1.8f + drift,
            center.y + (cloud.y - 0.5f) * radius * 1.2f - drift * 0.5f,
        )
        val cloudRadius = radius * cloud.radius * 2f
        val color = if (cloud.reverse) accentEnd else accentStart
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = cloud.alpha),
                    color.copy(alpha = cloud.alpha * 0.35f),
                    Color.Transparent,
                ),
                center = point,
                radius = cloudRadius,
            ),
            radius = cloudRadius,
            center = point,
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.85f), accentStart.copy(alpha = 0.3f), Color.Transparent),
            center = center,
            radius = shortest * 0.08f,
        ),
        radius = shortest * 0.08f,
        center = center,
    )
    listOf(
        Offset(center.x - radius * 0.5f, center.y - radius * 0.55f),
        Offset(center.x + radius * 0.72f, center.y + radius * 0.32f),
        Offset(center.x - radius * 0.82f, center.y + radius * 0.52f),
    ).forEachIndexed { index, point ->
        drawCircle(Color.White.copy(alpha = 0.9f), if (index == 1) 2f else 1.4f, point)
        drawLine(
            Color.White.copy(alpha = 0.25f),
            point - Offset(12f, 0f),
            point + Offset(12f, 0f),
            strokeWidth = 0.8f,
        )
    }
}

private fun DrawScope.drawStar(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
) {
    val radius = shortest * 0.24f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF4C7).copy(alpha = 0.9f),
                StellarGold.copy(alpha = 0.44f),
                accentStart.copy(alpha = 0.16f),
                Color.Transparent,
            ),
            center = center,
            radius = shortest * 0.58f,
        ),
        radius = shortest * 0.58f,
        center = center,
    )
    val rayCount = 16
    repeat(rayCount) { index ->
        val angle = (index / rayCount.toFloat()) * 2f * PI.toFloat() + phase * 0.05f
        val inner = radius * 1.1f
        val outer = shortest * (0.32f + (index % 3) * 0.045f)
        drawLine(
            brush = Brush.linearGradient(
                listOf(StellarGold.copy(alpha = 0.42f), Color.Transparent),
            ),
            start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
            end = Offset(center.x + cos(angle) * outer, center.y + sin(angle) * outer),
            strokeWidth = if (index % 4 == 0) 2f else 0.8f,
            cap = StrokeCap.Round,
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, Color(0xFFFFEDB3), StellarGold, accentEnd.copy(alpha = 0.35f)),
            center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
            radius = radius * 1.2f,
        ),
        radius = radius,
        center = center,
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = radius * 0.86f,
        center = center,
        style = Stroke(width = 1.2f),
    )
}

private fun DrawScope.drawOrb(
    center: Offset,
    radius: Float,
    colorA: Color,
    colorB: Color,
    phase: Float,
    atmosphere: Color? = null,
) {
    if (atmosphere != null) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(atmosphere.copy(alpha = 0.28f), Color.Transparent),
                center = center,
                radius = radius * 1.35f,
            ),
            radius = radius * 1.35f,
            center = center,
        )
    }
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(colorA, colorB, Color(0xFF040811)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius),
        ),
        radius = radius,
        center = center,
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(center.x - radius * 0.34f, center.y - radius * 0.38f),
            radius = radius * 0.75f,
        ),
        radius = radius,
        center = center,
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.1f + 0.03f * sin(phase * 2f * PI).toFloat()),
        radius = radius,
        center = center,
        style = Stroke(width = 1.2f),
    )
}

private fun DrawScope.drawEarth(center: Offset, shortest: Float, phase: Float) {
    val radius = shortest * 0.29f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Cyan.copy(alpha = 0.25f), Color.Transparent),
            center = center,
            radius = radius * 1.45f,
        ),
        radius = radius * 1.45f,
        center = center,
    )
    val globe = Path().apply {
        addOval(Rect(center = center, radius = radius))
    }
    clipPath(globe) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF2D8FE0), Color(0xFF0A3B83), Color(0xFF04121F)),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius),
            ),
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
        )
        val continents = listOf(
            listOf(
                Offset(-0.52f, -0.26f), Offset(-0.15f, -0.34f), Offset(0.08f, -0.12f),
                Offset(0.0f, 0.12f), Offset(-0.26f, 0.34f), Offset(-0.48f, 0.18f),
            ),
            listOf(
                Offset(0.26f, -0.38f), Offset(0.56f, -0.18f), Offset(0.42f, 0.02f),
                Offset(0.18f, -0.04f), Offset(0.12f, -0.2f),
            ),
            listOf(
                Offset(0.18f, 0.18f), Offset(0.45f, 0.3f), Offset(0.28f, 0.52f),
                Offset(0.02f, 0.43f), Offset(0.04f, 0.26f),
            ),
        )
        continents.forEach { points ->
            val path = Path()
            points.forEachIndexed { index, point ->
                val x = center.x + point.x * radius * 2f
                val y = center.y + point.y * radius * 2f
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(
                path,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF67C58B), Color(0xFF276B55)),
                    start = Offset(center.x - radius, center.y),
                    end = Offset(center.x + radius, center.y + radius),
                ),
            )
        }
        repeat(5) { index ->
            val y = center.y - radius * 0.45f + index * radius * 0.22f
            drawOval(
                color = Color.White.copy(alpha = 0.1f + (index % 2) * 0.05f),
                topLeft = Offset(center.x - radius * 0.75f, y),
                size = Size(radius * 1.6f, radius * 0.13f),
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
                center = Offset(center.x + radius * 0.35f, center.y),
                radius = radius * 0.95f,
            ),
            radius = radius,
            center = center,
        )
    }
    drawCircle(
        color = Cyan.copy(alpha = 0.32f + 0.06f * sin(phase * 2f * PI).toFloat()),
        radius = radius * 1.025f,
        center = center,
        style = Stroke(width = 2f),
    )
    drawArc(
        color = Color.White.copy(alpha = 0.45f),
        startAngle = 205f,
        sweepAngle = 75f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.93f, center.y - radius * 0.93f),
        size = Size(radius * 1.86f, radius * 1.86f),
        style = Stroke(width = 2.4f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawMars(center: Offset, shortest: Float, phase: Float) {
    val radius = shortest * 0.28f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFA06E).copy(alpha = 0.2f), Color.Transparent),
            center = center,
            radius = radius * 1.5f,
        ),
        radius = radius * 1.5f,
        center = center,
    )
    val globe = Path().apply { addOval(Rect(center = center, radius = radius)) }
    clipPath(globe) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFC15A36), Color(0xFF7A2E1D), Color(0xFF180906)),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius),
            ),
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
        )
        repeat(8) { index ->
            val y = center.y - radius * 0.6f + index * radius * 0.18f
            drawOval(
                color = Color(0xFF572419).copy(alpha = 0.18f),
                topLeft = Offset(center.x - radius * 0.8f, y),
                size = Size(radius * 1.55f, radius * 0.08f),
            )
        }
        drawCircle(Color(0xFFE7A077).copy(alpha = 0.55f), radius * 0.34f, Offset(center.x + radius * 0.22f, center.y - radius * 0.2f))
        drawCircle(Color(0xFFF4C2A2).copy(alpha = 0.7f), radius * 0.3f, Offset(center.x - radius * 0.3f, center.y + radius * 0.37f))
        drawOval(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(center.x - radius * 0.36f, center.y - radius * 0.94f),
            size = Size(radius * 0.72f, radius * 0.18f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)),
                center = Offset(center.x + radius * 0.4f, center.y),
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }
    drawCircle(
        color = Color(0xFFFFB58A).copy(alpha = 0.25f + 0.05f * sin(phase * 2f * PI).toFloat()),
        radius = radius * 1.02f,
        center = center,
        style = Stroke(width = 1.5f),
    )
}

private fun DrawScope.drawGasGiant(
    center: Offset,
    shortest: Float,
    phase: Float,
    accentStart: Color,
    accentEnd: Color,
) {
    val radius = shortest * 0.34f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentStart.copy(alpha = 0.2f), Color.Transparent),
            center = center,
            radius = radius * 1.4f,
        ),
        radius = radius * 1.4f,
        center = center,
    )
    val globe = Path().apply { addOval(Rect(center = center, radius = radius)) }
    clipPath(globe) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFD89B64), Color(0xFF9A5F40), Color(0xFF332016)),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius),
            ),
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
        )
        val bands = listOf(
            Color(0xFFF1C18E), Color(0xFFB4744F), Color(0xFFE1A574),
            Color(0xFF8A5139), Color(0xFFD19A70), Color(0xFFB97A54),
        )
        bands.forEachIndexed { index, color ->
            val y = center.y - radius * 0.72f + index * radius * 0.26f
            drawOval(
                color = color.copy(alpha = 0.44f),
                topLeft = Offset(center.x - radius * (0.85f + index * 0.035f), y),
                size = Size(radius * (1.7f + index * 0.04f), radius * 0.16f),
            )
        }
        drawOval(
            color = Color(0xFFB9452F).copy(alpha = 0.82f),
            topLeft = Offset(center.x + radius * 0.02f, center.y + radius * 0.22f),
            size = Size(radius * 0.45f, radius * 0.19f),
        )
        drawOval(
            color = Color(0xFFFFD0A8).copy(alpha = 0.25f),
            topLeft = Offset(center.x + radius * 0.04f, center.y + radius * 0.235f),
            size = Size(radius * 0.38f, radius * 0.08f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                center = Offset(center.x + radius * 0.45f, center.y),
                radius = radius * 0.95f,
            ),
            radius = radius,
            center = center,
        )
    }
    drawArc(
        color = accentEnd.copy(alpha = 0.32f),
        startAngle = 190f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 1.04f, center.y - radius * 1.04f),
        size = Size(radius * 2.08f, radius * 2.08f),
        style = Stroke(width = 1.4f),
    )
}

private fun DrawScope.drawTitan(center: Offset, shortest: Float, phase: Float) {
    val radius = shortest * 0.28f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFB45B).copy(alpha = 0.3f), Color.Transparent),
            center = center,
            radius = radius * 1.5f,
        ),
        radius = radius * 1.5f,
        center = center,
    )
    drawOrb(center, radius, Color(0xFFD9853A), Color(0xFF452311), phase, Color(0xFFFFB45B))
    repeat(5) { index ->
        drawOval(
            color = Color(0xFFFFD492).copy(alpha = 0.12f),
            topLeft = Offset(center.x - radius * 0.75f, center.y - radius * 0.5f + index * radius * 0.23f),
            size = Size(radius * 1.5f, radius * 0.09f),
        )
    }
    drawArc(
        color = Color(0xFFFFCF8A).copy(alpha = 0.32f),
        startAngle = 200f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 1.12f, center.y - radius * 1.12f),
        size = Size(radius * 2.24f, radius * 2.24f),
        style = Stroke(width = 1.2f),
    )
}

private fun DrawScope.drawMoon(center: Offset, shortest: Float, phase: Float) {
    val radius = shortest * 0.25f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.12f), Color.Transparent),
            center = center,
            radius = radius * 1.4f,
        ),
        radius = radius * 1.4f,
        center = center,
    )
    val globe = Path().apply { addOval(Rect(center = center, radius = radius)) }
    clipPath(globe) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFBEC9D4), Color(0xFF69798A), Color(0xFF1A222B)),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius),
            ),
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
        )
        val random = Random(18)
        repeat(16) {
            val x = center.x + (random.nextFloat() - 0.5f) * radius * 1.7f
            val y = center.y + (random.nextFloat() - 0.5f) * radius * 1.7f
            val craterRadius = radius * (0.025f + random.nextFloat() * 0.1f)
            drawCircle(
                Color(0xFF4B5865).copy(alpha = 0.32f),
                craterRadius,
                Offset(x, y),
            )
            drawCircle(
                Color.White.copy(alpha = 0.11f),
                craterRadius * 0.7f,
                Offset(x - craterRadius * 0.2f, y - craterRadius * 0.2f),
                style = Stroke(width = 0.8f),
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                center = Offset(center.x + radius * 0.36f, center.y),
                radius = radius * 0.9f,
            ),
            radius = radius,
            center = center,
        )
    }
    drawCircle(
        color = Color.White.copy(alpha = 0.22f + 0.03f * sin(phase * 2f * PI).toFloat()),
        radius = radius * 1.02f,
        center = center,
        style = Stroke(width = 1f),
    )
}

private fun DrawScope.drawExoplanet(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
) {
    val radius = shortest * 0.26f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentStart.copy(alpha = 0.24f), Color.Transparent),
            center = center,
            radius = radius * 1.55f,
        ),
        radius = radius * 1.55f,
        center = center,
    )
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(accentStart, accentEnd, Color(0xFF060A12)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius),
        ),
        radius = radius,
        center = center,
    )
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(center.x - radius * 0.2f, center.y - radius * 0.95f),
        size = Size(radius * 1.6f, radius * 1.9f),
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.4f),
        radius = radius * 1.01f,
        center = center,
        style = Stroke(width = 1f),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, accentStart.copy(alpha = 0.2f), Color.Transparent),
            center = Offset(center.x - radius * 1.5f, center.y - radius * 1.2f),
            radius = radius * 0.24f,
        ),
        radius = radius * 0.24f,
        center = Offset(center.x - radius * 1.5f, center.y - radius * 1.2f),
    )
    drawLine(
        color = Color.White.copy(alpha = 0.18f),
        start = Offset(center.x - radius * 1.55f, center.y - radius * 1.2f),
        end = Offset(center.x + radius * 1.2f, center.y + radius * 0.6f),
        strokeWidth = 0.6f,
    )
}

private fun DrawScope.drawBlackHole(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
) {
    val radius = shortest * 0.2f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentStart.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = shortest * 0.6f,
        ),
        radius = shortest * 0.6f,
        center = center,
    )
    rotate(degrees = phase * 360f * 0.12f, pivot = center) {
        for (index in 0 until 3) {
            drawOval(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        accentStart.copy(alpha = 0.15f + index * 0.1f),
                        StellarGold.copy(alpha = 0.55f),
                        NebulaPink.copy(alpha = 0.3f),
                        Color.Transparent,
                    ),
                    center = center,
                ),
                topLeft = Offset(center.x - radius * (1.7f + index * 0.28f), center.y - radius * (0.5f + index * 0.12f)),
                size = Size(radius * (3.4f + index * 0.56f), radius * (1f + index * 0.24f)),
                style = Stroke(width = 2f + index * 1.4f),
            )
        }
    }
    drawCircle(Color.Black, radius, center)
    drawCircle(
        color = Color(0xFFFFE6AE).copy(alpha = 0.45f),
        radius = radius * 1.02f,
        center = center,
        style = Stroke(width = 1.8f),
    )
    drawArc(
        color = Color.White.copy(alpha = 0.25f),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 1.9f, center.y - radius * 0.55f),
        size = Size(radius * 3.8f, radius * 1.1f),
        style = Stroke(width = 1f),
    )
    drawCircle(Color.White.copy(alpha = 0.85f), 1.4f, Offset(center.x + radius * 2.3f, center.y - radius * 0.2f))
    drawCircle(Color.White.copy(alpha = 0.6f), 1f, Offset(center.x - radius * 2.6f, center.y + radius * 0.4f))
}

private fun DrawScope.drawStarSystem(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
) {
    drawStar(center, shortest, accentStart, accentEnd, phase)
    repeat(3) { index ->
        val orbitWidth = shortest * (0.35f + index * 0.16f)
        val orbitHeight = orbitWidth * 0.35f
        drawOval(
            color = Color.White.copy(alpha = 0.13f - index * 0.02f),
            topLeft = Offset(center.x - orbitWidth / 2f, center.y - orbitHeight / 2f),
            size = Size(orbitWidth, orbitHeight),
            style = Stroke(width = 0.9f),
        )
        val angle = (phase * 2f * PI + index * 2.1f).toFloat()
        val planetX = center.x + cos(angle) * orbitWidth * 0.5f
        val planetY = center.y + sin(angle) * orbitHeight * 0.5f
        drawCircle(
            color = if (index == 2) Cyan else accentEnd,
            radius = 3.4f + index,
            center = Offset(planetX, planetY),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.2f),
            radius = 9f,
            center = Offset(planetX, planetY),
        )
    }
}

private fun DrawScope.drawStation(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
    trade: Boolean = false,
) {
    val radius = shortest * 0.25f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentStart.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = radius * 1.8f,
        ),
        radius = radius * 1.8f,
        center = center,
    )
    rotate(degrees = phase * 360f * 0.15f, pivot = center) {
        drawOval(
            color = accentStart.copy(alpha = 0.6f),
            topLeft = Offset(center.x - radius * 1.25f, center.y - radius * 0.36f),
            size = Size(radius * 2.5f, radius * 0.72f),
            style = Stroke(width = 6f),
        )
        drawOval(
            color = Color.White.copy(alpha = 0.18f),
            topLeft = Offset(center.x - radius * 1.4f, center.y - radius * 0.44f),
            size = Size(radius * 2.8f, radius * 0.88f),
            style = Stroke(width = 1.2f),
        )
        repeat(8) { index ->
            val angle = index * PI.toFloat() / 4f
            drawLine(
                color = accentEnd.copy(alpha = 0.34f),
                start = Offset(center.x + cos(angle) * radius * 0.9f, center.y + sin(angle) * radius * 0.22f),
                end = Offset(center.x + cos(angle) * radius * 1.2f, center.y + sin(angle) * radius * 0.34f),
                strokeWidth = 1.2f,
            )
        }
    }
    drawCircle(
        brush = Brush.linearGradient(
            listOf(accentEnd, Color(0xFF0B1830)),
            start = Offset(center.x - radius * 0.4f, center.y - radius * 0.4f),
            end = Offset(center.x + radius * 0.4f, center.y + radius * 0.4f),
        ),
        radius = radius * 0.25f,
        center = center,
    )
    drawCircle(Color.White.copy(alpha = 0.65f), 2f, center)
    repeat(6) { index ->
        val angle = index * PI.toFloat() / 3f + phase * PI.toFloat() * 0.2f
        val x = center.x + cos(angle) * radius * (1.05f + index % 2 * 0.18f)
        val y = center.y + sin(angle) * radius * (0.3f + index % 2 * 0.12f)
        drawCircle(
            color = if (index % 2 == 0) accentStart else StellarGold,
            radius = 2.2f,
            center = Offset(x, y),
        )
    }
    if (trade) {
        drawCircle(
            color = StellarGold.copy(alpha = 0.35f),
            radius = radius * 0.5f,
            center = center,
            style = Stroke(width = 0.8f),
        )
    }
}

private fun DrawScope.drawTouristRing(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
) {
    val radius = shortest * 0.28f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentStart.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = radius * 1.7f,
        ),
        radius = radius * 1.7f,
        center = center,
    )
    drawCircle(
        brush = Brush.linearGradient(
            listOf(Color(0xFFBFE1FF), accentEnd, Color(0xFF111C33)),
            start = Offset(center.x - radius * 0.5f, center.y - radius * 0.5f),
            end = Offset(center.x + radius * 0.5f, center.y + radius * 0.5f),
        ),
        radius = radius * 0.45f,
        center = center,
    )
    rotate(degrees = -17f, pivot = center) {
        drawOval(
            brush = Brush.sweepGradient(
                listOf(
                    accentStart.copy(alpha = 0.2f),
                    accentStart.copy(alpha = 0.85f),
                    StellarGold.copy(alpha = 0.8f),
                    accentEnd.copy(alpha = 0.5f),
                    accentStart.copy(alpha = 0.2f),
                ),
                center = center,
            ),
            topLeft = Offset(center.x - radius * 1.2f, center.y - radius * 0.24f),
            size = Size(radius * 2.4f, radius * 0.48f),
            style = Stroke(width = radius * 0.13f),
        )
        repeat(24) { index ->
            val angle = index * 2f * PI.toFloat() / 24f
            val x = center.x + cos(angle) * radius * 1.2f
            val y = center.y + sin(angle) * radius * 0.24f
            drawCircle(Color.White.copy(alpha = 0.55f), 0.9f, Offset(x, y))
        }
    }
    drawArc(
        color = accentEnd.copy(alpha = 0.24f),
        startAngle = 200f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 1.7f, center.y - radius * 1.7f),
        size = Size(radius * 3.4f, radius * 3.4f),
        style = Stroke(width = 0.8f),
    )
}

private fun DrawScope.drawDyson(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
) {
    val radius = shortest * 0.28f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF1C1), StellarGold.copy(alpha = 0.8f),
                accentStart.copy(alpha = 0.3f), Color.Transparent,
            ),
            center = center,
            radius = radius * 1.7f,
        ),
        radius = radius * 1.7f,
        center = center,
    )
    drawCircle(Color(0xFFFFF5CE), radius * 0.42f, center)
    rotate(degrees = phase * 22f, pivot = center) {
        repeat(28) { index ->
            val angle = index * 2f * PI.toFloat() / 28f
            val panelRadius = radius * (0.85f + (index % 3) * 0.1f)
            val x = center.x + cos(angle) * panelRadius
            val y = center.y + sin(angle) * panelRadius
            val tangent = angle + PI.toFloat() / 2f
            drawLine(
                color = accentStart.copy(alpha = 0.4f + (index % 2) * 0.2f),
                start = Offset(x - cos(tangent) * radius * 0.1f, y - sin(tangent) * radius * 0.1f),
                end = Offset(x + cos(tangent) * radius * 0.1f, y + sin(tangent) * radius * 0.1f),
                strokeWidth = 2.4f,
            )
            drawCircle(accentEnd.copy(alpha = 0.6f), 1.3f, Offset(x, y))
        }
        drawCircle(
            color = accentStart.copy(alpha = 0.5f),
            radius = radius * 1.15f,
            center = center,
            style = Stroke(width = 1f),
        )
        drawCircle(
            color = accentEnd.copy(alpha = 0.22f),
            radius = radius * 1.28f,
            center = center,
            style = Stroke(width = 0.8f),
        )
    }
    drawCircle(Color.White.copy(alpha = 0.7f), 2.4f, Offset(center.x + radius * 1.5f, center.y - radius * 0.6f))
    drawCircle(accentStart.copy(alpha = 0.5f), 1.4f, Offset(center.x - radius * 1.7f, center.y + radius * 0.4f))
}

private fun DrawScope.drawRelic(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
) {
    val radius = shortest * 0.3f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentStart.copy(alpha = 0.14f), Color.Transparent),
            center = center,
            radius = radius * 1.7f,
        ),
        radius = radius * 1.7f,
        center = center,
    )
    rotate(degrees = phase * 6f, pivot = center) {
        drawCircle(
            color = accentStart.copy(alpha = 0.25f),
            radius = radius * 1.1f,
            center = center,
            style = Stroke(width = 0.8f),
        )
        drawCircle(
            color = accentEnd.copy(alpha = 0.16f),
            radius = radius * 1.32f,
            center = center,
            style = Stroke(width = 1.6f),
        )
        repeat(18) { index ->
            val angle = index * 2f * PI.toFloat() / 18f
            drawLine(
                color = accentStart.copy(alpha = 0.38f),
                start = Offset(center.x + cos(angle) * radius * 1.1f, center.y + sin(angle) * radius * 1.1f),
                end = Offset(center.x + cos(angle) * radius * 1.24f, center.y + sin(angle) * radius * 1.24f),
                strokeWidth = 1.2f,
            )
        }
    }
    val monolithWidth = radius * 0.34f
    val monolithHeight = radius * 0.95f
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF0A0C14), Color(0xFF010206)),
        ),
        topLeft = Offset(center.x - monolithWidth / 2f, center.y - monolithHeight / 2f),
        size = Size(monolithWidth, monolithHeight),
    )
    drawRect(
        color = accentStart.copy(alpha = 0.55f),
        topLeft = Offset(center.x - monolithWidth / 2f, center.y - monolithHeight / 2f),
        size = Size(monolithWidth, monolithHeight),
        style = Stroke(width = 1f),
    )
    repeat(5) { index ->
        val y = center.y - monolithHeight * 0.32f + index * monolithHeight * 0.14f
        drawLine(
            color = accentStart.copy(alpha = 0.32f - index * 0.03f),
            start = Offset(center.x - monolithWidth * 0.25f, y),
            end = Offset(center.x + monolithWidth * (if (index % 2 == 0) 0.22f else 0.05f), y),
            strokeWidth = 1f,
        )
    }
    drawCircle(Color.White.copy(alpha = 0.65f), 1.5f, Offset(center.x - radius * 1.7f, center.y - radius * 0.7f))
}

private fun DrawScope.drawDangerRift(
    center: Offset,
    shortest: Float,
    accentStart: Color,
    accentEnd: Color,
    phase: Float,
) {
    val radius = shortest * 0.38f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentStart.copy(alpha = 0.16f), Color.Transparent),
            center = center,
            radius = radius * 1.5f,
        ),
        radius = radius * 1.5f,
        center = center,
    )
    val rift = Path().apply {
        moveTo(center.x - radius * 1.3f, center.y - radius * 0.6f)
        cubicTo(
            center.x - radius * 0.4f, center.y - radius * 0.1f,
            center.x - radius * 0.2f, center.y + radius * 0.1f,
            center.x + radius * 0.1f, center.y + radius * 0.08f,
        )
        cubicTo(
            center.x + radius * 0.55f, center.y + radius * 0.05f,
            center.x + radius * 0.8f, center.y + radius * 0.5f,
            center.x + radius * 1.35f, center.y + radius * 0.72f,
        )
        lineTo(center.x + radius * 1.4f, center.y + radius * 0.9f)
        cubicTo(
            center.x + radius * 0.6f, center.y + radius * 0.7f,
            center.x + radius * 0.35f, center.y + radius * 0.25f,
            center.x - radius * 0.1f, center.y + radius * 0.28f,
        )
        cubicTo(
            center.x - radius * 0.35f, center.y + radius * 0.3f,
            center.x - radius * 0.65f, center.y + radius * 0.02f,
            center.x - radius * 1.35f, center.y - radius * 0.4f,
        )
        close()
    }
    drawPath(rift, brush = Brush.linearGradient(listOf(accentStart.copy(alpha = 0.8f), accentEnd.copy(alpha = 0.25f))))
    drawPath(
        rift,
        color = accentStart.copy(alpha = 0.62f),
        style = Stroke(width = 2f),
    )
    repeat(7) { index ->
        val x = center.x - radius + index * radius * 0.33f
        val y = center.y + sin(index * 1.7f + phase * 2f * PI).toFloat() * radius * 0.18f
        drawLine(
            color = Color.White.copy(alpha = 0.12f),
            start = Offset(x, y),
            end = Offset(x + radius * 0.1f, y + radius * 0.4f),
            strokeWidth = 0.7f,
        )
    }
}

private fun DrawScope.drawVignette() {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
            center = Offset(size.width * 0.52f, size.height * 0.46f),
            radius = max(size.width, size.height) * 0.72f,
        ),
    )
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Transparent, Color(0xFF02040A).copy(alpha = 0.72f)),
        ),
    )
}

private fun Color.compositeOver(background: Color): Color {
    val alpha = alpha
    return Color(
        red = red * alpha + background.red * (1 - alpha),
        green = green * alpha + background.green * (1 - alpha),
        blue = blue * alpha + background.blue * (1 - alpha),
        alpha = 1f,
    )
}
