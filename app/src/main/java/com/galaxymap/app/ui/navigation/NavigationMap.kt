package com.galaxymap.app.ui.navigation

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import com.galaxymap.app.domain.navigation.NavStatus
import com.galaxymap.app.domain.navigation.NavigationUiState
import com.galaxymap.app.domain.route.WaypointKind
import com.galaxymap.app.domain.route.lerp
import com.galaxymap.app.ui.components.parseColor
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.SpaceGreen
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.WarningOrange
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun NavigationMap(
    state: NavigationUiState,
    modifier: Modifier = Modifier,
) {
    val stars = remember {
        val random = Random(20261128)
        List(270) {
            val x = random.nextFloat()
            val y = random.nextFloat()
            val radius = random.nextFloat() * 1.5f + 0.25f
            val alpha = random.nextFloat() * 0.6f + 0.16f
            Triple(x, y, radius to alpha)
        }
    }
    val transition = rememberInfiniteTransition(label = "navigation-map")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "nav-phase",
    )
    val smoothProgress by animateFloatAsState(
        targetValue = state.progress,
        animationSpec = tween(durationMillis = 300, easing = LinearEasing),
        label = "navigation-progress",
    )
    val density = LocalDensity.current
    val paint = remember {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            textAlign = AndroidPaint.Align.CENTER
        }
    }
    val textSize = with(density) { 10.sp.toPx() }
    val route = state.route
    val accent = parseColor(route.colorHex)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val center = Offset(width / 2f, height / 2f)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0A1B31), Color(0xFF030914), Color(0xFF010205)),
                center = Offset(width * 0.52f, height * 0.38f),
                radius = size.maxDimension * 0.85f,
            ),
        )
        stars.forEachIndexed { index, (x, y, radiusAlpha) ->
            val (radius, alpha) = radiusAlpha
            val driftX = ((x * width + progressOffset(smoothProgress, width)) % width + width) % width
            val driftY = ((y * height + smoothProgress * height * 0.15f) % height + height) % height
            val twinkle = 0.65f + 0.35f * sin(phase * 2f * PI + index).toFloat()
            drawCircle(
                color = Color(0xFFD4F2FF).copy(alpha = (alpha * twinkle).coerceIn(0.03f, 0.9f)),
                radius = radius,
                center = Offset(driftX, driftY),
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF264789).copy(alpha = 0.12f), Color.Transparent),
                center = Offset(width * 0.18f, height * 0.34f),
                radius = width * 0.55f,
            ),
            radius = width * 0.55f,
            center = Offset(width * 0.18f, height * 0.34f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF7C4FB3).copy(alpha = 0.1f), Color.Transparent),
                center = Offset(width * 0.86f, height * 0.62f),
                radius = width * 0.45f,
            ),
            radius = width * 0.45f,
            center = Offset(width * 0.86f, height * 0.62f),
        )
        drawWarpLines(smoothProgress, phase, accent)

        val path = route.path
        if (path.isEmpty()) return@Canvas
        val minX = path.minOf { it.x }
        val maxX = path.maxOf { it.x }
        val minY = path.minOf { it.y }
        val maxY = path.maxOf { it.y }
        val spanX = max(1f, maxX - minX)
        val spanY = max(1f, maxY - minY)
        val fitScale = min(
            (width - 86f) / spanX,
            (height - 240f) / spanY,
        )
        val scale = max(0.012f, fitScale) * 0.86f
        val current = route.pointAt(smoothProgress)
        val lookAhead = route.pointAt((smoothProgress + 0.075f).coerceAtMost(1f))
        val viewCenter = current.lerp(lookAhead, 0.25f)
        fun project(x: Float, y: Float): Offset {
            return Offset(
                x = (x - viewCenter.x) * scale + center.x,
                y = (y - viewCenter.y) * scale + center.y,
            )
        }
        fun projectCoord(coord: com.galaxymap.app.data.model.SpaceCoord): Offset {
            return project(coord.x, coord.y)
        }

        drawRouteLane(path, smoothProgress, accent, ::project)
        if (state.detourExtraLy > 0.0) {
            drawDetourArc(
                from = projectCoord(current),
                to = projectCoord(state.nextWaypoint.coord),
                color = WarningOrange,
                phase = phase,
            )
        }

        route.waypoints.forEach { waypoint ->
            val point = projectCoord(waypoint.coord)
            if (point.x in -30f..(width + 30f) && point.y in -30f..(height + 30f)) {
                val waypointColor = when (waypoint.kind) {
                    WaypointKind.WARNING -> WarningOrange
                    WaypointKind.ARRIVE -> StellarGold
                    WaypointKind.JUMP -> accent
                    else -> Cyan
                }
                drawCircle(waypointColor.copy(alpha = 0.14f), 9f, point)
                drawCircle(waypointColor.copy(alpha = 0.8f), 2f, point)
                drawCircle(waypointColor.copy(alpha = 0.28f), 8f, point, style = Stroke(0.8f))
            }
        }

        val originPoint = projectCoord(route.origin.coord)
        drawCircle(
            color = Cyan.copy(alpha = 0.25f),
            radius = 8f,
            center = originPoint,
            style = Stroke(1f),
        )
        drawCircle(Cyan.copy(alpha = 0.65f), 2.2f, originPoint)

        val destinationPoint = projectCoord(route.destination.coord)
        drawDestinationBeacon(destinationPoint, phase, StellarGold, state.destinationName())
        val onScreen = destinationPoint.x in 20f..(width - 20f) &&
            destinationPoint.y in 20f..(height - 20f)
        if (!onScreen) {
            drawOffscreenIndicator(center, destinationPoint, StellarGold)
        }

        val shipPoint = projectCoord(current)
        drawShip(
            center = shipPoint,
            progress = smoothProgress,
            accent = accent,
            phase = phase,
            paused = state.status == NavStatus.PAUSED || state.status == NavStatus.WAITING,
        )

        val tangentPoint = route.pointAt((smoothProgress + 0.002f).coerceAtMost(1f))
        val tangentAngle = atan2(
            (tangentPoint.y - current.y) * scale,
            (tangentPoint.x - current.x) * scale,
        ) * 180f / PI.toFloat()
        paint.textSize = textSize
        paint.color = Cyan.toArgb()
        paint.setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
        drawContext.canvas.nativeCanvas.drawText(
            "当前位置",
            shipPoint.x,
            shipPoint.y + 32f,
            paint,
        )

        drawCompassAndScale(width, height, tangentAngle, state)
        drawVignette()
    }
}

private fun progressOffset(progress: Float, width: Float): Float {
    return -progress * width * 1.4f
}

private fun DrawScope.drawWarpLines(progress: Float, phase: Float, accent: Color) {
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    repeat(22) { index ->
        val angle = index * 2f * PI.toFloat() / 22f + phase * 0.1f
        val seed = ((index * 37 + (progress * 1000).toInt()) % 100) / 100f
        val inner = 50f + seed * 120f
        val outer = inner + 180f + (index % 4) * 35f
        drawLine(
            brush = Brush.linearGradient(
                listOf(Color.Transparent, accent.copy(alpha = 0.08f), Color.Transparent),
            ),
            start = center + Offset(cos(angle) * inner, sin(angle) * inner),
            end = center + Offset(cos(angle) * outer, sin(angle) * outer),
            strokeWidth = 0.8f,
        )
    }
}

private fun DrawScope.drawRouteLane(
    path: List<com.galaxymap.app.data.model.SpaceCoord>,
    progress: Float,
    accent: Color,
    project: (Float, Float) -> Offset,
) {
    val splitIndex = (progress * (path.size - 1)).toInt().coerceIn(0, path.size - 1)
    val passed = Path()
    val future = Path()
    path.forEachIndexed { index, point ->
        val pos = project(point.x, point.y)
        if (index == 0) {
            passed.moveTo(pos.x, pos.y)
        } else if (index <= splitIndex) {
            passed.lineTo(pos.x, pos.y)
        }
        if (index == splitIndex) {
            future.moveTo(pos.x, pos.y)
        } else if (index > splitIndex) {
            future.lineTo(pos.x, pos.y)
        }
    }
    drawPath(
        path = future,
        color = accent.copy(alpha = 0.2f),
        style = Stroke(width = 2.2f, cap = StrokeCap.Round),
    )
    drawPath(
        path = future,
        color = Color.White.copy(alpha = 0.08f),
        style = Stroke(width = 6f, cap = StrokeCap.Round),
    )
    drawPath(
        path = passed,
        color = accent.copy(alpha = 0.2f),
        style = Stroke(width = 11f, cap = StrokeCap.Round),
    )
    drawPath(
        path = passed,
        color = accent.copy(alpha = 0.9f),
        style = Stroke(width = 2.6f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawDetourArc(
    from: Offset,
    to: Offset,
    color: Color,
    phase: Float,
) {
    val dx = to.x - from.x
    val dy = to.y - from.y
    val length = max(1f, hypot(dx, dy))
    val normal = Offset(-dy / length, dx / length)
    val bow = min(110f, length * 0.22f)
    val control = Offset(
        x = (from.x + to.x) / 2f + normal.x * bow,
        y = (from.y + to.y) / 2f + normal.y * bow,
    )
    val path = Path().apply {
        moveTo(from.x, from.y)
        quadraticTo(control.x, control.y, to.x, to.y)
    }
    drawPath(
        path = path,
        color = color.copy(alpha = 0.18f),
        style = Stroke(width = 8f, cap = StrokeCap.Round),
    )
    drawPath(
        path = path,
        color = color.copy(alpha = 0.78f),
        style = Stroke(
            width = 1.6f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 8f)),
            cap = StrokeCap.Round,
        ),
    )
    val t = (phase * 2.2f) % 1f
    val oneMinusT = 1f - t
    val marker = Offset(
        oneMinusT * oneMinusT * from.x + 2f * oneMinusT * t * control.x + t * t * to.x,
        oneMinusT * oneMinusT * from.y + 2f * oneMinusT * t * control.y + t * t * to.y,
    )
    drawCircle(color.copy(alpha = 0.25f), 6f, marker)
    drawCircle(color, 2f, marker)
}

private fun DrawScope.drawDestinationBeacon(
    point: Offset,
    phase: Float,
    color: Color,
    label: String,
) {
    val pulse = (phase * 2f) % 1f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.3f), Color.Transparent),
            center = point,
            radius = 30f,
        ),
        radius = 30f,
        center = point,
    )
    drawCircle(
        color = color.copy(alpha = 0.55f * (1f - pulse)),
        radius = 9f + pulse * 20f,
        center = point,
        style = Stroke(1.2f),
    )
    drawCircle(color, 4f, point)
    drawCircle(Color.White, 1.5f, point)
}

private fun DrawScope.drawOffscreenIndicator(center: Offset, target: Offset, color: Color) {
    val direction = target - center
    val distance = max(1f, hypot(direction.x, direction.y))
    val normalized = direction / distance
    val edgeX = (size.width / 2f - 30f) * if (abs(normalized.x) > 0.01f) 1f else 0f
    val edgeY = (size.height / 2f - 30f) * if (abs(normalized.y) > 0.01f) 1f else 0f
    val scale = min(
        if (abs(normalized.x) > 0.01f) edgeX / abs(normalized.x) else Float.MAX_VALUE,
        if (abs(normalized.y) > 0.01f) edgeY / abs(normalized.y) else Float.MAX_VALUE,
    )
    val point = center + normalized * scale
    rotate(degrees = atan2(normalized.y, normalized.x) * 180f / PI.toFloat(), pivot = point) {
        val arrow = Path().apply {
            moveTo(point.x + 9f, point.y)
            lineTo(point.x - 5f, point.y - 5f)
            lineTo(point.x - 2f, point.y)
            lineTo(point.x - 5f, point.y + 5f)
            close()
        }
        drawPath(arrow, color.copy(alpha = 0.85f))
    }
}

private fun DrawScope.drawShip(
    center: Offset,
    progress: Float,
    accent: Color,
    phase: Float,
    paused: Boolean,
) {
    val pulse = (phase * 2.5f) % 1f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.25f), Color.Transparent),
            center = center,
            radius = 48f,
        ),
        radius = 48f,
        center = center,
    )
    drawCircle(
        color = accent.copy(alpha = 0.16f),
        radius = 15f + pulse * 18f,
        center = center,
        style = Stroke(1f),
    )
    drawCircle(
        color = accent.copy(alpha = 0.7f),
        radius = 12f,
        center = center,
        style = Stroke(0.8f),
    )
    val ship = Path().apply {
        moveTo(center.x, center.y - 11f)
        lineTo(center.x + 7f, center.y + 9f)
        lineTo(center.x, center.y + 5f)
        lineTo(center.x - 7f, center.y + 9f)
        close()
    }
    drawPath(ship, color = accent)
    drawPath(ship, color = Color.White.copy(alpha = 0.6f), style = Stroke(0.8f))
    drawCircle(Color.White, 2f, center - Offset(0f, 3f))
    if (!paused) {
        repeat(3) { index ->
            val trailAlpha = 0.24f - index * 0.06f
            drawLine(
                color = accent.copy(alpha = trailAlpha),
                start = center + Offset(0f, 11f + index * 7f),
                end = center + Offset(0f, 25f + index * 12f),
                strokeWidth = 2.2f - index * 0.4f,
                cap = StrokeCap.Round,
            )
        }
    }
    drawCircle(
        color = Color.White.copy(alpha = if (paused) 0.25f else 0.5f),
        radius = 1.6f,
        center = center + Offset(0f, -18f),
    )
}

private fun DrawScope.drawCompassAndScale(
    width: Float,
    height: Float,
    bearing: Float,
    state: NavigationUiState,
) {
    val center = Offset(width - 44f, height - 188f)
    drawCircle(Color(0x8807111F), 26f, center)
    drawCircle(Color(0xFF2A4A63), 26f, center, style = Stroke(0.8f))
    drawLine(
        color = Cyan.copy(alpha = 0.8f),
        start = center,
        end = center + Offset(
            x = sin(bearing * PI.toFloat() / 180f) * 16f,
            y = -cos(bearing * PI.toFloat() / 180f) * 16f,
        ),
        strokeWidth = 1.4f,
        cap = StrokeCap.Round,
    )
    drawCircle(Cyan, 2.2f, center)
    val label = "N"
    // Compass label intentionally minimal; the HUD below carries the numeric bearing.
    val compassPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = Color(0xFF8CA8BF).toArgb()
        textSize = 9f
        textAlign = AndroidPaint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    }
    drawContext.canvas.nativeCanvas.drawText(label, center.x, center.y - 32f, compassPaint)
}

private fun DrawScope.drawVignette() {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.35f),
                Color.Transparent,
                Color.Transparent,
                Color.Black.copy(alpha = 0.56f),
            ),
        ),
    )
}

private fun abs(value: Float): Float = kotlin.math.abs(value)

private fun NavigationUiState.destinationName(): String = route.destination.name
