package com.galaxymap.app.domain.navigation

import com.galaxymap.app.data.model.CosmicEventDef
import com.galaxymap.app.data.model.EventFrequency
import com.galaxymap.app.data.model.UserSettings
import com.galaxymap.app.domain.route.RouteOption
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Continuous, framework-agnostic navigation simulation. Every random event actually changes
 * progress speed, risk, distance and ETA instead of being a decorative notification.
 */
class NavigationEngine(
    val route: RouteOption,
    private val events: List<CosmicEventDef>,
    private val settings: UserSettings,
    private val random: Random = Random.Default,
    private val startedAtMillis: Long = System.currentTimeMillis(),
) {

    private var status: NavStatus = NavStatus.RUNNING
    private var progress: Float = 0f
    private var elapsedSeconds: Float = 0f
    private var waitingSeconds: Float = 0f
    private var activeEvent: ActiveCosmicEvent? = null
    private var eventCooldown: Float = initialCooldown()
    private var riskLevel: Int = route.riskLevel
    private var detourCount: Int = 0
    private var detourExtraLy: Double = 0.0
    private var addedDelayMinutes: Int = 0
    private var timeMultiplier: Float = settings.speedMultiplier.coerceIn(1f, 3f)
    private var eventSequence: Long = 0
    private val recentEventIds = ArrayDeque<String>()
    private val log = mutableListOf<NavigationLogEntry>()
    private var arrivalLogged = false

    private val simulationDurationSeconds: Float =
        (84f + route.durationMinutes.coerceAtMost(360) * 0.19f).coerceIn(100f, 190f)

    fun update(deltaSeconds: Float) {
        if (status == NavStatus.ARRIVED || status == NavStatus.PAUSED) return
        val dt = deltaSeconds.coerceIn(0f, 1f)
        if (dt <= 0f) return

        if (status == NavStatus.WAITING) {
            waitingSeconds -= dt
            if (waitingSeconds > 0f) {
                return
            }
            waitingSeconds = 0f
            status = NavStatus.RUNNING
        }

        elapsedSeconds += dt

        val active = activeEvent
        if (active != null) {
            val elapsed = active.elapsedSeconds + dt
            val remaining = active.remainingSeconds - dt
            val autoRerouteAt = if (settings.autoReroute && active.event.severity >= 5) {
                max(0, ceil(4f - elapsed).toInt())
            } else {
                null
            }
            activeEvent = active.copy(
                elapsedSeconds = elapsed,
                remainingSeconds = remaining.coerceAtLeast(0f),
                autoRerouteInSeconds = autoRerouteAt,
            )
            if (autoRerouteAt == 0 && settings.autoReroute && active.event.severity >= 5) {
                resolveEvent(EventAction.DETOUR, automatic = true)
            } else if (remaining <= 0f) {
                resolveEvent(EventAction.CONTINUE, automatic = true)
            }
        } else {
            eventCooldown -= dt
            if (eventCooldown <= 0f && progress in 0.08f..0.90f) {
                triggerRandomEvent()
            }
        }

        val current = activeEvent
        val speedFactor = when (status) {
            NavStatus.PAUSED, NavStatus.WAITING -> 0f
            NavStatus.ARRIVED -> 0f
            NavStatus.RUNNING -> current?.event?.speedFactor ?: 1f
        }
        val effectiveProgress = dt / simulationDurationSeconds * timeMultiplier * speedFactor
        progress = (progress + effectiveProgress).coerceIn(0f, 1f)

        if (progress >= 1f) {
            progress = 1f
            status = NavStatus.ARRIVED
            activeEvent = null
            if (!arrivalLogged) {
                arrivalLogged = true
                appendLog(
                    title = "抵达 ${route.destination.name}",
                    action = "自动泊船",
                    effect = "导航结束",
                    auto = true,
                )
            }
        }
    }

    fun togglePause() {
        status = when (status) {
            NavStatus.RUNNING -> NavStatus.PAUSED
            NavStatus.PAUSED -> NavStatus.RUNNING
            NavStatus.WAITING, NavStatus.ARRIVED -> status
        }
    }

    fun setTimeMultiplier(multiplier: Float) {
        timeMultiplier = multiplier.coerceIn(1f, 3f)
    }

    fun resolveEvent(action: EventAction, automatic: Boolean = false) {
        val active = activeEvent ?: return
        when (action) {
            EventAction.DETOUR -> {
                detourCount += 1
                detourExtraLy += active.event.extraLy.toDouble()
                addedDelayMinutes += active.event.delayMinutes
                riskLevel = (riskLevel - 1).coerceIn(0, 5)
                if (route.distanceLy > 0.0) {
                    val adjusted = progress * (route.distanceLy / (route.distanceLy + active.event.extraLy))
                    progress = adjusted.toFloat().coerceIn(0f, 1f)
                }
                appendLog(
                    title = active.event.title,
                    action = if (automatic) "自动绕行" else "绕行",
                    effect = "+${"%.1f".format(active.event.extraLy)} 光年 · +${active.event.delayMinutes} 分钟",
                    auto = automatic,
                )
            }
            EventAction.WAIT -> {
                status = NavStatus.WAITING
                waitingSeconds = if (active.event.category.name == "COMEDY") 5f else 7f
                addedDelayMinutes += active.event.delayMinutes
                riskLevel = (riskLevel - 1).coerceIn(0, 5)
                appendLog(
                    title = active.event.title,
                    action = if (automatic) "自动等待" else "等待",
                    effect = "暂停 ${waitingSeconds.toInt()} 秒 · +${active.event.delayMinutes} 分钟",
                    auto = automatic,
                )
            }
            EventAction.CONTINUE -> {
                addedDelayMinutes += max(1, active.event.delayMinutes / 2)
                riskLevel = (riskLevel + 1).coerceIn(0, 5)
                appendLog(
                    title = active.event.title,
                    action = if (automatic) "自动继续" else "继续航行",
                    effect = "风险 +1 · +${max(1, active.event.delayMinutes / 2)} 分钟",
                    auto = automatic,
                )
            }
        }
        activeEvent = null
        eventCooldown = nextCooldown()
    }

    /**
     * Developer/test hook. Uses the same state transitions as a naturally triggered event.
     */
    fun triggerEventForTesting(event: CosmicEventDef? = null) {
        if (status == NavStatus.ARRIVED) return
        if (activeEvent != null) return
        val selected = event ?: events.randomOrNull(random) ?: return
        trigger(selected)
    }

    fun snapshot(nowMillis: Long = System.currentTimeMillis()): NavigationUiState {
        val nextWaypoint = route.waypointAt(progress)
        val event = activeEvent
        val speedFactor = when (status) {
            NavStatus.PAUSED, NavStatus.WAITING, NavStatus.ARRIVED -> 0f
            NavStatus.RUNNING -> event?.event?.speedFactor ?: 1f
        }
        val remainingRealSeconds = if (status == NavStatus.ARRIVED) {
            0
        } else {
            ((1f - progress) * simulationDurationSeconds / timeMultiplier + waitingSeconds)
                .roundToInt()
                .coerceAtLeast(1)
        }
        val totalDistance = route.distanceLy + detourExtraLy
        val remainingDistance = (totalDistance * (1.0 - progress)).coerceAtLeast(0.0)
        val distanceToNext = ((nextWaypoint.progress - progress).coerceAtLeast(0f) * route.distanceLy)
            .toDouble()
        val remainingMinutes = (
            (route.durationMinutes + addedDelayMinutes) * (1f - progress)
            ).roundToInt().coerceAtLeast(if (status == NavStatus.ARRIVED) 0 else 1)

        return NavigationUiState(
            route = route,
            status = status,
            progress = progress,
            elapsedSeconds = elapsedSeconds.toInt(),
            remainingDistanceLy = remainingDistance,
            distanceToNextWaypointLy = distanceToNext,
            nextWaypoint = nextWaypoint,
            remainingDurationMinutes = remainingMinutes,
            actualSecondsToArrival = remainingRealSeconds,
            etaEpochMillis = nowMillis + remainingRealSeconds * 1000L,
            currentSpeedLyPerMinute = route.averageSpeedLyPerMinute * speedFactor,
            riskLevel = riskLevel,
            activeEvent = event,
            eventLog = log.toList(),
            detourCount = detourCount,
            detourExtraLy = detourExtraLy,
            timeMultiplier = timeMultiplier,
            waitSecondsRemaining = waitingSeconds.roundToInt().coerceAtLeast(0),
            isPaused = status == NavStatus.PAUSED,
        )
    }

    private fun triggerRandomEvent() {
        if (events.isEmpty()) {
            eventCooldown = nextCooldown()
            return
        }
        val eligible = events.filter {
            it.severity <= (riskLevel + 2).coerceIn(2, 5) && it.id !in recentEventIds
        }.ifEmpty {
            events.filter { it.id !in recentEventIds }.ifEmpty { events }
        }
        if (eligible.isEmpty()) {
            eventCooldown = nextCooldown()
            return
        }
        // Prefer natural/traffic events at higher risk, but always keep some comedy in rotation.
        val weighted = eligible.flatMap { event ->
            val weight = when {
                event.category.name == "COMEDY" -> 2
                event.severity >= 4 && riskLevel >= 3 -> 3
                event.category.name == "TRAFFIC" -> 2
                else -> 1
            }
            List(weight) { event }
        }
        trigger(weighted.randomOrNull(random) ?: eligible.first())
    }

    private fun trigger(event: CosmicEventDef) {
        val autoSeconds = if (settings.autoReroute && event.severity >= 5) 4 else null
        activeEvent = ActiveCosmicEvent(
            event = event,
            remainingSeconds = event.durationSeconds.toFloat(),
            elapsedSeconds = 0f,
            autoRerouteInSeconds = autoSeconds,
        )
        eventCooldown = nextCooldown()
        recentEventIds.addLast(event.id)
        while (recentEventIds.size > 3) recentEventIds.removeFirst()
    }

    private fun appendLog(
        title: String,
        action: String,
        effect: String,
        auto: Boolean,
    ) {
        eventSequence += 1
        log.add(
            0,
            NavigationLogEntry(
                id = eventSequence,
                title = title,
                action = action,
                effect = effect,
                auto = auto,
            ),
        )
        while (log.size > 12) log.removeAt(log.lastIndex)
    }

    private fun initialCooldown(): Float {
        val base = when (settings.eventFrequency) {
            EventFrequency.LOW -> 34f
            EventFrequency.NORMAL -> 22f
            EventFrequency.HIGH -> 12f
        }
        val dangerFactor = if (route.destination.dangerLevel >= 4) 0.7f else 1f
        return (base * dangerFactor) + random.nextFloat() * 6f
    }

    private fun nextCooldown(): Float {
        val base = when (settings.eventFrequency) {
            EventFrequency.LOW -> 40f
            EventFrequency.NORMAL -> 26f
            EventFrequency.HIGH -> 15f
        }
        return base + random.nextFloat() * 8f
    }
}
