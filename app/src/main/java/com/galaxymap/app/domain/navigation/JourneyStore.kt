package com.galaxymap.app.domain.navigation

import com.galaxymap.app.domain.route.RouteOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Cross-screen trip intent. Keeping this outside a single ViewModel lets the map, route and
 * navigation destinations stay independent while sharing a consistent trip.
 */
class JourneyStore {

    private val _originId = MutableStateFlow("earth")
    val originId: StateFlow<String> = _originId.asStateFlow()

    private val _destinationId = MutableStateFlow<String?>(null)
    val destinationId: StateFlow<String?> = _destinationId.asStateFlow()

    private val _selectedRoute = MutableStateFlow<RouteOption?>(null)
    val selectedRoute: StateFlow<RouteOption?> = _selectedRoute.asStateFlow()

    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()

    fun setOrigin(destinationId: String) {
        _originId.value = destinationId
        _selectedRoute.value = null
        _revision.update { it + 1 }
    }

    fun setDestination(destinationId: String?) {
        _destinationId.value = destinationId
        _selectedRoute.value = null
        _revision.update { it + 1 }
    }

    fun setTrip(originId: String, destinationId: String) {
        _originId.value = originId
        _destinationId.value = destinationId
        _selectedRoute.value = null
        _revision.update { it + 1 }
    }

    fun swap() {
        val destination = _destinationId.value ?: return
        val oldOrigin = _originId.value
        _originId.value = destination
        _destinationId.value = oldOrigin
        _selectedRoute.value = null
        _revision.update { it + 1 }
    }

    fun selectRoute(route: RouteOption?) {
        _selectedRoute.value = route
    }

    fun clearRouteSelection() {
        _selectedRoute.value = null
    }

    fun prepareNavigation(route: RouteOption) {
        _selectedRoute.value = route
    }
}
