package com.galaxymap.app.domain

import com.galaxymap.app.domain.navigation.EventAction
import com.galaxymap.app.domain.navigation.NavStatus
import com.galaxymap.app.domain.navigation.NavigationEngine
import com.galaxymap.app.domain.route.RoutePlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class NavigationEngineTest {

    private fun route() = RoutePlanner(testUniverse()).plan("earth", "target").first()
    private fun engine(events: List<com.galaxymap.app.data.model.CosmicEventDef> = emptyList()) =
        NavigationEngine(
            route = route(),
            events = events,
            settings = testSettings(),
            random = Random(7),
            startedAtMillis = 1_700_000_000_000L,
        )

    @Test
    fun simulationProgressesContinuouslyAndArrives() {
        val engine = engine()
        engine.update(1f)
        val first = engine.snapshot()
        assertTrue(first.progress > 0f)
        assertTrue(first.progress < 1f)
        assertEquals(NavStatus.RUNNING, first.status)

        repeat(400) { engine.update(1f) }
        val arrived = engine.snapshot()
        assertEquals(NavStatus.ARRIVED, arrived.status)
        assertEquals(1f, arrived.progress, 0.0001f)
        assertEquals(0, arrived.actualSecondsToArrival)
        assertTrue(arrived.eventLog.any { it.title.contains("抵达") })
    }

    @Test
    fun eventSlowsProgressAndDetourChangesDistanceAndEta() {
        val plain = engine()
        repeat(10) { plain.update(1f) }
        val plainProgress = plain.snapshot().progress

        val eventEngine = engine(listOf(testEvent()))
        eventEngine.update(1f)
        eventEngine.triggerEventForTesting(testEvent())
        val active = eventEngine.snapshot()
        assertNotNull(active.activeEvent)
        assertTrue(active.currentSpeedLyPerMinute < active.route.averageSpeedLyPerMinute)

        repeat(9) { eventEngine.update(1f) }
        val slowedProgress = eventEngine.snapshot().progress
        assertTrue(slowedProgress < plainProgress)

        val beforeDetour = eventEngine.snapshot()
        eventEngine.resolveEvent(EventAction.DETOUR)
        val afterDetour = eventEngine.snapshot()
        assertNull(afterDetour.activeEvent)
        assertEquals(1, afterDetour.detourCount)
        assertTrue(afterDetour.detourExtraLy > beforeDetour.detourExtraLy)
        assertTrue(afterDetour.remainingDistanceLy >= 0)
    }

    @Test
    fun waitAndContinueHaveDifferentRiskOutcomes() {
        val waitEngine = engine(listOf(testEvent()))
        waitEngine.triggerEventForTesting(testEvent())
        val riskBeforeWait = waitEngine.snapshot().riskLevel
        waitEngine.resolveEvent(EventAction.WAIT)
        val waitSnapshot = waitEngine.snapshot()
        assertEquals(NavStatus.WAITING, waitSnapshot.status)
        assertTrue(waitSnapshot.riskLevel <= riskBeforeWait)

        val continueEngine = engine(listOf(testEvent()))
        continueEngine.triggerEventForTesting(testEvent())
        val riskBeforeContinue = continueEngine.snapshot().riskLevel
        continueEngine.resolveEvent(EventAction.CONTINUE)
        val continueSnapshot = continueEngine.snapshot()
        assertTrue(continueSnapshot.riskLevel >= riskBeforeContinue)
    }

    @Test
    fun pauseStopsProgressButCanBeResumed() {
        val engine = engine()
        engine.update(2f)
        engine.togglePause()
        val before = engine.snapshot().progress
        repeat(5) { engine.update(1f) }
        assertEquals(before, engine.snapshot().progress, 0.0001f)
        engine.togglePause()
        engine.update(3f)
        assertTrue(engine.snapshot().progress > before)
    }

    @Test
    fun snapshotIsStableForUi() {
        val engine = engine()
        repeat(4) { engine.update(1f) }
        val state = engine.snapshot()
        assertNotNull(state.nextWaypoint)
        assertTrue(state.remainingDurationMinutes >= 0)
        assertTrue(state.etaEpochMillis > 1_700_000_000_000L)
        assertTrue(state.remainingDistanceLy in 0.0..(state.route.distanceLy + state.detourExtraLy + 0.001))
        assertTrue(state.progress in 0f..1f)
    }
}
