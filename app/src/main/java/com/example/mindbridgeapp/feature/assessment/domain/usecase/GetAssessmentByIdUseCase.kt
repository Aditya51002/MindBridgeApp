package com.example.mindbridgeapp.feature.assessment.domain.usecase

import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.assessment.domain.repository.AssessmentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAssessmentByIdUseCase @Inject constructor(
    private val assessmentRepository: AssessmentRepository
) {
    operator fun invoke(userId: String, assessmentId: String): Flow<AssessmentResultDomain?> {
        return assessmentRepository.getAssessmentById(userId, assessmentId)
    }
}
