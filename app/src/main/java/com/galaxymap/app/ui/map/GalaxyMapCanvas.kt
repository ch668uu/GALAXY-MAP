package com.galaxymap.app.ui.map

import android.graphics.Paint as AndroidPaint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.DestinationType
import com.galaxymap.app.data.model.MapRegion
import com.galaxymap.app.data.model.RegionKind
import com.galaxymap.app.data.model.SpaceCoord
import com.galaxymap.app.data.model.StarLane
import com.galaxymap.app.ui.components.parseColor
import com.galaxymap.app.ui.theme.Cyan
import com.galaxymap.app.ui.theme.NebulaViolet
import com.galaxymap.app.ui.theme.SpaceGreen
import com.galaxymap.app.ui.theme.StellarGold
import com.galaxymap.app.ui.theme.TextMuted
import com.galaxymap.app.ui.theme.TextPrimary
import com.galaxymap.app.ui.theme.WarningRed
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class FieldStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val phase: Float,
    val warm: Boolean,
)

private data class LaneGeometry(
    val lane: StarLane,
    val start: Offset,
    val control: Offset,
    val end: Offset,
)

private data class RegionLabelCandidate(
    val name: String,
    val center: Offset,
    val color: Color,
)

@Composable
fun GalaxyMapCanvas(
    destinations: List<Destination>,
    regions: List<MapRegion>,
    lanes: List<StarLane>,
    currentLocation: Destination?,
    camera: MapCamera,
    selectedDestinationId: String?,
    showDangerLayer: Boolean,
    showLabels: Boolean,
    onCameraChange: (MapCamera) -> Unit,
    onDestinationTap: (Destination?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val farStars = remember {
        val random = Random(1204)
        List(430) {
            FieldStar(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = random.nextFloat() * 1.05f + 0.25f,
                alpha = random.nextFloat() * 0.55f + 0.12f,
                phase = random.nextFloat() * 6.28f,
                warm = random.nextFloat() > 0.86f,
            )
        }
    }
    val nearStars = remember {
        val random = Random(9371)
        List(95) {
            FieldStar(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = random.nextFloat() * 1.7f + 0.65f,
                alpha = random.nextFloat() * 0.55f + 0.3f,
                phase = random.nextFloat() * 6.28f,
                warm = random.nextFloat() > 0.76f,
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "galaxy-map")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "map-time",
    )

    val density = LocalDensity.current
    val labelPaint = remember {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            textAlign = AndroidPaint.Align.CENTER
        }
    }
    val labelSizePx = with(density) { 10.sp.toPx() }
    val regionLabelSizePx = with(density) { 8.5.sp.toPx() }
    val tapRadiusPx = with(density) { 27.dp.toPx() }
    val unit = with(density) { 1.dp.toPx() }
    val touchSlop = with(density) { 8.dp.toPx() }

    val latestCamera by rememberUpdatedState(camera)
    val latestDestinations by rememberUpdatedState(destinations)
    val latestOnCameraChange by rememberUpdatedState(onCameraChange)
    val latestOnTap by rememberUpdatedState(onDestinationTap)
    val maxVisibleTier = visibleMaxTier(camera.zoom)

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var pastSlop = false
                var moved = Offset.Zero
                var lastCentroid = down.position
                var multiTouch = false
                do {
                    val event = awaitPointerEvent()
                    val pressedChanges = event.changes.filter { it.pressed }
                    val pressed = pressedChanges.size
                    if (pressed > 1) multiTouch = true
                    if (pressed == 0) continue

                    val pan = event.calculatePan()
                    val rawZoomChange = event.calculateZoom()
                    val centroid = event.calculateCentroid(useCurrent = true)
                    val safeZoomChange = if (rawZoomChange.isFinite() && rawZoomChange > 0f) {
                        rawZoomChange
                    } else {
                        1f
                    }
                    if (centroid.isFinitePoint()) {
                        lastCentroid = centroid
                    }
                    if (pan.isFinitePoint()) {
                        moved += pan
                    }
                    if (!pastSlop && (
                            moved.getDistance() > touchSlop ||
                                safeZoomChange != 1f ||
                                pressed > 1
                            )
                    ) {
                        pastSlop = true
                    }
                    if (pastSlop) {
                        val latest = latestCamera
                        val currentCentroid = if (centroid.isFinitePoint()) centroid else lastCentroid
                        if (latest.zoom.isFinite() && latest.zoom > 0f &&
                            latest.center.isFinitePoint() && pan.isFinitePoint() &&
                            currentCentroid.isFinitePoint()
                        ) {
                            val viewportCenter = Offset(size.width / 2f, size.height / 2f)
                            val newZoom = (latest.zoom * safeZoomChange).coerceIn(
                                MapViewModel.MIN_ZOOM,
                                MapViewModel.MAX_ZOOM,
                            )
                            if (newZoom.isFinite() && newZoom > 0f) {
                                val centerAfterPan = latest.center - pan / latest.zoom
                                val worldUnderFinger = centerAfterPan +
                                    (currentCentroid - viewportCenter) / latest.zoom
                                val newCenter = worldUnderFinger -
                                    (currentCentroid - viewportCenter) / newZoom
                                if (newCenter.isFinitePoint()) {
                                    latestOnCameraChange(MapCamera(newCenter, newZoom))
                                    pressedChanges.forEach { change -> change.consume() }
                                }
                            }
                        }
                    }
                } while (event.changes.any { it.pressed })

                if (!pastSlop && !multiTouch) {
                    val currentCamera = latestCamera
                    val viewportCenter = Offset(size.width / 2f, size.height / 2f)
                    val visible = latestDestinations
                        .filter { it.tier <= visibleMaxTier(currentCamera.zoom) }
                        .map { destination ->
                            val point = Offset(
                                x = (destination.coord.x - currentCamera.center.x) * currentCamera.zoom + viewportCenter.x,
                                y = (destination.coord.y - currentCamera.center.y) * currentCamera.zoom + viewportCenter.y,
                            )
                            destination to point
                        }
                        .filter { (_, point) ->
                            point.x in -tapRadiusPx..(size.width + tapRadiusPx) &&
                                point.y in -tapRadiusPx..(size.height + tapRadiusPx)
                        }
                    val hit = visible
                        .map { (destination, point) -> destination to (point - down.position).getDistance() }
                        .filter { it.second <= tapRadiusPx }
                        .minByOrNull { it.second }
                        ?.first
                    latestOnTap(hit)
                }
            }
        },
    ) {
        if (!camera.center.isFinitePoint() || !camera.zoom.isFinite() || camera.zoom <= 0f) {
            drawRect(color = Color(0xFF030713), size = size)
            return@Canvas
        }
        val viewportCenter = Offset(size.width / 2f, size.height / 2f)
        fun toScreen(coord: SpaceCoord): Offset {
            return Offset(
                x = (coord.x - camera.center.x) * camera.zoom + viewportCenter.x,
                y = (coord.y - camera.center.y) * camera.zoom + viewportCenter.y,
            )
        }

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF081426),
                    Color(0xFF030813),
                    Color(0xFF010206),
                ),
                center = Offset(size.width * 0.48f, size.height * 0.44f),
                radius = size.maxDimension * 0.85f,
            ),
            size = size,
        )
        drawScreenStars(farStars, camera.center, time, 0.035f, 0.8f, 0.55f)
        drawScreenStars(nearStars, camera.center, time, 0.075f, 1.1f, 1.0f)
        drawMilkyBand(time)

        drawSectorGrid(camera, viewportCenter, unit)
        val regionLabels = mutableListOf<RegionLabelCandidate>()
        drawRegions(
            regions = regions,
            camera = camera,
            viewportCenter = viewportCenter,
            showDangerLayer = showDangerLayer,
            showLabels = showLabels,
            labelCandidates = regionLabels,
            time = time,
        )

        val laneGeometries = lanes.mapNotNull { lane ->
            val from = destinations.firstOrNull { it.id == lane.fromId } ?: return@mapNotNull null
            val to = destinations.firstOrNull { it.id == lane.toId } ?: return@mapNotNull null
            val start = toScreen(from.coord)
            val end = toScreen(to.coord)
            val dx = end.x - start.x
            val dy = end.y - start.y
            val length = max(1f, hypot(dx, dy))
            val normal = Offset(-dy / length, dx / length)
            val sign = if (lane.id.hashCode() and 1 == 0) 1f else -1f
            val control = Offset(
                x = (start.x + end.x) / 2f + normal.x * length * 0.16f * sign,
                y = (start.y + end.y) / 2f + normal.y * length * 0.16f * sign,
            )
            LaneGeometry(lane, start, control, end)
        }
        drawLanes(laneGeometries, time, unit)

        val sortedDestinations = destinations.sortedWith(
            compareBy<Destination> { it.tier }
                .thenBy { if (it.featured) 0 else 1 },
        )
        val labelCandidates = mutableListOf<Destination>()
        sortedDestinations.forEach { destination ->
            val visible = destination.tier <= maxVisibleTier ||
                destination.id == selectedDestinationId ||
                destination.id == currentLocation?.id
            if (!visible && destination.tier > maxVisibleTier) return@forEach
            val center = toScreen(destination.coord)
            if (!center.isFinitePoint()) return@forEach
            if (center.x < -120f || center.x > size.width + 120f ||
                center.y < -120f || center.y > size.height + 120f
            ) {
                return@forEach
            }
            drawNebulaGlow(destination, center, camera.zoom, unit, time)
            drawDestinationObject(
                destination = destination,
                center = center,
                zoom = camera.zoom,
                unit = unit,
                selected = destination.id == selectedDestinationId,
                time = time,
            )
            if (camera.zoom > 0.9f && (
                    destination.type == DestinationType.PLANET ||
                        destination.type == DestinationType.STATION ||
                        destination.type == DestinationType.TRADE
                    )
            ) {
                drawOrbitingSatellite(center, destination, camera.zoom, time, unit)
            }
            labelCandidates += destination
        }

        val occupiedLabels = mutableListOf<RectF>()
        val currentCenter = currentLocation?.let { toScreen(it.coord) }
        if (currentCenter != null) {
            occupiedLabels += currentLocationLabelBounds(
                center = currentCenter,
                unit = unit,
                paint = labelPaint,
                textSize = labelSizePx,
            )
        }
        drawDestinationLabels(
            candidates = labelCandidates,
            selectedDestinationId = selectedDestinationId,
            showLabels = showLabels,
            zoom = camera.zoom,
            paint = labelPaint,
            textSize = labelSizePx,
            unit = unit,
            occupied = occupiedLabels,
            project = ::toScreen,
        )
        drawRegionLabels(
            candidates = regionLabels,
            paint = labelPaint,
            textSize = regionLabelSizePx,
            unit = unit,
            occupied = occupiedLabels,
        )
        if (currentLocation != null && currentCenter != null) {
            drawCurrentLocation(
                center = currentCenter,
                time = time,
                unit = unit,
                paint = labelPaint,
                textSize = labelSizePx,
            )
        }
        if (selectedDestinationId != null) {
            val selected = destinations.firstOrNull { it.id == selectedDestinationId }
            if (selected != null) {
                drawSelectionCorners(toScreen(selected.coord), camera.zoom, time, unit)
            }
        }
        drawVignette()
    }
}

private fun visibleMaxTier(zoom: Float): Int = when {
    zoom < 0.24f -> 1
    zoom < 0.44f -> 2
    zoom < 0.78f -> 3
    zoom < 1.22f -> 4
    else -> 5
}

private fun DrawScope.drawScreenStars(
    stars: List<FieldStar>,
    cameraCenter: Offset,
    time: Float,
    parallax: Float,
    alphaScale: Float,
    radiusScale: Float,
) {
    val offsetX = wrap(-cameraCenter.x * parallax, size.width)
    val offsetY = wrap(-cameraCenter.y * parallax, size.height)
    stars.forEachIndexed { index, star ->
        val x = wrap(star.x * size.width + offsetX, size.width)
        val y = wrap(star.y * size.height + offsetY, size.height)
        val pulse = 0.72f + 0.28f * sin(time * 2f * PI + star.phase).toFloat()
        val alpha = (star.alpha * alphaScale * pulse).coerceIn(0.03f, 0.95f)
        val color = if (star.warm) {
            Color(0xFFFFE5B2).copy(alpha = alpha)
        } else {
            Color(0xFFD9F3FF).copy(alpha = alpha)
        }
        drawCircle(color, star.radius * radiusScale, Offset(x, y))
        if (index % 71 == 0) {
            drawLine(
                color.copy(alpha = alpha * 0.35f),
                Offset(x - 4f, y),
                Offset(x + 4f, y),
                strokeWidth = 0.6f,
            )
            drawLine(
                color.copy(alpha = alpha * 0.35f),
                Offset(x, y - 4f),
                Offset(x, y + 4f),
                strokeWidth = 0.6f,
            )
        }
    }
}

private fun wrap(value: Float, max: Float): Float {
    if (max <= 0f || !value.isFinite()) return 0f
    var result = value % max
    if (result < 0f) result += max
    return result
}

private fun Offset.isFinitePoint(): Boolean = x.isFinite() && y.isFinite()

private fun DrawScope.drawMilkyBand(time: Float) {
    val path = Path().apply {
        moveTo(-size.width * 0.15f, size.height * 0.76f)
        cubicTo(
            size.width * 0.22f, size.height * 0.6f,
            size.width * 0.56f, size.height * 0.44f,
            size.width * 1.12f, size.height * 0.26f,
        )
    }
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF354684).copy(alpha = 0.11f),
                Color(0xFF6F5FA8).copy(alpha = 0.07f),
                Color.Transparent,
            ),
            start = Offset(0f, size.height * 0.7f),
            end = Offset(size.width, size.height * 0.28f),
        ),
        style = Stroke(width = 120f, cap = StrokeCap.Round),
    )
    repeat(16) { index ->
        val x = ((index / 16f + time * 0.05f) % 1f) * size.width * 1.15f - size.width * 0.1f
        val y = size.height * (0.74f - x / size.width * 0.48f) + sin(index * 1.8f).toFloat() * 12f
        drawCircle(
            Color(0xFF9EC5FF).copy(alpha = 0.07f + index % 3 * 0.015f),
            radius = 1.1f,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawSectorGrid(
    camera: MapCamera,
    viewportCenter: Offset,
    unit: Float,
) {
    val step = when {
        camera.zoom < 0.3f -> 500f
        camera.zoom < 0.8f -> 250f
        camera.zoom < 1.6f -> 120f
        else -> 60f
    }
    val worldLeft = camera.center.x - viewportCenter.x / camera.zoom
    val worldTop = camera.center.y - viewportCenter.y / camera.zoom
    val worldRight = camera.center.x + viewportCenter.x / camera.zoom
    val worldBottom = camera.center.y + viewportCenter.y / camera.zoom
    val firstX = (worldLeft / step).toInt() * step
    val firstY = (worldTop / step).toInt() * step
    var x = firstX
    while (x <= worldRight) {
        val sx = (x - camera.center.x) * camera.zoom + viewportCenter.x
        drawLine(
            Color(0xFF5AA9C9).copy(alpha = 0.035f),
            Offset(sx, 0f),
            Offset(sx, size.height),
            strokeWidth = 0.6f,
        )
        x += step
    }
    var y = firstY
    while (y <= worldBottom) {
        val sy = (y - camera.center.y) * camera.zoom + viewportCenter.y
        drawLine(
            Color(0xFF5AA9C9).copy(alpha = 0.035f),
            Offset(0f, sy),
            Offset(size.width, sy),
            strokeWidth = 0.6f,
        )
        y += step
    }
    val cross = 5f * unit
    listOf(
        Offset(size.width * 0.5f, size.height * 0.5f),
    ).forEach { point ->
        drawLine(
            Color(0xFF67D9FF).copy(alpha = 0.08f),
            point - Offset(cross, 0f),
            point + Offset(cross, 0f),
            strokeWidth = 0.8f,
        )
        drawLine(
            Color(0xFF67D9FF).copy(alpha = 0.08f),
            point - Offset(0f, cross),
            point + Offset(0f, cross),
            strokeWidth = 0.8f,
        )
    }
}

private fun DrawScope.drawRegions(
    regions: List<MapRegion>,
    camera: MapCamera,
    viewportCenter: Offset,
    showDangerLayer: Boolean,
    showLabels: Boolean,
    labelCandidates: MutableList<RegionLabelCandidate>,
    time: Float,
) {
    regions.forEach { region ->
        if (!showDangerLayer && region.kind == RegionKind.DANGER) return@forEach
        val center = Offset(
            x = (region.center.x - camera.center.x) * camera.zoom + viewportCenter.x,
            y = (region.center.y - camera.center.y) * camera.zoom + viewportCenter.y,
        )
        val radius = region.radius * camera.zoom
        if (center.x + radius < 0f || center.x - radius > size.width ||
            center.y + radius < 0f || center.y - radius > size.height
        ) {
            return@forEach
        }
        val color = parseColor(region.color)
        val alphaMultiplier = when (region.kind) {
            RegionKind.DANGER -> 0.11f
            RegionKind.UNKNOWN -> 0.07f
            RegionKind.NEBULA -> 0.10f
            RegionKind.SAFE -> 0.045f
            RegionKind.LANE -> 0.035f
            RegionKind.VOID -> 0.03f
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = alphaMultiplier * (1.2f + 0.15f * sin(time * 2f * PI + region.id.hashCode()).toFloat())),
                    color.copy(alpha = alphaMultiplier * 0.45f),
                    Color.Transparent,
                ),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
        val dashed = region.kind == RegionKind.DANGER || region.kind == RegionKind.UNKNOWN
        drawCircle(
            color = color.copy(alpha = if (dashed) 0.3f else 0.14f),
            radius = radius,
            center = center,
            style = Stroke(
                width = if (dashed) 1.2f else 0.8f,
                pathEffect = if (dashed) {
                    PathEffect.dashPathEffect(floatArrayOf(7f, 10f))
                } else {
                    null
                },
            ),
        )
        if (showLabels && camera.zoom >= region.showLabelFromZoom) {
            labelCandidates += RegionLabelCandidate(
                name = region.name.uppercase(),
                center = Offset(
                    center.x,
                    (center.y - radius * 0.22f).coerceIn(28f, size.height - 20f),
                ),
                color = color,
            )
        }
    }
}

private fun DrawScope.drawRegionLabels(
    candidates: List<RegionLabelCandidate>,
    paint: AndroidPaint,
    textSize: Float,
    unit: Float,
    occupied: MutableList<RectF>,
) {
    candidates.forEach { candidate ->
        paint.textSize = textSize
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        paint.setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
        val width = paint.measureText(candidate.name)
        val left = candidate.center.x - width / 2f
        val right = candidate.center.x + width / 2f
        val baseline = candidate.center.y
        val bounds = RectF(
            left - 8f * unit,
            baseline - textSize - 5f * unit,
            right + 8f * unit,
            baseline + 5f * unit,
        )
        if (bounds.left < 8f * unit || bounds.right > size.width - 8f * unit) return@forEach
        if (baseline < 210f * unit || baseline > size.height - 210f * unit) return@forEach
        if (occupied.any { RectF.intersects(it, bounds) }) return@forEach
        paint.color = candidate.color.copy(alpha = 0.58f).toArgb()
        drawContext.canvas.nativeCanvas.drawText(candidate.name, candidate.center.x, baseline, paint)
        occupied += bounds
    }
}

private fun DrawScope.drawLanes(
    geometries: List<LaneGeometry>,
    time: Float,
    unit: Float,
) {
    geometries.forEachIndexed { index, geometry ->
        val color = parseColor(geometry.lane.color)
        val path = Path().apply {
            moveTo(geometry.start.x, geometry.start.y)
            quadraticTo(geometry.control.x, geometry.control.y, geometry.end.x, geometry.end.y)
        }
        drawPath(
            path = path,
            color = color.copy(alpha = 0.12f),
            style = Stroke(
                width = 1.1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 8f)),
            ),
        )
        val trafficAlpha = when (geometry.lane.traffic) {
            "繁忙" -> 0.7f
            "拥堵" -> 0.9f
            "封闭" -> 0.2f
            else -> 0.42f
        }
        val particleCount = if (geometry.lane.traffic == "繁忙" || geometry.lane.traffic == "拥堵") 3 else 1
        repeat(particleCount) { particle ->
            val t = (time * (0.15f + index * 0.007f) + particle / particleCount.toFloat() + index * 0.17f) % 1f
            val point = quadraticPoint(
                geometry.start,
                geometry.control,
                geometry.end,
                t,
            )
            val tangent = quadraticTangent(
                geometry.start,
                geometry.control,
                geometry.end,
                t,
            )
            val angle = atan2(tangent.y, tangent.x) * 180f / PI.toFloat()
            rotate(degrees = angle, pivot = point) {
                val ship = Path().apply {
                    moveTo(point.x + 4.2f * unit, point.y)
                    lineTo(point.x - 2.8f * unit, point.y - 1.8f * unit)
                    lineTo(point.x - 1.5f * unit, point.y)
                    lineTo(point.x - 2.8f * unit, point.y + 1.8f * unit)
                    close()
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.32f), Color.Transparent),
                        center = point,
                        radius = 6f * unit,
                    ),
                    radius = 6f * unit,
                    center = point,
                )
                drawPath(ship, color = color.copy(alpha = trafficAlpha))
            }
        }
    }
}

private fun DrawScope.drawNebulaGlow(
    destination: Destination,
    center: Offset,
    zoom: Float,
    unit: Float,
    time: Float,
) {
    if (destination.type != DestinationType.NEBULA &&
        destination.type != DestinationType.GALAXY &&
        destination.type != DestinationType.SUPERCLUSTER
    ) {
        return
    }
    val color = parseColor(destination.accentStart)
    val baseRadius = when (destination.type) {
        DestinationType.SUPERCLUSTER -> 150f
        DestinationType.GALAXY -> 110f
        else -> 72f
    } * unit * (0.7f + zoom * 0.5f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = 0.13f),
                parseColor(destination.accentEnd).copy(alpha = 0.07f),
                Color.Transparent,
            ),
            center = center,
            radius = baseRadius,
        ),
        radius = baseRadius,
        center = center,
    )
    if (destination.type == DestinationType.NEBULA) {
        repeat(4) { index ->
            val angle = index * 1.7f + destination.id.hashCode() * 0.01f
            val offset = baseRadius * 0.32f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = 0.12f + 0.02f * sin(time * 2f * PI + index).toFloat()),
                        Color.Transparent,
                    ),
                    center = center + Offset(cos(angle) * offset, sin(angle) * offset * 0.7f),
                    radius = baseRadius * 0.55f,
                ),
                radius = baseRadius * 0.55f,
                center = center + Offset(cos(angle) * offset, sin(angle) * offset * 0.7f),
            )
        }
    }
}

private fun DrawScope.drawDestinationObject(
    destination: Destination,
    center: Offset,
    zoom: Float,
    unit: Float,
    selected: Boolean,
    time: Float,
) {
    val color = parseColor(destination.accentStart)
    val secondary = parseColor(destination.accentEnd)
    val base = when (destination.type) {
        DestinationType.SUPERCLUSTER -> 19f
        DestinationType.GALAXY -> 15f
        DestinationType.NEBULA -> 12f
        DestinationType.STAR -> 8f
        DestinationType.PLANET -> 7f
        DestinationType.MOON -> 5.5f
        DestinationType.STATION -> 7f
        DestinationType.RELIC -> 6.5f
        DestinationType.TRADE -> 7f
        DestinationType.TOURIST -> 7.5f
        DestinationType.DANGER -> 8.5f
    } * unit * (0.8f + zoom * 0.22f).coerceIn(0.9f, 1.75f)
    val rawRadius = if (destination.id == "earth") base * 1.1f else base
    val radius = if (rawRadius.isFinite() && rawRadius > 0.01f) rawRadius else 1f
    if (selected) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.18f), Color.Transparent),
                center = center,
                radius = radius * 4.2f,
            ),
            radius = radius * 4.2f,
            center = center,
        )
    }
    when (destination.type) {
        DestinationType.SUPERCLUSTER -> {
            val random = Random(destination.id.hashCode())
            repeat(9) { index ->
                val angle = (random.nextFloat() * 2f * PI).toFloat()
                val distance = radius * (0.2f + random.nextFloat() * 0.9f)
                val point = center + Offset(
                    cos(angle).toFloat() * distance,
                    sin(angle).toFloat() * distance * 0.65f,
                )
                drawCircle(Color.White.copy(alpha = 0.6f), 0.9f * unit, point)
            }
            drawCircle(
                color = color.copy(alpha = 0.45f),
                radius = radius,
                center = center,
                style = Stroke(width = 0.9f),
            )
            drawCircle(
                color = secondary.copy(alpha = 0.22f),
                radius = radius * 1.25f,
                center = center,
                style = Stroke(
                    width = 0.7f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 6f)),
                ),
            )
        }
        DestinationType.GALAXY -> {
            repeat(2) { arm ->
                repeat(12) { index ->
                    val t = index / 12f
                    val angle = arm * PI.toFloat() + t * 3.4f * PI.toFloat() + time * 0.1f
                    val r = radius * (0.18f + t * 0.9f)
                    drawCircle(
                        color = if (index < 4) StellarGold.copy(alpha = 0.8f) else color.copy(alpha = 0.6f - t * 0.25f),
                        radius = (1.6f - t) * unit,
                        center = center + Offset(cos(angle) * r, sin(angle) * r * 0.55f),
                    )
                }
            }
            drawCircle(Color.White.copy(alpha = 0.8f), radius * 0.18f, center)
            drawCircle(color.copy(alpha = 0.28f), radius * 0.7f, center, style = Stroke(0.7f))
        }
        DestinationType.NEBULA -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(color.copy(alpha = 0.5f), secondary.copy(alpha = 0.2f), Color.Transparent),
                    center = center,
                    radius = radius * 1.6f,
                ),
                radius = radius * 1.6f,
                center = center,
            )
            repeat(3) { index ->
                drawCircle(
                    color = color.copy(alpha = 0.5f - index * 0.1f),
                    radius = radius * (0.24f + index * 0.16f),
                    center = center + Offset((index - 1) * radius * 0.3f, (index % 2) * radius * 0.16f),
                    style = Stroke(0.8f),
                )
            }
        }
        DestinationType.STAR -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, StellarGold, color.copy(alpha = 0.3f), Color.Transparent),
                    center = center,
                    radius = radius * 2.6f,
                ),
                radius = radius * 2.6f,
                center = center,
            )
            drawCircle(Color(0xFFFFF4C6), radius * 0.55f, center)
            repeat(4) { index ->
                val angle = index * PI.toFloat() / 2f
                drawLine(
                    color = color.copy(alpha = 0.4f),
                    start = center + Offset(cos(angle) * radius, sin(angle) * radius),
                    end = center + Offset(cos(angle) * radius * 2.1f, sin(angle) * radius * 2.1f),
                    strokeWidth = 0.8f,
                )
            }
        }
        DestinationType.PLANET, DestinationType.MOON -> {
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(color, secondary, Color(0xFF0A1524)),
                    start = center - Offset(radius, radius),
                    end = center + Offset(radius, radius),
                ),
                radius = radius,
                center = center,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.3f),
                radius = radius * 0.3f,
                center = center - Offset(radius * 0.25f, radius * 0.25f),
            )
            if (destination.type == DestinationType.PLANET && destination.gravityG > 1.5) {
                drawOval(
                    color = secondary.copy(alpha = 0.45f),
                    topLeft = center - Offset(radius * 1.7f, radius * 0.42f),
                    size = Size(radius * 3.4f, radius * 0.84f),
                    style = Stroke(width = 0.7f),
                )
            }
        }
        DestinationType.STATION, DestinationType.TRADE -> {
            drawCircle(color.copy(alpha = 0.1f), radius * 2.4f, center)
            drawCircle(
                color = color.copy(alpha = 0.75f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.4f),
            )
            drawOval(
                color = secondary.copy(alpha = 0.7f),
                topLeft = center - Offset(radius * 1.25f, radius * 0.35f),
                size = Size(radius * 2.5f, radius * 0.7f),
                style = Stroke(width = 1f),
            )
            drawCircle(Color.White.copy(alpha = 0.9f), radius * 0.18f, center)
            if (destination.type == DestinationType.TRADE) {
                drawCircle(StellarGold.copy(alpha = 0.8f), radius * 0.05f, center)
            }
        }
        DestinationType.RELIC -> {
            val path = Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x + radius * 0.7f, center.y)
                lineTo(center.x, center.y + radius)
                lineTo(center.x - radius * 0.7f, center.y)
                close()
            }
            drawCircle(
                color = color.copy(alpha = 0.25f),
                radius = radius * 1.6f,
                center = center,
                style = Stroke(0.8f),
            )
            drawPath(path, color = color.copy(alpha = 0.65f), style = Stroke(1.2f))
            drawCircle(Color.White.copy(alpha = 0.7f), radius * 0.12f, center)
        }
        DestinationType.TOURIST -> {
            drawCircle(
                color = color.copy(alpha = 0.18f),
                radius = radius * 1.8f,
                center = center,
            )
            drawOval(
                color = color.copy(alpha = 0.8f),
                topLeft = center - Offset(radius * 1.4f, radius * 0.3f),
                size = Size(radius * 2.8f, radius * 0.6f),
                style = Stroke(width = 1.2f),
            )
            drawCircle(secondary.copy(alpha = 0.8f), radius * 0.25f, center)
        }
        DestinationType.DANGER -> {
            drawCircle(
                color = WarningRed.copy(alpha = 0.1f + 0.03f * sin(time * 2f * PI).toFloat()),
                radius = radius * 2.1f,
                center = center,
            )
            drawCircle(
                color = WarningRed.copy(alpha = 0.7f),
                radius = radius,
                center = center,
                style = Stroke(
                    width = 1.3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)),
                ),
            )
            drawCircle(WarningRed.copy(alpha = 0.16f), radius * 0.72f, center)
            drawLine(
                color = WarningRed,
                start = center - Offset(0f, radius * 0.35f),
                end = center + Offset(0f, radius * 0.12f),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round,
            )
            drawCircle(WarningRed, 1.1f, center + Offset(0f, radius * 0.36f))
        }
    }
    if (!destination.discovered) {
        drawCircle(
            color = NebulaViolet.copy(alpha = 0.35f),
            radius = radius * 1.9f,
            center = center,
            style = Stroke(
                width = 0.7f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 7f)),
            ),
        )
    }
}

private fun DrawScope.drawOrbitingSatellite(
    center: Offset,
    destination: Destination,
    zoom: Float,
    time: Float,
    unit: Float,
) {
    val orbitRadius = (12f + (destination.id.hashCode() and 7)) * unit * (0.8f + zoom * 0.25f)
    val phase = (time * 2f * PI + destination.id.hashCode() * 0.019f).toFloat()
    val point = Offset(
        x = center.x + cos(phase) * orbitRadius,
        y = center.y + sin(phase) * orbitRadius * 0.42f,
    )
    drawOval(
        color = Color(0xFF8DD8FF).copy(alpha = 0.12f),
        topLeft = center - Offset(orbitRadius, orbitRadius * 0.42f),
        size = Size(orbitRadius * 2f, orbitRadius * 0.84f),
        style = Stroke(0.5f),
    )
    drawCircle(Color(0xFFF4FBFF).copy(alpha = 0.75f), 1.2f * unit, point)
    drawLine(
        color = Cyan.copy(alpha = 0.55f),
        start = point - Offset(2.4f * unit, 0f),
        end = point + Offset(2.4f * unit, 0f),
        strokeWidth = 0.7f,
    )
}

private fun DrawScope.drawDestinationLabels(
    candidates: List<Destination>,
    selectedDestinationId: String?,
    showLabels: Boolean,
    zoom: Float,
    paint: AndroidPaint,
    textSize: Float,
    unit: Float,
    occupied: MutableList<RectF>,
    project: (SpaceCoord) -> Offset,
) {
    val sorted = candidates.sortedWith(
        compareByDescending<Destination> { it.id == selectedDestinationId }
            .thenBy { it.tier }
            .thenByDescending { it.featured },
    )
    sorted.forEach { destination ->
        val selected = destination.id == selectedDestinationId
        val threshold = when (destination.tier) {
            0 -> 0.2f
            1 -> 0.29f
            2 -> 0.43f
            3 -> 0.72f
            4 -> 1.1f
            else -> 1.5f
        }
        if (!selected && (!showLabels || zoom < threshold)) return@forEach
        val center = project(destination.coord)
        if (center.x < -80f || center.x > size.width + 80f) return@forEach
        if (!selected && center.x > size.width - 72f * unit && center.y < size.height * 0.66f) {
            return@forEach
        }
        val color = parseColor(destination.accentStart)
        val radius = when (destination.type) {
            DestinationType.SUPERCLUSTER -> 19f
            DestinationType.GALAXY -> 15f
            DestinationType.NEBULA -> 12f
            DestinationType.STAR -> 8f
            DestinationType.DANGER -> 8.5f
            else -> 7f
        } * unit * (0.8f + zoom * 0.22f).coerceIn(0.9f, 1.75f)
        val prefix = if (!destination.discovered) "?" else ""
        val text = prefix + destination.name
        paint.textSize = textSize
        paint.typeface = Typeface.create(
            "sans-serif-medium",
            if (selected) Typeface.BOLD else Typeface.NORMAL,
        )
        paint.setShadowLayer(5f, 0f, 1f, android.graphics.Color.BLACK)
        val textWidth = paint.measureText(text)
        val baseline = center.y - radius * 1.8f - 7f * unit
        if (!selected && (baseline < 210f * unit || baseline > size.height - 210f * unit)) {
            return@forEach
        }
        val left = center.x - textWidth / 2f
        val right = center.x + textWidth / 2f
        val bounds = RectF(
            left - 7f * unit,
            baseline - textSize - 5f * unit,
            right + 7f * unit,
            baseline + 5f * unit,
        )
        if (!selected && occupied.any { RectF.intersects(it, bounds) }) return@forEach
        if (selected) {
            drawRoundRect(
                color = Color(0xDD071422),
                topLeft = Offset(left - 6f * unit, baseline - textSize - 4f * unit),
                size = Size(textWidth + 12f * unit, textSize + 8f * unit),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f * unit),
            )
            drawRoundRect(
                color = color.copy(alpha = 0.45f),
                topLeft = Offset(left - 6f * unit, baseline - textSize - 4f * unit),
                size = Size(textWidth + 12f * unit, textSize + 8f * unit),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f * unit),
                style = Stroke(0.8f),
            )
        }
        paint.color = if (selected) color.toArgb() else Color(0xFFB8D4E6).toArgb()
        drawContext.canvas.nativeCanvas.drawText(text, center.x, baseline, paint)
        occupied += bounds
    }
}

private fun currentLocationLabelBounds(
    center: Offset,
    unit: Float,
    paint: AndroidPaint,
    textSize: Float,
): RectF {
    paint.textSize = textSize
    val width = paint.measureText("当前位置 · 地球")
    val baseline = center.y + 26f * unit
    return RectF(
        center.x - width / 2f - 8f * unit,
        baseline - textSize - 5f * unit,
        center.x + width / 2f + 8f * unit,
        baseline + 5f * unit,
    )
}

private fun DrawScope.drawCurrentLocation(
    center: Offset,
    time: Float,
    unit: Float,
    paint: AndroidPaint,
    textSize: Float,
) {
    val pulse = (time * 2f) % 1f
    drawCircle(Cyan.copy(alpha = 0.22f * (1f - pulse)), 9f * unit + pulse * 30f * unit, center)
    drawCircle(Cyan.copy(alpha = 0.17f), 8f * unit, center)
    drawCircle(
        color = Cyan.copy(alpha = 0.9f),
        radius = 4.2f * unit,
        center = center,
        style = Stroke(width = 1.4f),
    )
    drawCircle(Color.White, 2f * unit, center)
    drawLine(
        color = Cyan.copy(alpha = 0.5f),
        start = center,
        end = center + Offset(0f, -22f * unit),
        strokeWidth = 0.8f,
    )
    paint.textSize = textSize
    paint.color = Cyan.toArgb()
    paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    paint.setShadowLayer(5f, 0f, 1f, android.graphics.Color.BLACK)
    drawContext.canvas.nativeCanvas.drawText(
        "当前位置 · 地球",
        center.x,
        center.y + 26f * unit,
        paint,
    )
}

private fun DrawScope.drawSelectionCorners(
    center: Offset,
    zoom: Float,
    time: Float,
    unit: Float,
) {
    val radius = (24f + zoom * 5f).coerceIn(24f, 38f) * unit
    val length = 7f * unit
    val alpha = 0.65f + 0.2f * sin(time * 2f * PI).toFloat()
    val color = Cyan.copy(alpha = alpha)
    listOf(
        Offset(-1f, -1f) to Offset(1f, 1f),
        Offset(1f, -1f) to Offset(-1f, 1f),
        Offset(-1f, 1f) to Offset(1f, -1f),
        Offset(1f, 1f) to Offset(-1f, -1f),
    ).forEach { (corner, direction) ->
        val point = center + Offset(corner.x * radius, corner.y * radius)
        drawLine(
            color,
            point,
            point + Offset(direction.x * length, 0f),
            strokeWidth = 1.2f,
        )
        drawLine(
            color,
            point,
            point + Offset(0f, direction.y * length),
            strokeWidth = 1.2f,
        )
    }
    drawCircle(
        color = Cyan.copy(alpha = 0.18f),
        radius = radius,
        center = center,
        style = Stroke(
            width = 0.8f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 6f)),
        ),
    )
}

private fun quadraticPoint(
    start: Offset,
    control: Offset,
    end: Offset,
    t: Float,
): Offset {
    val oneMinusT = 1f - t
    return Offset(
        x = oneMinusT * oneMinusT * start.x + 2f * oneMinusT * t * control.x + t * t * end.x,
        y = oneMinusT * oneMinusT * start.y + 2f * oneMinusT * t * control.y + t * t * end.y,
    )
}

private fun quadraticTangent(
    start: Offset,
    control: Offset,
    end: Offset,
    t: Float,
): Offset {
    return Offset(
        x = 2f * (1f - t) * (control.x - start.x) + 2f * t * (end.x - control.x),
        y = 2f * (1f - t) * (control.y - start.y) + 2f * t * (end.y - control.y),
    )
}

private fun DrawScope.drawVignette() {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.54f)),
            center = Offset(size.width * 0.5f, size.height * 0.48f),
            radius = max(size.width, size.height) * 0.7f,
        ),
    )
}
