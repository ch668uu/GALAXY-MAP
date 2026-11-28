package com.galaxymap.app.ui.navigation

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galaxymap.app.data.model.HistoryEntry
import com.galaxymap.app.data.repository.GalaxyRepository
import com.galaxymap.app.data.repository.UserPreferencesRepository
import com.galaxymap.app.domain.navigation.EventAction
import com.galaxymap.app.domain.navigation.JourneyStore
import com.galaxymap.app.domain.navigation.NavStatus
import com.galaxymap.app.domain.navigation.NavigationEngine
import com.galaxymap.app.domain.navigation.NavigationUiState
import com.galaxymap.app.domain.navigation.SpeechAnnouncer
import com.galaxymap.app.ui.components.formatDurationMinutes
import com.galaxymap.app.ui.components.formatRouteDistance
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class NavigationViewModel(
    private val repository: GalaxyRepository,
    private val userPreferences: UserPreferencesRepository,
    private val journeyStore: JourneyStore,
    private val speech: SpeechAnnouncer,
) : ViewModel() {

    val userData = userPreferences.data
    private val route = journeyStore.selectedRoute.value
    private val engine: NavigationEngine? = route?.let {
        NavigationEngine(
            route = it,
            events = repository.eventsForRisk(it.riskLevel),
            settings = userPreferences.data.value.settings,
        )
    }

    private val _state = MutableStateFlow(engine?.snapshot())
    val state: StateFlow<NavigationUiState?> = _state.asStateFlow()

    private var ticker: Job? = null
    private var lastInstructionId: String? = null
    private var lastEventId: String? = null
    private var arrivalHandled = false
    private var instructionVoiceGateUntil = 0L
    private var lastSpeechAt = 0L

    init {
        val initial = _state.value
        if (initial != null) {
            lastInstructionId = initial.nextWaypoint.id
            instructionVoiceGateUntil = SystemClock.uptimeMillis() + START_ANNOUNCEMENT_HOLD_MS
            // Let the navigation screen draw its first frame before constructing the TTS engine.
            viewModelScope.launch {
                delay(700L)
                announce(
                    "开始导航。正在从${initial.route.origin.name}前往${initial.route.destination.name}。" +
                        "全程约${formatRouteDistance(initial.route.distanceLy)}，" +
                        "预计${formatDurationMinutes(initial.route.durationMinutes)}。请保持航行灯开启。",
                    urgent = true,
                )
            }
            ticker = viewModelScope.launch {
                while (isActive) {
                    delay(250L)
                    engine?.update(0.25f)
                    val snapshot = engine?.snapshot() ?: break
                    _state.value = snapshot

                    if (snapshot.nextWaypoint.id != lastInstructionId && snapshot.status != NavStatus.ARRIVED) {
                        lastInstructionId = snapshot.nextWaypoint.id
                        val now = SystemClock.uptimeMillis()
                        if (now >= instructionVoiceGateUntil && now - lastSpeechAt >= TURN_ANNOUNCEMENT_GAP_MS) {
                            // Ordinary turn cues queue behind the current sentence, never cut it off.
                            announce(
                                "${snapshot.nextWaypoint.title}。${snapshot.nextWaypoint.detail}",
                                urgent = false,
                            )
                        }
                    }

                    val activeId = snapshot.activeEvent?.event?.id
                    if (activeId != null && activeId != lastEventId) {
                        lastEventId = activeId
                        val event = snapshot.activeEvent.event
                        announce("警告。${event.message} ${event.advice}", urgent = true)
                    }
                    if (snapshot.activeEvent == null) {
                        lastEventId = null
                    }

                    if (snapshot.status == NavStatus.ARRIVED && !arrivalHandled) {
                        arrivalHandled = true
                        completeArrival(snapshot)
                    }
                }
            }
        }
    }

    fun togglePause() {
        val engine = engine ?: return
        if (_state.value?.status == NavStatus.ARRIVED) return
        engine.togglePause()
        _state.value = engine.snapshot()
        val paused = _state.value?.status == NavStatus.PAUSED
        announce(
            if (paused) "导航已暂停。随时可以继续航行。" else "继续航行。已重新接管航线。",
            urgent = true,
        )
    }

    fun resolveEvent(action: EventAction) {
        val engine = engine ?: return
        engine.resolveEvent(action)
        _state.value = engine.snapshot()
        val message = when (action) {
            EventAction.DETOUR -> "已重新规划航线，正在绕行异常区域。"
            EventAction.WAIT -> "已进入等待状态，请保持位置。"
            EventAction.CONTINUE -> "保持当前航线继续航行，请注意风险上升。"
        }
        announce(message, urgent = true)
    }

    fun triggerTestEvent() {
        val engine = engine ?: return
        engine.triggerEventForTesting()
        _state.value = engine.snapshot()
    }

    fun cycleTimeMultiplier() {
        val engine = engine ?: return
        val current = _state.value?.timeMultiplier ?: 1f
        val next = when {
            current < 1.4f -> 1.5f
            current < 1.9f -> 2f
            current < 2.9f -> 3f
            else -> 1f
        }
        engine.setTimeMultiplier(next)
        userPreferences.setSpeedMultiplier(next)
        _state.value = engine.snapshot()
        announce("导航时间倍率已调整为 ${formatMultiplier(next)} 倍。", urgent = true)
    }

    fun toggleVoice() {
        val enabled = userPreferences.data.value.settings.voiceEnabled
        userPreferences.setVoiceEnabled(!enabled)
        if (enabled) {
            speech.stop()
        } else {
            announce("导航语音已开启。", urgent = true)
        }
    }

    fun finishNavigation() {
        speech.stop()
        ticker?.cancel()
        journeyStore.clearRouteSelection()
    }

    private fun completeArrival(snapshot: NavigationUiState) {
        announce(
            "恭喜您，已经抵达${snapshot.route.destination.name}。" +
                "本次航行共经过 ${snapshot.eventLog.size} 个动态事件。" +
                "感谢使用 GALAXY MAP，祝您旅途愉快。",
            urgent = true,
        )
        if (userPreferences.data.value.history.none {
                it.id == arrivalHistoryId
            }
        ) {
            userPreferences.addHistory(
                HistoryEntry(
                    id = arrivalHistoryId,
                    originName = snapshot.route.origin.name,
                    destinationName = snapshot.route.destination.name,
                    destinationId = snapshot.route.destination.id,
                    distanceLy = snapshot.route.distanceLy + snapshot.detourExtraLy,
                    mode = snapshot.route.mode,
                    routeTitle = snapshot.route.title,
                    finishedAtMillis = System.currentTimeMillis(),
                    eventCount = snapshot.eventLog.size,
                ),
            )
        }
    }

    override fun onCleared() {
        ticker?.cancel()
        speech.stop()
        super.onCleared()
    }

    private fun announce(text: String, urgent: Boolean) {
        val settings = userPreferences.data.value.settings
        if (settings.voiceEnabled) {
            speech.speak(text, settings.voiceRate, interrupt = urgent)
            lastSpeechAt = SystemClock.uptimeMillis()
        }
    }

    private fun formatMultiplier(value: Float): String {
        return if (value % 1f == 0f) value.toInt().toString() else value.toString()
    }

    private val arrivalHistoryId: String = buildString {
        append("nav-")
        append(route?.id.hashCode() ?: 0)
        append('-')
        append(System.currentTimeMillis())
        append('-')
        append(UUID.randomUUID().toString().take(6))
    }

    private companion object {
        const val START_ANNOUNCEMENT_HOLD_MS = 7_000L
        const val TURN_ANNOUNCEMENT_GAP_MS = 2_500L
    }
}
