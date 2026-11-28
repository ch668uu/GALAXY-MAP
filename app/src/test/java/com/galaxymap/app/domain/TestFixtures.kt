package com.galaxymap.app.domain

import com.galaxymap.app.data.model.CosmicEventDef
import com.galaxymap.app.data.model.Destination
import com.galaxymap.app.data.model.DestinationType
import com.galaxymap.app.data.model.EventCategory
import com.galaxymap.app.data.model.EventFrequency
import com.galaxymap.app.data.model.GalaxyUniverse
import com.galaxymap.app.data.model.RouteProfileSeed
import com.galaxymap.app.data.model.SpaceCoord
import com.galaxymap.app.data.model.TravelMode
import com.galaxymap.app.data.model.UserSettings

fun testDestination(
    id: String,
    name: String,
    x: Float,
    y: Float,
    distanceFromEarthLy: Double,
    dangerLevel: Int = 2,
    type: DestinationType = DestinationType.PLANET,
): Destination = Destination(
    id = id,
    name = name,
    englishName = name,
    type = type,
    region = "测试星域",
    parentName = "测试银河",
    coordinateLabel = "TEST-$id",
    coord = SpaceCoord(x, y),
    distanceFromEarthLy = distanceFromEarthLy,
    dangerLevel = dangerLevel,
    rating = 4.5f,
    reviewCount = 100,
    summary = "测试目的地",
    description = "测试用目的地。",
    atmosphere = "测试大气",
    temperatureC = 20,
    gravityG = 1.0,
    civilizationLevel = "I 型",
    bestVisit = "全年",
    tier = 4,
)

fun testProfiles(): List<RouteProfileSeed> = listOf(
    RouteProfileSeed(
        id = "recommended",
        title = "推荐路线",
        mode = TravelMode.WARP,
        badge = "推荐",
        distanceFactor = 1.0f,
        speedLyPerMinute = 18f,
        energyPerLy = 1.8f,
        riskDelta = 0,
        color = "#68E4FF",
        description = "测试推荐路线",
        isRecommended = true,
    ),
    RouteProfileSeed(
        id = "fastest",
        title = "最快路线",
        mode = TravelMode.HYPERSPACE,
        badge = "最快",
        distanceFactor = 0.88f,
        speedLyPerMinute = 38f,
        energyPerLy = 3.4f,
        riskDelta = 1,
        color = "#FFB86B",
        description = "测试最快路线",
    ),
    RouteProfileSeed(
        id = "safest",
        title = "最安全路线",
        mode = TravelMode.SUBSPACE,
        badge = "安全",
        distanceFactor = 1.12f,
        speedLyPerMinute = 9f,
        energyPerLy = 2f,
        riskDelta = -2,
        color = "#7EF0B2",
        description = "测试安全路线",
    ),
    RouteProfileSeed(
        id = "economy",
        title = "最经济路线",
        mode = TravelMode.LINER,
        badge = "经济",
        distanceFactor = 1.05f,
        speedLyPerMinute = 6.5f,
        energyPerLy = 0.8f,
        riskDelta = 0,
        color = "#B69CFF",
        description = "测试经济路线",
    ),
    RouteProfileSeed(
        id = "scenic",
        title = "观光路线",
        mode = TravelMode.WARP,
        badge = "观光",
        distanceFactor = 1.3f,
        speedLyPerMinute = 12f,
        energyPerLy = 1.6f,
        riskDelta = 0,
        color = "#FF8FD8",
        description = "测试观光路线",
    ),
)

fun testUniverse(): GalaxyUniverse {
    val origin = testDestination("earth", "地球", 100f, 100f, 0.0, 1)
    val destination = testDestination("target", "测试星", 700f, 500f, 400.0, 4)
    val quietStar = testDestination("quiet", "安静星", 450f, 350f, 180.0, 1, DestinationType.STAR)
    return GalaxyUniverse(
        destinations = listOf(origin, destination, quietStar),
        regions = emptyList(),
        lanes = emptyList(),
        routeProfiles = testProfiles(),
        events = listOf(testEvent()),
        services = emptyList(),
        radio = emptyList(),
        weather = emptyList(),
    )
}

fun testEvent(): CosmicEventDef = CosmicEventDef(
    id = "test-event",
    title = "测试等离子风暴",
    category = EventCategory.NATURAL,
    severity = 4,
    message = "前方检测到测试风暴。",
    detail = "这是一条测试事件。",
    advice = "建议绕行。",
    visualEffect = "storm",
    durationSeconds = 20,
    speedFactor = 0.5f,
    recommendedAction = "DETOUR",
    riskLabel = "高",
    delayMinutes = 8,
    extraLy = 3.4f,
)

fun testSettings(): UserSettings = UserSettings(
    voiceEnabled = false,
    autoReroute = false,
    eventFrequency = EventFrequency.LOW,
    speedMultiplier = 1f,
)
