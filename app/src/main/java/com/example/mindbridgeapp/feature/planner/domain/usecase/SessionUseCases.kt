package com.example.mindbridgeapp.feature.planner.domain.usecase

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import com.example.mindbridgeapp.feature.planner.domain.model.StudySession
import com.example.mindbridgeapp.feature.planner.domain.repository.PlannerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetActiveSessionUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    operator fun invoke(userId: String): Flow<StudySession?> {
        return plannerRepository.getActiveSession(userId)
    }
}

class GetSessionByIdUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    operator fun invoke(userId: String, sessionId: String): Flow<StudySession?> {
        return plannerRepository.getSessionById(userId, sessionId)
    }
}

class GetStudyHistoryUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    operator fun invoke(userId: String): Flow<List<StudySession>> {
        return plannerRepository.getCompletedSessions(userId)
    }
}

class StartStudySessionUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(
        userId: String,
        taskId: String?,
        subjectId: String?,
        title: String,
        plannedDurationMinutes: Int,
        sessionType: SessionType
    ): Result<StudySession> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.startSession(
            userId = userId,
            taskId = taskId,
            subjectId = subjectId,
            title = title,
            plannedDurationMinutes = plannedDurationMinutes,
            sessionType = sessionType
        )
    }
}

class PauseSessionUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(userId: String, sessionId: String): Result<StudySession> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.pauseSession(userId, sessionId)
    }
}

class ResumeSessionUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(userId: String, sessionId: String): Result<StudySession> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.resumeSession(userId, sessionId)
    }
}

class FinishSessionUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(userId: String, sessionId: String): Result<StudySession> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.finishSession(userId, sessionId)
    }
}

class CancelSessionUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(userId: String, sessionId: String): Result<StudySession> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.cancelSession(userId, sessionId)
    }
}
