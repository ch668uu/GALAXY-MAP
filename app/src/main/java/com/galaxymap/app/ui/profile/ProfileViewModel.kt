package com.galaxymap.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.EventFrequency
import com.galaxymap.app.data.model.HistoryEntry
import com.galaxymap.app.data.model.RadioSegment
import com.galaxymap.app.data.model.UserData
import com.galaxymap.app.data.model.WeatherReport
import com.galaxymap.app.data.repository.GalaxyRepository
import com.galaxymap.app.data.repository.UniverseLoadState
import com.galaxymap.app.data.repository.UserPreferencesRepository
import com.galaxymap.app.domain.navigation.JourneyStore
import com.galaxymap.app.domain.navigation.SpeechAnnouncer
import com.galaxymap.app.domain.route.RouteOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class RecentSearchItem(
    val query: String,
    val destination: Destination?,
)

data class ShipStatus(
    val name: String = "远航者 MK-IV",
    val className: String = "长途探索型星际飞船",
    val registration: String = "GM-8827-NX",
    val energyPercent: Int = 92,
    val shieldPercent: Int = 96,
    val hullPercent: Int = 99,
    val warpCorePercent: Int = 88,
    val cruiseSpeedLyPerMin: Double = 18.0,
    val totalDistanceLy: Double = 0.0,
)

data class ProfileUiState(
    val userData: UserData = UserData(),
    val favorites: List<Destination> = emptyList(),
    val history: List<HistoryEntry> = emptyList(),
    val recentSearches: List<RecentSearchItem> = emptyList(),
    val radio: List<RadioSegment> = emptyList(),
    val weather: List<WeatherReport> = emptyList(),
    val activeRoute: RouteOption? = null,
    val speakingRadioId: String? = null,
    val ship: ShipStatus = ShipStatus(),
    val destinationCount: Int = 0,
)

class ProfileViewModel(
    private val repository: GalaxyRepository,
    private val userPreferences: UserPreferencesRepository,
    private val journeyStore: JourneyStore,
    private val speech: SpeechAnnouncer,
) : ViewModel() {

    private val speakingRadioId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferences.data,
        repository.state,
        journeyStore.selectedRoute,
        speakingRadioId,
    ) { userData, loadState, activeRoute, speakingId ->
        val universe = (loadState as? UniverseLoadState.Ready)?.universe
        val favorites = universe?.destinations?.filter { it.id in userData.favorites }
            ?.sortedByDescending { it.rating }
            .orEmpty()
        val recent = userData.recentSearches.map { query ->
            val destination = universe?.search(query)?.firstOrNull()
            RecentSearchItem(query, destination)
        }
        val ship = ShipStatus(
            energyPercent = (94 - userData.navigationCount).coerceIn(58, 96),
            shieldPercent = 96,
            hullPercent = (100 - userData.history.count { it.eventCount > 3 }).coerceIn(82, 100),
            warpCorePercent = (90 - userData.navigationCount / 2).coerceIn(61, 94),
            totalDistanceLy = userData.totalDistanceLy,
        )
        ProfileUiState(
            userData = userData,
            favorites = favorites,
            history = userData.history,
            recentSearches = recent,
            radio = universe?.radio.orEmpty(),
            weather = universe?.weather.orEmpty(),
            activeRoute = activeRoute,
            speakingRadioId = speakingId,
            ship = ship,
            destinationCount = universe?.destinations?.size ?: 0,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(userData = userPreferences.data.value),
    )

    fun toggleFavorite(destinationId: String) {
        userPreferences.toggleFavorite(destinationId)
    }

    fun clearHistory() {
        userPreferences.clearHistory()
    }

    fun clearRecentSearches() {
        userPreferences.clearRecentSearches()
    }

    fun setVoiceEnabled(enabled: Boolean) = userPreferences.setVoiceEnabled(enabled)

    fun setAutoReroute(enabled: Boolean) = userPreferences.setAutoReroute(enabled)

    fun setDangerLayer(enabled: Boolean) = userPreferences.setDangerLayer(enabled)

    fun setLabels(enabled: Boolean) = userPreferences.setLabels(enabled)

    fun setEventFrequency(frequency: EventFrequency) = userPreferences.setEventFrequency(frequency)

    fun setVoiceRate(rate: Float) = userPreferences.setVoiceRate(rate)

    fun setSpeedMultiplier(multiplier: Float) = userPreferences.setSpeedMultiplier(multiplier)

    fun playRadio(segment: RadioSegment) {
        if (speakingRadioId.value == segment.id) {
            stopRadio()
            return
        }
        speakingRadioId.value = segment.id
        val rate = userPreferences.data.value.settings.voiceRate
        speech.speak("${segment.title}。${segment.host}。${segment.content}", rate)
    }

    fun stopRadio() {
        speakingRadioId.value = null
        speech.stop()
    }

    fun testVoice() {
        val rate = userPreferences.data.value.settings.voiceRate
        speech.speak(
            "导航语音测试完成。前方三光年后进入猎户座悬臂，请注意调整航向。",
            rate,
        )
    }

    fun findDestination(id: String?): Destination? = repository.destination(id)

    fun resolveSearch(query: String): Destination? = repository.universeOrNull()?.search(query)?.firstOrNull()

    override fun onCleared() {
        speech.stop()
        super.onCleared()
    }
}
