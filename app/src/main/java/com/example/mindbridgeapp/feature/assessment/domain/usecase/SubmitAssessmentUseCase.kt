package com.example.mindbridgeapp.feature.assessment.domain.usecase

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.assessment.domain.repository.AssessmentRepository
import javax.inject.Inject

class SubmitAssessmentUseCase @Inject constructor(
    private val assessmentRepository: AssessmentRepository
) {
    suspend operator fun invoke(userId: String, answers: Map<String, Int>): Result<AssessmentResultDomain> {
        if (userId.isBlank()) {
            return Result.Error(message = "User must be authenticated to submit assessment.")
        }
        val questions = assessmentRepository.getQuestions()
        if (answers.size < questions.size) {
            val missingCount = questions.size - answers.size
            return Result.Error(message = "Please answer all $missingCount remaining questions before submitting.")
        }
        return assessmentRepository.submitAssessment(userId, answers)
    }
}
