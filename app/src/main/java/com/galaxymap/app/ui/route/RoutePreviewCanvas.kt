package com.galaxymap.app.ui.route

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import com.galaxymap.app.domain.route.RouteOption
import com.galaxymap.app.ui.components.parseColor
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.DeepSpace
import com.galaxymap.app.ui.theme.StellarGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun RoutePreviewCanvas(
    routes: List<RouteOption>,
    selectedRoute: RouteOption?,
    modifier: Modifier = Modifier,
) {
    val stars = remember {
        val random = Random(4711)
        List(90) {
            Triple(random.nextFloat(), random.nextFloat(), random.nextFloat())
        }
    }
    val transition = rememberInfiniteTransition(label = "route-preview")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "route-phase",
    )
    val density = LocalDensity.current
    val labelPaint = remember {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
    }
    val labelSize = with(density) { 10.sp.toPx() }

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFF071326), Color(0xFF030814), Color(0xFF010205)),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
        )
        stars.forEachIndexed { index, (x, y, radius) ->
            val twinkle = 0.6f + 0.4f * sin(phase * 2f * PI + index).toFloat()
            drawCircle(
                color = Color(0xFFD4F1FF).copy(alpha = 0.3f * twinkle),
                radius = radius * 0.9f,
                center = Offset(x * size.width, y * size.height),
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF4C7BFF).copy(alpha = 0.12f), Color.Transparent),
                center = Offset(size.width * 0.22f, size.height * 0.3f),
                radius = size.maxDimension * 0.8f,
            ),
            radius = size.maxDimension * 0.8f,
            center = Offset(size.width * 0.22f, size.height * 0.3f),
        )
        if (routes.isEmpty()) {
            return@Canvas
        }
        val allPoints = routes.flatMap { it.path }
        val minX = allPoints.minOf { it.x }
        val maxX = allPoints.maxOf { it.x }
        val minY = allPoints.minOf { it.y }
        val maxY = allPoints.maxOf { it.y }
        val padding = 48f
        val spanX = max(1f, maxX - minX)
        val spanY = max(1f, maxY - minY)
        val scale = min(
            (size.width - padding * 2f) / spanX,
            (size.height - padding * 2f) / spanY,
        )
        val contentWidth = spanX * scale
        val contentHeight = spanY * scale
        val offsetX = (size.width - contentWidth) / 2f - minX * scale
        val offsetY = (size.height - contentHeight) / 2f - minY * scale
        fun toScreen(x: Float, y: Float): Offset {
            return Offset(x * scale + offsetX, y * scale + offsetY)
        }

        routes.filter { it.id != selectedRoute?.id }.forEach { route ->
            val color = parseColor(route.colorHex)
            val path = Path()
            route.path.forEachIndexed { index, point ->
                val offset = toScreen(point.x, point.y)
                if (index == 0) path.moveTo(offset.x, offset.y) else path.lineTo(offset.x, offset.y)
            }
            drawPath(
                path = path,
                color = color.copy(alpha = 0.18f),
                style = Stroke(
                    width = 1.1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 8f)),
                ),
            )
        }

        selectedRoute?.let { route ->
            val color = parseColor(route.colorHex)
            val path = Path()
            route.path.forEachIndexed { index, point ->
                val offset = toScreen(point.x, point.y)
                if (index == 0) path.moveTo(offset.x, offset.y) else path.lineTo(offset.x, offset.y)
            }
            drawPath(
                path = path,
                color = color.copy(alpha = 0.16f),
                style = Stroke(width = 14f, cap = StrokeCap.Round),
            )
            drawPath(
                path = path,
                color = color.copy(alpha = 0.8f),
                style = Stroke(width = 2.2f, cap = StrokeCap.Round),
            )
            val movingPoint = route.pointAt(phase)
            val moving = toScreen(movingPoint.x, movingPoint.y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, color, Color.Transparent),
                    center = moving,
                    radius = 14f,
                ),
                radius = 14f,
                center = moving,
            )
            drawCircle(Color.White, 2.4f, moving)

            route.waypoints.forEach { waypoint ->
                val point = toScreen(waypoint.coord.x, waypoint.coord.y)
                drawCircle(color.copy(alpha = 0.18f), 7f, point)
                drawCircle(color.copy(alpha = 0.8f), 2f, point)
            }

            val origin = toScreen(route.origin.coord.x, route.origin.coord.y)
            val destination = toScreen(route.destination.coord.x, route.destination.coord.y)
            drawCircle(
                color = Cyan.copy(alpha = 0.9f),
                radius = 5f,
                center = origin,
                style = Stroke(width = 1.6f),
            )
            drawCircle(Color.White, 1.8f, origin)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(StellarGold.copy(alpha = 0.65f), Color.Transparent),
                    center = destination,
                    radius = 18f,
                ),
                radius = 18f,
                center = destination,
            )
            drawCircle(StellarGold, 4.5f, destination)

            labelPaint.textSize = labelSize
            labelPaint.textAlign = AndroidPaint.Align.LEFT
            labelPaint.setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
            val originLabel = route.origin.name.take(10)
            val originWidth = labelPaint.measureText(originLabel)
            labelPaint.color = Cyan.toArgb()
            drawContext.canvas.nativeCanvas.drawText(
                originLabel,
                (origin.x + 8f).coerceIn(8f, (size.width - 8f - originWidth).coerceAtLeast(8f)),
                (origin.y - 8f).coerceIn(labelSize + 4f, size.height - 8f),
                labelPaint,
            )
            val destinationLabel = route.destination.name.take(12)
            val destinationWidth = labelPaint.measureText(destinationLabel)
            labelPaint.color = StellarGold.toArgb()
            drawContext.canvas.nativeCanvas.drawText(
                destinationLabel,
                (destination.x - 8f - destinationWidth)
                    .coerceIn(8f, (size.width - 8f - destinationWidth).coerceAtLeast(8f)),
                (destination.y - 8f).coerceIn(labelSize + 4f, size.height - 8f),
                labelPaint,
            )
        }

        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, DeepSpace.copy(alpha = 0.55f)),
            ),
        )
    }
}
