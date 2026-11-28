package com.galaxymap.app.data.repository

import android.content.Context
import com.galaxymap.app.data.model.EventFrequency
import com.galaxymap.app.data.model.HistoryEntry
import com.galaxymap.app.data.model.UserData
import com.galaxymap.app.data.model.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json

/**
 * Small, local-only user store. Serialized JSON lives in SharedPreferences; there is no account.
 */
class UserPreferencesRepository(context: Context) {

    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val _data = MutableStateFlow(read())
    val data: StateFlow<UserData> = _data.asStateFlow()

    fun toggleFavorite(destinationId: String) {
        mutate { current ->
            val next = if (destinationId in current.favorites) {
                current.favorites - destinationId
            } else {
                current.favorites + destinationId
            }
            current.copy(favorites = next)
        }
    }

    fun isFavorite(destinationId: String): Boolean = _data.value.favorites.contains(destinationId)

    fun recordSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.length < 1) return
        mutate { current ->
            val next = (listOf(cleaned) + current.recentSearches)
                .distinctBy { it.lowercase() }
                .take(MAX_RECENT_SEARCHES)
            current.copy(recentSearches = next)
        }
    }

    fun clearRecentSearches() {
        mutate { it.copy(recentSearches = emptyList()) }
    }

    fun addHistory(entry: HistoryEntry) {
        mutate { current ->
            current.copy(
                history = (listOf(entry) + current.history).take(MAX_HISTORY),
                totalDistanceLy = current.totalDistanceLy + entry.distanceLy,
                navigationCount = current.navigationCount + 1,
            )
        }
    }

    fun clearHistory() {
        mutate { it.copy(history = emptyList(), totalDistanceLy = 0.0, navigationCount = 0) }
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        mutate { it.copy(settings = transform(it.settings)) }
    }

    fun setVoiceEnabled(enabled: Boolean) = updateSettings { it.copy(voiceEnabled = enabled) }

    fun setAutoReroute(enabled: Boolean) = updateSettings { it.copy(autoReroute = enabled) }

    fun setDangerLayer(enabled: Boolean) = updateSettings { it.copy(showDangerLayer = enabled) }

    fun setLabels(enabled: Boolean) = updateSettings { it.copy(showLabels = enabled) }

    fun setEventFrequency(frequency: EventFrequency) = updateSettings { it.copy(eventFrequency = frequency) }

    fun setSpeedMultiplier(multiplier: Float) = updateSettings {
        it.copy(speedMultiplier = multiplier.coerceIn(1f, 3f))
    }

    fun setVoiceRate(rate: Float) = updateSettings { it.copy(voiceRate = rate.coerceIn(0.6f, 1.3f)) }

    private fun mutate(transform: (UserData) -> UserData) {
        var updated: UserData? = null
        _data.update { current ->
            transform(current).also { updated = it }
        }
        updated?.let(::persist)
    }

    private fun persist(data: UserData) {
        preferences.edit()
            .putString(KEY_USER_DATA, json.encodeToString(UserData.serializer(), data))
            .apply()
    }

    private fun read(): UserData {
        val raw = preferences.getString(KEY_USER_DATA, null) ?: return UserData()
        return runCatching { json.decodeFromString(UserData.serializer(), raw) }.getOrElse { UserData() }
    }

    private companion object {
        const val PREFS_NAME = "galaxy_prefs"
        const val KEY_USER_DATA = "user_data"
        const val MAX_RECENT_SEARCHES = 10
        const val MAX_HISTORY = 50
    }
}
