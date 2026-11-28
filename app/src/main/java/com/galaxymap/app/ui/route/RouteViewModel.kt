package com.galaxymap.app.ui.route

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.repository.GalaxyRepository
import com.galaxymap.app.domain.navigation.JourneyStore
import com.galaxymap.app.domain.route.RouteOption
import com.galaxymap.app.domain.route.RoutePlanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class RouteUiState(
    val origin: Destination? = null,
    val destination: Destination? = null,
    val routes: List<RouteOption> = emptyList(),
    val selectedRoute: RouteOption? = null,
    val errorMessage: String? = null,
)

class RouteViewModel(
    private val repository: GalaxyRepository,
    private val journeyStore: JourneyStore,
) : ViewModel() {

    private val planner = RoutePlanner(repository.requireUniverse())
    private val selectedProfileId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RouteUiState> = combine(
        journeyStore.originId,
        journeyStore.destinationId,
        journeyStore.revision,
        selectedProfileId,
    ) { originId, destinationId, _, profileId ->
        val origin = repository.destination(originId)
        val destination = repository.destination(destinationId)
        if (origin == null) {
            return@combine RouteUiState(errorMessage = "无法定位当前起点")
        }
        if (destination == null) {
            return@combine RouteUiState(origin = origin)
        }
        if (origin.id == destination.id) {
            return@combine RouteUiState(
                origin = origin,
                destination = destination,
                errorMessage = "起点与终点是同一个坐标，请更换其中一个。",
            )
        }
        val routes = planner.plan(origin.id, destination.id)
        val selected = routes.firstOrNull { it.profileId == profileId }
            ?: routes.firstOrNull { it.isRecommended }
            ?: routes.firstOrNull()
        RouteUiState(
            origin = origin,
            destination = destination,
            routes = routes,
            selectedRoute = selected,
            errorMessage = if (routes.isEmpty()) "当前航段暂无可用航线。" else null,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RouteUiState(
            origin = repository.destination(journeyStore.originId.value),
            destination = repository.destination(journeyStore.destinationId.value),
        ),
    )

    fun setOrigin(destinationId: String) {
        journeyStore.setOrigin(destinationId)
    }

    fun setDestination(destinationId: String) {
        journeyStore.setDestination(destinationId)
    }

    fun swap() {
        journeyStore.swap()
    }

    fun selectRoute(route: RouteOption) {
        selectedProfileId.value = route.profileId
        journeyStore.selectRoute(route)
    }

    fun clearDestination() {
        journeyStore.setDestination(null)
        selectedProfileId.value = null
    }

    fun availableDestinations(): List<Destination> =
        repository.requireUniverse().destinations.sortedByDescending { it.featured }

    fun prepareNavigation(): Boolean {
        val route = uiState.value.selectedRoute ?: return false
        journeyStore.prepareNavigation(route)
        return true
    }
}
