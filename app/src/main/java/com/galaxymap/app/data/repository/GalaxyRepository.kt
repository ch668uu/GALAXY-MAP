package com.galaxymap.app.data.repository

import android.content.Context
import com.galaxymap.app.data.model.CosmicEventDef
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.DestinationCatalog
import com.galaxymap.app.data.model.EventCatalog
import com.galaxymap.app.data.model.GalaxyUniverse
import com.galaxymap.app.data.model.MapRegion
import com.galaxymap.app.data.model.RadioCatalog
import com.galaxymap.app.data.model.RegionCatalog
import com.galaxymap.app.data.model.RouteProfileCatalog
import com.galaxymap.app.data.model.RouteProfileSeed
import com.galaxymap.app.data.model.ServiceCatalog
import com.galaxymap.app.data.model.ServiceStation
import com.galaxymap.app.data.model.StarLane
import com.galaxymap.app.data.model.StarLaneCatalog
import com.galaxymap.app.data.model.WeatherCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

sealed interface UniverseLoadState {
    data object Loading : UniverseLoadState

    data class Ready(val universe: GalaxyUniverse) : UniverseLoadState

    data class Error(val message: String) : UniverseLoadState
}

/**
 * Read-only catalog repository backed by bundled JSON. No network or database is needed.
 */
class GalaxyRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val loadMutex = Mutex()
    private val _state = MutableStateFlow<UniverseLoadState>(UniverseLoadState.Loading)
    val state: StateFlow<UniverseLoadState> = _state.asStateFlow()

    suspend fun ensureLoaded() {
        if (_state.value is UniverseLoadState.Ready) return
        loadMutex.withLock {
            if (_state.value is UniverseLoadState.Ready) return
            _state.value = UniverseLoadState.Loading
            _state.value = try {
                withContext(Dispatchers.IO) {
                    UniverseLoadState.Ready(readUniverse())
                }
            } catch (t: Throwable) {
                UniverseLoadState.Error(t.message ?: "星际星图解析失败")
            }
        }
    }

    fun universeOrNull(): GalaxyUniverse? = (_state.value as? UniverseLoadState.Ready)?.universe

    fun requireUniverse(): GalaxyUniverse = universeOrNull()
        ?: error("星图尚未加载完成")

    fun destination(id: String?): Destination? = universeOrNull()?.destination(id)

    fun eventsForRisk(risk: Int): List<CosmicEventDef> {
        val events = universeOrNull()?.events.orEmpty()
        return events.filter { it.severity <= (risk + 2).coerceIn(2, 5) }
    }

    private fun readUniverse(): GalaxyUniverse {
        val destinations = readAsset<DestinationCatalog>("destinations.json").items
        val regions = readAsset<RegionCatalog>("regions.json").items
        val lanes = readAsset<StarLaneCatalog>("star_lanes.json").items
        val profiles = readAsset<RouteProfileCatalog>("route_profiles.json").profiles
        val events = readAsset<EventCatalog>("events.json").items
        val services = readAsset<ServiceCatalog>("services.json").items
        val radio = readAsset<RadioCatalog>("radio.json").segments
        val weather = readAsset<WeatherCatalog>("weather.json").reports

        require(destinations.isNotEmpty()) { "目的地数据为空" }
        require(profiles.isNotEmpty()) { "航行方式数据为空" }
        require(regions.isNotEmpty()) { "星域图层数据为空" }
        require(lanes.isNotEmpty()) { "航道数据为空" }
        require(events.isNotEmpty()) { "宇宙事件数据为空" }

        validate(destinations, regions, lanes, profiles, services)

        return GalaxyUniverse(
            destinations = destinations,
            regions = regions,
            lanes = lanes,
            routeProfiles = profiles,
            events = events,
            services = services,
            radio = radio,
            weather = weather,
        )
    }

    private fun validate(
        destinations: List<Destination>,
        regions: List<MapRegion>,
        lanes: List<StarLane>,
        profiles: List<RouteProfileSeed>,
        services: List<ServiceStation>,
    ) {
        val ids = destinations.map { it.id }.toSet()
        require(ids.size == destinations.size) { "目的地 ID 重复" }
        require(regions.all { it.radius > 0f }) { "星域半径无效" }
        lanes.forEach { lane ->
            require(lane.fromId in ids && lane.toId in ids) {
                "航道 ${lane.id} 引用了不存在的目的地"
            }
        }
        services.forEach { service ->
            require(service.destinationId in ids) {
                "服务区 ${service.id} 引用了不存在的目的地"
            }
        }
        require(profiles.map { it.id }.toSet().size == profiles.size) { "路线模板 ID 重复" }
    }

    private inline fun <reified T> readAsset(fileName: String): T {
        val text = context.assets.open("data/$fileName")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        return json.decodeFromString(text)
    }
}
