package com.example.mindbridgeapp.feature.planner.domain.timer

import com.example.mindbridgeapp.feature.planner.domain.model.SessionStatus

data class TimerState(
    val remainingMillis: Long,
    val elapsedActiveMillis: Long,
    val totalPlannedMillis: Long,
    val progress: Float,
    val isFinished: Boolean
)

object TimerCalculator {

    fun calculateState(
        startedAt: Long,
        plannedDurationMinutes: Int,
        accumulatedPausedDurationMillis: Long,
        lastPausedAt: Long?,
        status: SessionStatus,
        currentTimeMillis: Long = System.currentTimeMillis()
    ): TimerState {
        val totalPlannedMillis = plannedDurationMinutes * 60 * 1000L

        val elapsedActiveMillis = when (status) {
            SessionStatus.RUNNING -> {
                val totalElapsed = (currentTimeMillis - startedAt).coerceAtLeast(0L)
                (totalElapsed - accumulatedPausedDurationMillis).coerceAtLeast(0L)
            }
            SessionStatus.PAUSED -> {
                val pauseTime = lastPausedAt ?: currentTimeMillis
                val totalElapsed = (pauseTime - startedAt).coerceAtLeast(0L)
                (totalElapsed - accumulatedPausedDurationMillis).coerceAtLeast(0L)
            }
            SessionStatus.COMPLETED, SessionStatus.CANCELLED -> totalPlannedMillis
            SessionStatus.NOT_STARTED -> 0L
        }

        val remainingMillis = (totalPlannedMillis - elapsedActiveMillis).coerceAtLeast(0L)
        val progress = if (totalPlannedMillis > 0) {
            (elapsedActiveMillis.toFloat() / totalPlannedMillis).coerceIn(0f, 1f)
        } else 0f

        val isFinished = remainingMillis == 0L || status == SessionStatus.COMPLETED

        return TimerState(
            remainingMillis = remainingMillis,
            elapsedActiveMillis = elapsedActiveMillis,
            totalPlannedMillis = totalPlannedMillis,
            progress = progress,
            isFinished = isFinished
        )
    }
}
