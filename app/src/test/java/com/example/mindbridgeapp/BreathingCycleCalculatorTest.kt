package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.relaxation.BreathingCycleCalculator
import com.example.mindbridgeapp.feature.relaxation.BreathingPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BreathingCycleCalculatorTest {

    @Test
    fun inhalePhase_expandsFromMinToMaxAndCountsDown() {
        val start = BreathingCycleCalculator.calculate(elapsedMillis = 0L, totalSessionSeconds = 120)
        assertEquals(BreathingPhase.INHALE, start.phase)
        assertEquals(4, start.phaseCountdownSeconds)
        assertEquals(120, start.remainingSessionSeconds)

        val mid = BreathingCycleCalculator.calculate(elapsedMillis = 2000L, totalSessionSeconds = 120)
        assertEquals(BreathingPhase.INHALE, mid.phase)
        assertEquals(2, mid.phaseCountdownSeconds)
        assertTrue(mid.circleScale > start.circleScale)
        assertTrue(mid.circleScale < 1.0f)
    }

    @Test
    fun holdPhase_staysAtMaxScaleAndCountsDown() {
        val holdStart = BreathingCycleCalculator.calculate(elapsedMillis = 4000L, totalSessionSeconds = 120)
        assertEquals(BreathingPhase.HOLD, holdStart.phase)
        assertEquals(4, holdStart.phaseCountdownSeconds)
        assertEquals(1.0f, holdStart.circleScale, 0.001f)

        val holdEnd = BreathingCycleCalculator.calculate(elapsedMillis = 7000L, totalSessionSeconds = 120)
        assertEquals(BreathingPhase.HOLD, holdEnd.phase)
        assertEquals(1, holdEnd.phaseCountdownSeconds)
        assertEquals(1.0f, holdEnd.circleScale, 0.001f)
    }

    @Test
    fun exhalePhase_contractsFromMaxToMinAndRepeatsCycle() {
        val exhaleMid = BreathingCycleCalculator.calculate(elapsedMillis = 10_000L, totalSessionSeconds = 120)
        assertEquals(BreathingPhase.EXHALE, exhaleMid.phase)
        assertEquals(2, exhaleMid.phaseCountdownSeconds)
        assertTrue(exhaleMid.circleScale < 1.0f)
        assertTrue(exhaleMid.circleScale > 0.56f)

        val nextCycle = BreathingCycleCalculator.calculate(elapsedMillis = 12_000L, totalSessionSeconds = 120)
        assertEquals(BreathingPhase.INHALE, nextCycle.phase)
        assertEquals(4, nextCycle.phaseCountdownSeconds)
        assertEquals(108, nextCycle.remainingSessionSeconds)
    }
}
