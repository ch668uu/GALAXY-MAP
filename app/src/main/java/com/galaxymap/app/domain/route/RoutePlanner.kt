package com.galaxymap.app.domain.route

import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.DestinationType
import com.galaxymap.app.data.model.GalaxyUniverse
import com.galaxymap.app.data.model.RouteProfileSeed
import com.galaxymap.app.data.model.SpaceCoord
import com.galaxymap.app.data.model.TravelMode
import com.galaxymap.app.data.model.shortName
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Deterministic route generator. It combines catalog distance, stylised map geometry and
 * five different travel profiles so the same endpoints always produce coherent routes.
 */
class RoutePlanner(private val universe: GalaxyUniverse) {

    fun plan(originId: String, destinationId: String): List<RouteOption> {
        if (originId == destinationId) return emptyList()
        val origin = universe.destination(originId) ?: return emptyList()
        val destination = universe.destination(destinationId) ?: return emptyList()
        val baseDistance = baseDistance(origin, destination)
        val selectedWaypoints = selectWaypoints(origin, destination, baseDistance)

        return universe.routeProfiles.map { profile ->
            buildRoute(origin, destination, baseDistance, profile, selectedWaypoints)
        }.sortedWith(compareByDescending<RouteOption> { it.isRecommended }.thenBy { it.durationMinutes })
    }

    fun planDefault(originId: String, destinationId: String, profileId: String): RouteOption? {
        return plan(originId, destinationId).firstOrNull { it.profileId == profileId }
            ?: plan(originId, destinationId).firstOrNull()
    }

    private fun buildRoute(
        origin: Destination,
        destination: Destination,
        baseDistance: Double,
        profile: RouteProfileSeed,
        seedWaypoints: List<Destination>,
    ): RouteOption {
        val distance = max(0.000001, baseDistance * profile.distanceFactor)
        val minimumMinutes = when (profile.id) {
            "fastest" -> 6
            "safest" -> 12
            "economy" -> 14
            "scenic" -> 12
            else -> 8
        }
        val travelMinutes = max(minimumMinutes.toDouble(), distance / profile.speedLyPerMinute)
        val durationMinutes = ceil(travelMinutes).toInt().coerceAtLeast(minimumMinutes)
        val durationEnergy = durationMinutes * 1.5 * (profile.energyPerLy / 1.8)
        val energy = ceil(distance * profile.energyPerLy + durationEnergy).toInt().coerceAtLeast(8)
        val risk = (destination.dangerLevel + profile.riskDelta).coerceIn(0, 5)
        val waypoints = buildWaypoints(origin, destination, profile, distance, seedWaypoints)
        val path = buildPath(origin, destination, profile, baseDistance)
        val selectedWaypointNames = seedWaypoints.joinToString("、") { it.name }
        val anomalyList = buildAnomalies(destination, profile)

        return RouteOption(
            id = "${profile.id}-${origin.id}-${destination.id}",
            profileId = profile.id,
            title = profile.title,
            badge = profile.badge,
            mode = profile.mode,
            origin = origin,
            destination = destination,
            distanceLy = distance,
            durationMinutes = durationMinutes,
            energyUnits = energy,
            riskLevel = risk,
            waypoints = waypoints,
            anomalies = anomalyList,
            highlights = profile.highlights,
            colorHex = profile.color,
            path = path,
            description = buildDescription(profile, destination, distance, selectedWaypointNames),
            isRecommended = profile.isRecommended,
        )
    }

    private fun baseDistance(origin: Destination, destination: Destination): Double {
        val spatialUnits = hypot(
            (destination.coord.x - origin.coord.x).toDouble(),
            (destination.coord.y - origin.coord.y).toDouble(),
        )
        val catalogDelta = abs(destination.distanceFromEarthLy - origin.distanceFromEarthLy)
        val localBody = { destination: Destination ->
            destination.type != DestinationType.GALAXY &&
                destination.type != DestinationType.SUPERCLUSTER &&
                destination.type != DestinationType.NEBULA &&
                destination.distanceFromEarthLy < 0.01
        }
        val bothLocal = origin.distanceFromEarthLy < 1.0 &&
            destination.distanceFromEarthLy < 1.0 &&
            spatialUnits < 180.0 &&
            localBody(origin) &&
            localBody(destination)
        if (bothLocal) {
            return max(0.00001, catalogDelta)
        }
        if (catalogDelta > 0.00001) return catalogDelta
        return max(0.5, spatialUnits * 16.0)
    }

    private fun selectWaypoints(
        origin: Destination,
        destination: Destination,
        baseDistance: Double,
    ): List<Destination> {
        val dx = (destination.coord.x - origin.coord.x).toDouble()
        val dy = (destination.coord.y - origin.coord.y).toDouble()
        val lengthSquared = dx * dx + dy * dy
        if (lengthSquared < 0.001) return emptyList()

        val candidates = universe.destinations.asSequence()
            .filter { it.id != origin.id && it.id != destination.id }
            .filter { it.type != DestinationType.SUPERCLUSTER }
            .map { candidate ->
                val px = candidate.coord.x - origin.coord.x
                val py = candidate.coord.y - origin.coord.y
                val t = (px * dx + py * dy) / lengthSquared
                val projectionX = origin.coord.x + dx * t
                val projectionY = origin.coord.y + dy * t
                val perpendicular = hypot(
                    (candidate.coord.x - projectionX).toDouble(),
                    (candidate.coord.y - projectionY).toDouble(),
                )
                Candidate(candidate, t, perpendicular)
            }
            .filter { it.t in 0.1..0.92 }
            .filter { it.perpendicular < max(160.0, min(900.0, baseDistance / 8.0)) }
            .sortedWith(compareBy<Candidate> { it.perpendicular }.thenBy { abs(it.t - 0.5) })
            .toList()

        if (candidates.isEmpty()) return emptyList()

        val scenic = candidates.filter {
            it.destination.type == DestinationType.TOURIST ||
                it.destination.type == DestinationType.NEBULA
        }
        val safe = candidates.filter {
            it.destination.type != DestinationType.DANGER && it.destination.dangerLevel <= 2
        }
        val utilitarian = candidates.filter {
            it.destination.type in setOf(
                DestinationType.STATION,
                DestinationType.TRADE,
                DestinationType.GALAXY,
                DestinationType.STAR,
            )
        }

        val chosen = when {
            scenic.isNotEmpty() && candidates.size > 1 -> scenic.take(2)
            safe.size >= 2 -> safe.take(2)
            utilitarian.isNotEmpty() -> utilitarian.take(2)
            else -> candidates.take(2)
        }
        return chosen.map { it.destination }.distinctBy { it.id }
    }

    private fun buildWaypoints(
        origin: Destination,
        destination: Destination,
        profile: RouteProfileSeed,
        distance: Double,
        selected: List<Destination>,
    ): List<RouteWaypoint> {
        val list = mutableListOf<RouteWaypoint>()
        val modeAction = when (profile.mode) {
            TravelMode.WARP -> "保持曲速场稳定"
            TravelMode.HYPERSPACE -> "锁定跃迁出口"
            TravelMode.WORMHOLE -> "校准虫洞锚点"
            TravelMode.SUBSPACE -> "保持亚空间帆展开"
            TravelMode.LINER -> "跟随客运编队"
        }
        list += RouteWaypoint(
            id = "depart",
            destinationId = origin.id,
            name = origin.name,
            coord = origin.coord,
            progress = 0.002f,
            distanceFromStartLy = 0.0,
            kind = WaypointKind.DEPART,
            action = "驶离",
            title = "驶离${origin.name}",
            detail = "导航已接管。${modeAction}，沿${profile.title}进入星际航道。",
        )

        val intermediateProgress = if (selected.isEmpty()) {
            listOf(0.48f)
        } else {
            selected.mapIndexed { index, _ ->
                (0.24f + index * 0.3f).coerceAtMost(0.82f)
            }
        }
        selected.forEachIndexed { index, waypointDestination ->
            val isJump = profile.mode == TravelMode.WORMHOLE || profile.mode == TravelMode.HYPERSPACE
            list += RouteWaypoint(
                id = "via-${waypointDestination.id}-$index",
                destinationId = waypointDestination.id,
                name = waypointDestination.name,
                coord = waypointDestination.coord,
                progress = intermediateProgress.getOrElse(index) { 0.5f },
                distanceFromStartLy = distance * intermediateProgress.getOrElse(index) { 0.5f },
                kind = if (isJump && index == 0) WaypointKind.JUMP else WaypointKind.TURN,
                action = if (isJump && index == 0) "准备跃迁" else "调整航向",
                title = "经过${waypointDestination.name}",
                detail = if (isJump && index == 0) {
                    "前方进入${profile.mode.shortName}通道，请确认护盾与能源分配。"
                } else {
                    "${waypointDestination.region}航道开放，$modeAction。"
                },
            )
        }

        if (profile.anomalies.isNotEmpty()) {
            val anomaly = profile.anomalies.first()
            val warningProgress = 0.66f
            list += RouteWaypoint(
                id = "warning-${profile.id}",
                destinationId = null,
                name = "深空异常带",
                coord = SpaceCoord(
                    origin.coord.x + (destination.coord.x - origin.coord.x) * warningProgress,
                    origin.coord.y + (destination.coord.y - origin.coord.y) * warningProgress,
                ),
                progress = warningProgress,
                distanceFromStartLy = distance * warningProgress,
                kind = WaypointKind.WARNING,
                action = "减速通过",
                title = "前方异常监测区",
                detail = "导航阵列检测到$anomaly，建议降低航速并保持手动监控。",
            )
        }

        list += RouteWaypoint(
            id = "arrive",
            destinationId = destination.id,
            name = destination.name,
            coord = destination.coord,
            progress = 1f,
            distanceFromStartLy = distance,
            kind = WaypointKind.ARRIVE,
            action = "抵达",
            title = "抵达${destination.name}",
            detail = "正在接近目的地，自动导航将解除接管。",
        )

        return list.sortedBy { it.progress }
    }

    private fun buildPath(
        origin: Destination,
        destination: Destination,
        profile: RouteProfileSeed,
        baseDistance: Double,
    ): List<SpaceCoord> {
        val start = origin.coord
        val end = destination.coord
        val dx = end.x - start.x
        val dy = end.y - start.y
        val length = max(1.0, hypot(dx.toDouble(), dy.toDouble())).toFloat()
        val perpendicular = SpaceCoord(-dy / length, dx / length)
        val directionSign = if ((profile.id.hashCode() and 1) == 0) 1f else -1f
        val bow = (length * 0.11f + 8f) * directionSign *
            if (profile.id == "safest") 1.35f else 1f
        val secondBow = -bow * 0.45f

        val c1 = SpaceCoord(
            x = start.x + dx * 0.30f + perpendicular.x * bow,
            y = start.y + dy * 0.30f + perpendicular.y * bow,
        )
        val c2 = SpaceCoord(
            x = start.x + dx * 0.68f + perpendicular.x * secondBow,
            y = start.y + dy * 0.68f + perpendicular.y * secondBow,
        )

        val result = ArrayList<SpaceCoord>(NAV_PATH_POINTS)
        for (index in 0 until NAV_PATH_POINTS) {
            val t = index.toFloat() / (NAV_PATH_POINTS - 1)
            result += cubicBezier(start, c1, c2, end, t)
        }
        return result
    }

    private fun cubicBezier(
        p0: SpaceCoord,
        p1: SpaceCoord,
        p2: SpaceCoord,
        p3: SpaceCoord,
        t: Float,
    ): SpaceCoord {
        val oneMinusT = 1f - t
        val a = oneMinusT * oneMinusT * oneMinusT
        val b = 3f * oneMinusT * oneMinusT * t
        val c = 3f * oneMinusT * t * t
        val d = t * t * t
        return SpaceCoord(
            x = a * p0.x + b * p1.x + c * p2.x + d * p3.x,
            y = a * p0.y + b * p1.y + c * p2.y + d * p3.y,
        )
    }

    private fun buildAnomalies(destination: Destination, profile: RouteProfileSeed): List<String> {
        val results = profile.anomalies.toMutableList()
        if (destination.type == DestinationType.RELIC) results += "未知信号可能干扰导航"
        if (destination.dangerLevel >= 4) results += "救援舰队响应延迟"
        if (destination.distanceFromEarthLy > 100000) results += "跨星系通信延迟"
        return results.distinct().take(4)
    }

    private fun buildDescription(
        profile: RouteProfileSeed,
        destination: Destination,
        distance: Double,
        waypoints: String,
    ): String {
        val via = if (waypoints.isBlank()) "直达" else "经停 $waypoints"
        val compressed = if (distance > 10000) "本航线启用跨星系时间压缩。" else "本航线使用标准导航时间。"
        return "${profile.description} $via，终点 ${destination.name}。$compressed"
    }

    private data class Candidate(
        val destination: Destination,
        val t: Double,
        val perpendicular: Double,
    )

    private companion object {
        const val NAV_PATH_POINTS = 96
    }
}
