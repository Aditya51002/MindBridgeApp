package com.example.mindbridgeapp.feature.planner.domain.usecase

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.domain.repository.PlannerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSubjectsUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    operator fun invoke(userId: String): Flow<List<Subject>> {
        return plannerRepository.getSubjects(userId)
    }
}

class SaveSubjectUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(
        userId: String,
        name: String,
        description: String?,
        colorKey: String
    ): Result<Subject> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.saveSubject(userId, name, description, colorKey)
    }
}

class DeleteSubjectUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(userId: String, subjectId: String): Result<Unit> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.deleteSubject(userId, subjectId)
    }
}
