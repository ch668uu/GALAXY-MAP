package com.galaxymap.app.domain

import com.galaxymap.app.data.model.DestinationType
import com.galaxymap.app.domain.route.RoutePlanner
import com.galaxymap.app.domain.route.WaypointKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutePlannerTest {

    @Test
    fun generatesFiveDistinctTravelProfiles() {
        val routes = RoutePlanner(testUniverse()).plan("earth", "target")

        assertEquals(5, routes.size)
        assertEquals(
            setOf("recommended", "fastest", "safest", "economy", "scenic"),
            routes.map { it.profileId }.toSet(),
        )
        assertTrue(routes.all { it.distanceLy > 0.0 })
        assertTrue(routes.all { it.durationMinutes > 0 })
        assertTrue(routes.all { it.energyUnits > 0 })
        assertTrue(routes.all { it.path.size == 96 })
        assertTrue(routes.all { route -> route.waypoints.any { it.kind == WaypointKind.ARRIVE } })
    }

    @Test
    fun fastestIsQuickerButRiskierThanSafeRoute() {
        val routes = RoutePlanner(testUniverse()).plan("earth", "target")
        val fastest = routes.first { it.profileId == "fastest" }
        val safest = routes.first { it.profileId == "safest" }
        val recommended = routes.first { it.profileId == "recommended" }

        assertTrue(fastest.durationMinutes < recommended.durationMinutes)
        assertTrue(safest.riskLevel < fastest.riskLevel)
        assertTrue(safest.durationMinutes >= fastest.durationMinutes)
    }

    @Test
    fun economyUsesLeastEnergyAmongLongRangeProfiles() {
        val routes = RoutePlanner(testUniverse()).plan("earth", "target")
        val economy = routes.first { it.profileId == "economy" }
        val fastest = routes.first { it.profileId == "fastest" }
        val recommended = routes.first { it.profileId == "recommended" }

        assertTrue(economy.energyUnits < fastest.energyUnits)
        assertTrue(economy.energyUnits < recommended.energyUnits)
    }

    @Test
    fun sameOriginAndDestinationHasNoRoute() {
        val routes = RoutePlanner(testUniverse()).plan("earth", "earth")
        assertTrue(routes.isEmpty())
    }

    @Test
    fun pathAndWaypointsAreMonotonic() {
        val routes = RoutePlanner(testUniverse()).plan("earth", "target")
        val route = routes.first()
        assertTrue(route.waypoints.zipWithNext().all { (a, b) -> a.progress <= b.progress })
        assertEquals(1f, route.waypoints.last().progress, 0.0001f)
        assertTrue(route.waypoints.any { it.destinationId == "quiet" })
        assertEquals(DestinationType.PLANET, route.destination.type)
    }
}
