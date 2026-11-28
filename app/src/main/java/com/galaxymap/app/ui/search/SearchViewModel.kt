package com.galaxymap.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.DestinationType
import com.galaxymap.app.data.repository.GalaxyRepository
import com.galaxymap.app.data.repository.UniverseLoadState
import com.galaxymap.app.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SearchUiState(
    val query: String = "",
    val selectedType: DestinationType? = null,
    val results: List<Destination> = emptyList(),
    val hotDestinations: List<Destination> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val favorites: List<Destination> = emptyList(),
    val totalCount: Int = 0,
    val isReady: Boolean = false,
)

class SearchViewModel(
    private val repository: GalaxyRepository,
    private val userPreferences: UserPreferencesRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedType = MutableStateFlow<DestinationType?>(null)

    val uiState: StateFlow<SearchUiState> = combine(
        query,
        selectedType,
        userPreferences.data,
        repository.state,
    ) { queryValue, typeValue, userData, loadState ->
        val universe = (loadState as? UniverseLoadState.Ready)?.universe
        if (universe == null) {
            SearchUiState(
                query = queryValue,
                selectedType = typeValue,
                recentSearches = userData.recentSearches,
            )
        } else {
            val matched = universe.search(queryValue, typeValue)
            SearchUiState(
                query = queryValue,
                selectedType = typeValue,
                results = if (queryValue.isBlank() && typeValue != null) {
                    matched.sortedByDescending { it.featured }
                } else {
                    matched
                },
                hotDestinations = universe.hotDestinations(),
                recentSearches = userData.recentSearches,
                favorites = universe.destinations
                    .filter { it.id in userData.favorites }
                    .sortedByDescending { it.rating },
                totalCount = universe.destinations.size,
                isReady = true,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun selectType(type: DestinationType?) {
        selectedType.value = type
    }

    fun submitSearch(value: String = query.value) {
        val cleaned = value.trim()
        if (cleaned.isNotEmpty()) {
            userPreferences.recordSearch(cleaned)
            query.value = cleaned
        }
    }

    fun openDestination(destination: Destination) {
        userPreferences.recordSearch(destination.name)
    }

    fun toggleFavorite(destinationId: String) {
        userPreferences.toggleFavorite(destinationId)
    }

    fun clearRecentSearches() {
        userPreferences.clearRecentSearches()
    }

    fun clearFilters() {
        query.value = ""
        selectedType.value = null
    }
}
