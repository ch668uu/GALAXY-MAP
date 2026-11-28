package com.galaxymap.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.repository.GalaxyRepository
import com.galaxymap.app.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.math.abs

data class DestinationDetailUiState(
    val destination: Destination? = null,
    val isFavorite: Boolean = false,
    val similar: List<Destination> = emptyList(),
)

class DestinationDetailViewModel(
    private val repository: GalaxyRepository,
    private val userPreferences: UserPreferencesRepository,
    private val destinationId: String,
) : ViewModel() {

    private val destination = MutableStateFlow(repository.destination(destinationId))

    val uiState: StateFlow<DestinationDetailUiState> = combine(
        destination,
        userPreferences.data,
    ) { item, userData ->
        val universe = repository.universeOrNull()
        val similar = if (item == null || universe == null) {
            emptyList()
        } else {
            universe.destinations
                .filter { it.id != item.id }
                .sortedWith(
                    compareBy<Destination> {
                        if (it.type == item.type) 0 else 1
                    }.thenBy {
                        abs(it.distanceFromEarthLy - item.distanceFromEarthLy)
                    },
                )
                .take(5)
        }
        DestinationDetailUiState(
            destination = item,
            isFavorite = item?.id in userData.favorites,
            similar = similar,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DestinationDetailUiState(
            destination = destination.value,
            isFavorite = destinationId in userPreferences.data.value.favorites,
        ),
    )

    fun toggleFavorite() {
        userPreferences.toggleFavorite(destinationId)
    }
}
