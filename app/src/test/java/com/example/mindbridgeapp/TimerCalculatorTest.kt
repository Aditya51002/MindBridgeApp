package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.planner.domain.model.SessionStatus
import com.example.mindbridgeapp.feature.planner.domain.timer.TimerCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerCalculatorTest {

    @Test
    fun timerCalculator_runningSession_calculatesCorrectRemainingTime() {
        val startedAt = 1000000000000L
        val currentTime = startedAt + (10 * 60 * 1000L) // 10 minutes elapsed
        val plannedDurationMinutes = 25

        val state = TimerCalculator.calculateState(
            startedAt = startedAt,
            plannedDurationMinutes = plannedDurationMinutes,
            accumulatedPausedDurationMillis = 0L,
            lastPausedAt = null,
            status = SessionStatus.RUNNING,
            currentTimeMillis = currentTime
        )

        assertEquals(15 * 60 * 1000L, state.remainingMillis)
        assertEquals(10 * 60 * 1000L, state.elapsedActiveMillis)
        assertFalse(state.isFinished)
    }

    @Test
    fun timerCalculator_pausedSession_excludesPausedDuration() {
        val startedAt = 1000000000000L
        val pauseAt = startedAt + (15 * 60 * 1000L) // Paused after 15 mins active
        val currentTime = pauseAt + (30 * 60 * 1000L) // 30 minutes later while still paused

        val state = TimerCalculator.calculateState(
            startedAt = startedAt,
            plannedDurationMinutes = 25,
            accumulatedPausedDurationMillis = 0L,
            lastPausedAt = pauseAt,
            status = SessionStatus.PAUSED,
            currentTimeMillis = currentTime
        )

        assertEquals(10 * 60 * 1000L, state.remainingMillis)
        assertEquals(15 * 60 * 1000L, state.elapsedActiveMillis)
    }

    @Test
    fun timerCalculator_completedSession_returnsFinishedState() {
        val startedAt = 1000000000000L

        val state = TimerCalculator.calculateState(
            startedAt = startedAt,
            plannedDurationMinutes = 25,
            accumulatedPausedDurationMillis = 0L,
            lastPausedAt = null,
            status = SessionStatus.COMPLETED
        )

        assertEquals(0L, state.remainingMillis)
        assertTrue(state.isFinished)
    }
}
