package com.galaxymap.app.ui.map

import android.os.SystemClock
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.repository.GalaxyRepository
import com.galaxymap.app.data.repository.UserPreferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MapCamera(
    val center: Offset = Offset(2150f, 1900f),
    val zoom: Float = 0.38f,
)

class MapViewModel(
    private val repository: GalaxyRepository,
    private val userPreferences: UserPreferencesRepository,
) : ViewModel() {

    private val _camera = MutableStateFlow(MapCamera())
    val camera: StateFlow<MapCamera> = _camera.asStateFlow()

    private val _selectedDestination = MutableStateFlow<Destination?>(null)
    val selectedDestination: StateFlow<Destination?> = _selectedDestination.asStateFlow()

    val userData = userPreferences.data
    private var cameraJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureLoaded()
        }
    }

    fun updateCamera(camera: MapCamera) {
        cameraJob?.cancel()
        _camera.value = clamp(camera)
    }

    fun zoomBy(factor: Float) {
        animateTo(_camera.value.copy(zoom = (_camera.value.zoom * factor).coerceIn(MIN_ZOOM, MAX_ZOOM)))
    }

    fun resetToHome() {
        val earth = repository.destination("earth") ?: return
        animateTo(
            MapCamera(
                center = Offset(earth.coord.x, earth.coord.y),
                zoom = 1.65f,
            ),
        )
    }

    fun focusOn(destination: Destination) {
        val zoom = when (destination.tier) {
            0 -> 0.38f
            1 -> 0.5f
            2 -> 0.9f
            3 -> 1.35f
            4 -> 1.85f
            else -> 2.2f
        }
        animateTo(
            MapCamera(
                center = Offset(destination.coord.x, destination.coord.y),
                zoom = zoom,
            ),
        )
        _selectedDestination.value = destination
    }

    fun selectDestination(destination: Destination?) {
        _selectedDestination.value = destination
    }

    fun findDestination(id: String): Destination? = repository.destination(id)

    fun toggleFavorite(destinationId: String) {
        userPreferences.toggleFavorite(destinationId)
    }

    fun toggleDangerLayer() {
        val current = userPreferences.data.value.settings.showDangerLayer
        userPreferences.setDangerLayer(!current)
    }

    fun toggleLabels() {
        val current = userPreferences.data.value.settings.showLabels
        userPreferences.setLabels(!current)
    }

    fun hotDestinations(): List<Destination> = repository.requireUniverse().hotDestinations()

    fun discoveredCount(): Int = repository.universeOrNull()?.destinations?.count { it.discovered } ?: 0

    fun totalDestinationCount(): Int = repository.universeOrNull()?.destinations?.size ?: 0

    fun isFavorite(destinationId: String): Boolean = destinationId in userPreferences.data.value.favorites

    private fun animateTo(target: MapCamera) {
        cameraJob?.cancel()
        val safeTarget = clamp(target)
        cameraJob = viewModelScope.launch {
            val start = _camera.value
            val startedAt = SystemClock.uptimeMillis()
            while (true) {
                val elapsed = SystemClock.uptimeMillis() - startedAt
                val fraction = (elapsed / 620f).coerceIn(0f, 1f)
                val eased = 1f - (1f - fraction) * (1f - fraction) * (1f - fraction)
                _camera.value = MapCamera(
                    center = Offset(
                        x = start.center.x + (safeTarget.center.x - start.center.x) * eased,
                        y = start.center.y + (safeTarget.center.y - start.center.y) * eased,
                    ),
                    zoom = start.zoom + (safeTarget.zoom - start.zoom) * eased,
                )
                if (fraction >= 1f) break
                delay(16)
            }
        }
    }

    private fun clamp(camera: MapCamera): MapCamera {
        val fallback = _camera.value
        val fallbackZoom = if (fallback.zoom.isFinite()) {
            fallback.zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
        } else {
            DEFAULT_CAMERA.zoom
        }
        val fallbackX = if (fallback.center.x.isFinite()) {
            fallback.center.x.coerceIn(0f, WORLD_SIZE)
        } else {
            DEFAULT_CAMERA.center.x
        }
        val fallbackY = if (fallback.center.y.isFinite()) {
            fallback.center.y.coerceIn(0f, WORLD_SIZE)
        } else {
            DEFAULT_CAMERA.center.y
        }
        val zoom = if (camera.zoom.isFinite()) {
            camera.zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
        } else {
            fallbackZoom
        }
        val x = if (camera.center.x.isFinite()) {
            camera.center.x.coerceIn(0f, WORLD_SIZE)
        } else {
            fallbackX
        }
        val y = if (camera.center.y.isFinite()) {
            camera.center.y.coerceIn(0f, WORLD_SIZE)
        } else {
            fallbackY
        }
        return MapCamera(center = Offset(x, y), zoom = zoom)
    }

    companion object {
        const val MIN_ZOOM = 0.18f
        const val MAX_ZOOM = 3.4f
        const val WORLD_SIZE = 4000f
        val DEFAULT_CAMERA = MapCamera(center = Offset(2150f, 1900f), zoom = 0.38f)
    }
}
