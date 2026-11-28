package com.galaxymap.app.domain.route

import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.SpaceCoord
import com.galaxymap.app.data.model.TravelMode
import kotlin.math.sqrt

enum class WaypointKind {
    DEPART,
    CRUISE,
    TURN,
    JUMP,
    WARNING,
    ARRIVE,
}

data class RouteWaypoint(
    val id: String,
    val destinationId: String?,
    val name: String,
    val coord: SpaceCoord,
    val progress: Float,
    val distanceFromStartLy: Double,
    val kind: WaypointKind,
    val action: String,
    val title: String,
    val detail: String,
)

data class RouteOption(
    val id: String,
    val profileId: String,
    val title: String,
    val badge: String,
    val mode: TravelMode,
    val origin: Destination,
    val destination: Destination,
    val distanceLy: Double,
    val durationMinutes: Int,
    val energyUnits: Int,
    val riskLevel: Int,
    val waypoints: List<RouteWaypoint>,
    val anomalies: List<String>,
    val highlights: List<String>,
    val colorHex: String,
    val path: List<SpaceCoord>,
    val description: String,
    val isRecommended: Boolean,
) {
    val averageSpeedLyPerMinute: Double
        get() = if (durationMinutes <= 0) 0.0 else distanceLy / durationMinutes

    fun pointAt(progress: Float): SpaceCoord {
        if (path.isEmpty()) return origin.coord
        if (path.size == 1) return path.first()
        val bounded = progress.coerceIn(0f, 1f)
        val scaled = bounded * (path.size - 1)
        val index = scaled.toInt().coerceIn(0, path.size - 2)
        val fraction = scaled - index
        return path[index].lerp(path[index + 1], fraction)
    }

    fun waypointAt(progress: Float): RouteWaypoint {
        return waypoints.firstOrNull { it.progress > progress + 0.001f }
            ?: waypoints.lastOrNull()
            ?: error("航线缺少导航点")
    }

    fun nextWaypoints(progress: Float, count: Int = 2): List<RouteWaypoint> {
        val upcoming = waypoints.filter { it.progress > progress + 0.001f }
        return if (upcoming.isEmpty()) listOfNotNull(waypoints.lastOrNull()) else upcoming.take(count)
    }
}

fun SpaceCoord.lerp(other: SpaceCoord, fraction: Float): SpaceCoord {
    val t = fraction.coerceIn(0f, 1f)
    return SpaceCoord(
        x = x + (other.x - x) * t,
        y = y + (other.y - y) * t,
    )
}

fun SpaceCoord.distanceTo(other: SpaceCoord): Float {
    val dx = x - other.x
    val dy = y - other.y
    return sqrt(dx * dx + dy * dy)
}
