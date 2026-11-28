package com.galaxymap.app.domain.navigation

import com.galaxymap.app.data.model.CosmicEventDef
import com.galaxymap.app.domain.route.RouteOption
import com.galaxymap.app.domain.route.RouteWaypoint

enum class NavStatus {
    RUNNING,
    PAUSED,
    WAITING,
    ARRIVED,
}

enum class EventAction(val label: String) {
    DETOUR("立即绕行"),
    WAIT("原地等待"),
    CONTINUE("继续航行"),
}

data class ActiveCosmicEvent(
    val event: CosmicEventDef,
    val remainingSeconds: Float,
    val elapsedSeconds: Float,
    val autoRerouteInSeconds: Int?,
)

data class NavigationLogEntry(
    val id: Long,
    val title: String,
    val action: String,
    val effect: String,
    val auto: Boolean = false,
)

data class NavigationUiState(
    val route: RouteOption,
    val status: NavStatus,
    val progress: Float,
    val elapsedSeconds: Int,
    val remainingDistanceLy: Double,
    val distanceToNextWaypointLy: Double,
    val nextWaypoint: RouteWaypoint,
    val remainingDurationMinutes: Int,
    val actualSecondsToArrival: Int,
    val etaEpochMillis: Long,
    val currentSpeedLyPerMinute: Double,
    val riskLevel: Int,
    val activeEvent: ActiveCosmicEvent?,
    val eventLog: List<NavigationLogEntry>,
    val detourCount: Int,
    val detourExtraLy: Double,
    val timeMultiplier: Float,
    val waitSecondsRemaining: Int,
    val isPaused: Boolean,
)
