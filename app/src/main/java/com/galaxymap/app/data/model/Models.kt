package com.galaxymap.app.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class DestinationType {
    SUPERCLUSTER,
    GALAXY,
    NEBULA,
    STAR,
    PLANET,
    MOON,
    STATION,
    RELIC,
    TRADE,
    TOURIST,
    DANGER,
}

val DestinationType.displayName: String
    get() = when (this) {
        DestinationType.SUPERCLUSTER -> "超星系团"
        DestinationType.GALAXY -> "星系"
        DestinationType.NEBULA -> "星云"
        DestinationType.STAR -> "恒星"
        DestinationType.PLANET -> "行星"
        DestinationType.MOON -> "卫星"
        DestinationType.STATION -> "空间站"
        DestinationType.RELIC -> "文明遗迹"
        DestinationType.TRADE -> "贸易中心"
        DestinationType.TOURIST -> "旅游景点"
        DestinationType.DANGER -> "危险区域"
    }

@Serializable
enum class TravelMode {
    WARP,
    HYPERSPACE,
    WORMHOLE,
    SUBSPACE,
    LINER,
}

val TravelMode.displayName: String
    get() = when (this) {
        TravelMode.WARP -> "常规曲速航行"
        TravelMode.HYPERSPACE -> "超空间跃迁"
        TravelMode.WORMHOLE -> "虫洞穿越"
        TravelMode.SUBSPACE -> "亚空间航行"
        TravelMode.LINER -> "星际客运航线"
    }

val TravelMode.shortName: String
    get() = when (this) {
        TravelMode.WARP -> "曲速"
        TravelMode.HYPERSPACE -> "跃迁"
        TravelMode.WORMHOLE -> "虫洞"
        TravelMode.SUBSPACE -> "亚空间"
        TravelMode.LINER -> "客运"
    }

val TravelMode.energyProfile: String
    get() = when (this) {
        TravelMode.WARP -> "反物质曲速引擎"
        TravelMode.HYPERSPACE -> "高维折跃阵列"
        TravelMode.WORMHOLE -> "人工虫洞锚定"
        TravelMode.SUBSPACE -> "引力波帆"
        TravelMode.LINER -> "聚变冲压巡航"
    }

@Serializable
data class SpaceCoord(
    val x: Float,
    val y: Float,
)

@Serializable
data class Destination(
    val id: String,
    val name: String,
    val englishName: String = "",
    val type: DestinationType,
    val region: String,
    val parentName: String = "",
    val coordinateLabel: String,
    val coord: SpaceCoord,
    val distanceFromEarthLy: Double,
    val dangerLevel: Int,
    val rating: Float,
    val reviewCount: Int,
    val summary: String,
    val description: String,
    val atmosphere: String,
    val temperatureC: Int,
    val gravityG: Double,
    val civilizationLevel: String,
    val bestVisit: String,
    val recommendedMode: TravelMode = TravelMode.WARP,
    val facilities: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val accentStart: String = "#68E4FF",
    val accentEnd: String = "#7B61FF",
    val visual: String = "planet",
    val tier: Int = 4,
    val discovered: Boolean = true,
    val featured: Boolean = false,
    val honor: String = "",
)

@Serializable
data class DestinationCatalog(
    val version: Int = 1,
    val items: List<Destination> = emptyList(),
)

@Serializable
enum class RegionKind {
    SAFE,
    LANE,
    UNKNOWN,
    DANGER,
    NEBULA,
    VOID,
}

@Serializable
data class MapRegion(
    val id: String,
    val name: String,
    val kind: RegionKind,
    val center: SpaceCoord,
    val radius: Float,
    val color: String,
    val description: String,
    val showLabelFromZoom: Float = 0.2f,
)

@Serializable
data class RegionCatalog(
    val items: List<MapRegion> = emptyList(),
)

@Serializable
data class StarLane(
    val id: String,
    val name: String,
    val fromId: String,
    val toId: String,
    val kind: String = "民用航道",
    val traffic: String = "正常",
    val color: String = "#4DD9FF",
)

@Serializable
data class StarLaneCatalog(
    val items: List<StarLane> = emptyList(),
)

@Serializable
data class RouteProfileSeed(
    val id: String,
    val title: String,
    val mode: TravelMode,
    val badge: String,
    val distanceFactor: Float,
    val speedLyPerMinute: Float,
    val energyPerLy: Float,
    val riskDelta: Int,
    val color: String,
    val description: String,
    val highlights: List<String> = emptyList(),
    val anomalies: List<String> = emptyList(),
    val isRecommended: Boolean = false,
)

@Serializable
data class RouteProfileCatalog(
    val profiles: List<RouteProfileSeed> = emptyList(),
)

@Serializable
enum class EventCategory {
    NATURAL,
    TRAFFIC,
    COMEDY,
}

val EventCategory.displayName: String
    get() = when (this) {
        EventCategory.NATURAL -> "自然异常"
        EventCategory.TRAFFIC -> "航道事件"
        EventCategory.COMEDY -> "星际趣闻"
    }

@Serializable
data class CosmicEventDef(
    val id: String,
    val title: String,
    val category: EventCategory,
    val severity: Int,
    val message: String,
    val detail: String,
    val advice: String,
    val visualEffect: String,
    val durationSeconds: Int = 18,
    val speedFactor: Float = 0.6f,
    val recommendedAction: String = "DETOUR",
    val riskLabel: String = "中",
    val delayMinutes: Int = 8,
    val extraLy: Float = 3.4f,
)

@Serializable
data class EventCatalog(
    val items: List<CosmicEventDef> = emptyList(),
)

@Serializable
enum class ServiceKind {
    STATION,
    FUEL,
    REPAIR,
    DINING,
    TRADE,
}

val ServiceKind.displayName: String
    get() = when (this) {
        ServiceKind.STATION -> "综合空间站"
        ServiceKind.FUEL -> "燃料补给"
        ServiceKind.REPAIR -> "维修船坞"
        ServiceKind.DINING -> "星际餐厅"
        ServiceKind.TRADE -> "贸易中心"
    }

@Serializable
data class ServiceStation(
    val id: String,
    val name: String,
    val kind: ServiceKind,
    val destinationId: String,
    val region: String,
    val distanceLy: Double,
    val status: String,
    val rating: Float,
    val waitMinutes: Int,
    val priceIndex: Float,
    val services: List<String>,
    val description: String,
    val accent: String = "#68E4FF",
)

@Serializable
data class ServiceCatalog(
    val items: List<ServiceStation> = emptyList(),
)

@Serializable
data class RadioSegment(
    val id: String,
    val title: String,
    val host: String,
    val summary: String,
    val content: String,
    val durationMinutes: Int,
    val tag: String,
    val accent: String = "#68E4FF",
)

@Serializable
data class RadioCatalog(
    val segments: List<RadioSegment> = emptyList(),
)

@Serializable
data class WeatherReport(
    val id: String,
    val region: String,
    val condition: String,
    val description: String,
    val temperatureK: Int,
    val solarWind: String,
    val visibility: String,
    val risk: Int,
    val updated: String,
    val accent: String = "#68E4FF",
)

@Serializable
data class WeatherCatalog(
    val reports: List<WeatherReport> = emptyList(),
)

@Serializable
data class HistoryEntry(
    val id: String,
    val originName: String,
    val destinationName: String,
    val destinationId: String,
    val distanceLy: Double,
    val mode: TravelMode,
    val routeTitle: String,
    val finishedAtMillis: Long,
    val eventCount: Int = 0,
)

@Serializable
enum class EventFrequency {
    LOW,
    NORMAL,
    HIGH,
}

@Serializable
data class UserSettings(
    val voiceEnabled: Boolean = true,
    val autoReroute: Boolean = true,
    val showDangerLayer: Boolean = true,
    val showLabels: Boolean = true,
    val eventFrequency: EventFrequency = EventFrequency.NORMAL,
    val speedMultiplier: Float = 1f,
    val voiceRate: Float = 0.92f,
)

@Serializable
data class UserData(
    val favorites: Set<String> = emptySet(),
    val history: List<HistoryEntry> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val totalDistanceLy: Double = 0.0,
    val navigationCount: Int = 0,
    val settings: UserSettings = UserSettings(),
)

data class GalaxyUniverse(
    val destinations: List<Destination>,
    val regions: List<MapRegion>,
    val lanes: List<StarLane>,
    val routeProfiles: List<RouteProfileSeed>,
    val events: List<CosmicEventDef>,
    val services: List<ServiceStation>,
    val radio: List<RadioSegment>,
    val weather: List<WeatherReport>,
) {
    private val byId = destinations.associateBy { it.id }

    fun destination(id: String?): Destination? = id?.let(byId::get)

    fun search(query: String, type: DestinationType? = null): List<Destination> {
        val trimmed = query.trim()
        val source = if (type == null) destinations else destinations.filter { it.type == type }
        if (trimmed.isBlank()) {
            return source.sortedByDescending { it.featured }
        }
        val lower = trimmed.lowercase()
        return source
            .map { destination ->
                val nameMatch = destination.name.lowercase().contains(lower)
                val englishMatch = destination.englishName.lowercase().contains(lower)
                val tagsMatch = destination.tags.any { it.lowercase().contains(lower) }
                val regionMatch = destination.region.lowercase().contains(lower)
                val score = when {
                    destination.name == trimmed -> 100
                    destination.name.lowercase().startsWith(lower) -> 80
                    nameMatch -> 60
                    englishMatch -> 45
                    tagsMatch -> 30
                    regionMatch -> 20
                    else -> 0
                }
                destination to score
            }
            .filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<Destination, Int>> { it.second }.thenBy { it.first.name })
            .map { it.first }
    }

    fun hotDestinations(): List<Destination> = destinations
        .filter { it.featured }
        .sortedByDescending { it.rating }
}
