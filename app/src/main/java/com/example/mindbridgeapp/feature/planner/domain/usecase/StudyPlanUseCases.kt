package com.example.mindbridgeapp.feature.planner.domain.usecase

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlan
import com.example.mindbridgeapp.feature.planner.domain.repository.StudyPlanRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GenerateStudyPlanUseCase @Inject constructor(
    private val studyPlanRepository: StudyPlanRepository
) {
    suspend operator fun invoke(
        userId: String,
        studentRequirements: String,
        availabilityContext: String
    ): Result<GeneratedStudyPlan> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return studyPlanRepository.generateStudyPlan(userId, studentRequirements, availabilityContext)
    }
}

class AcceptStudyPlanUseCase @Inject constructor(
    private val studyPlanRepository: StudyPlanRepository
) {
    suspend operator fun invoke(userId: String, plan: GeneratedStudyPlan): Result<StudyPlan> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return studyPlanRepository.acceptStudyPlan(userId, plan)
    }
}

class RejectStudyPlanUseCase @Inject constructor(
    private val studyPlanRepository: StudyPlanRepository
) {
    suspend operator fun invoke(userId: String, planId: String): Result<Unit> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return studyPlanRepository.rejectStudyPlan(userId, planId)
    }
}
