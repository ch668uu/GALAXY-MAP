package com.galaxymap.app.ui.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galaxymap.app.data.model.RadioSegment
import com.galaxymap.app.data.model.ServiceKind
import com.galaxymap.app.data.model.ServiceStation
import com.galaxymap.app.data.model.WeatherReport
import com.galaxymap.app.data.repository.GalaxyRepository
import com.galaxymap.app.data.repository.UniverseLoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ServicesUiState(
    val services: List<ServiceStation> = emptyList(),
    val radio: List<RadioSegment> = emptyList(),
    val weather: List<WeatherReport> = emptyList(),
    val selectedKind: ServiceKind? = null,
    val totalCount: Int = 0,
    val averageWaitMinutes: Int = 0,
)

class ServicesViewModel(
    private val repository: GalaxyRepository,
) : ViewModel() {

    private val selectedKind = MutableStateFlow<ServiceKind?>(null)

    val uiState: StateFlow<ServicesUiState> = combine(
        repository.state,
        selectedKind,
    ) { loadState, kind ->
        val universe = (loadState as? UniverseLoadState.Ready)?.universe
            ?: return@combine ServicesUiState(selectedKind = kind)
        val services = universe.services
            .filter { kind == null || it.kind == kind }
            .sortedWith(compareByDescending<ServiceStation> { it.rating }.thenBy { it.distanceLy })
        ServicesUiState(
            services = services,
            radio = universe.radio,
            weather = universe.weather,
            selectedKind = kind,
            totalCount = universe.services.size,
            averageWaitMinutes = if (universe.services.isEmpty()) {
                0
            } else {
                universe.services.map { it.waitMinutes }.average().toInt()
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ServicesUiState(),
    )

    fun selectKind(kind: ServiceKind?) {
        selectedKind.value = if (selectedKind.value == kind) null else kind
    }
}
