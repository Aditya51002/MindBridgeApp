package com.example.mindbridgeapp.feature.assessment.domain.usecase

import com.example.mindbridgeapp.feature.assessment.domain.model.Question
import com.example.mindbridgeapp.feature.assessment.domain.repository.AssessmentRepository
import javax.inject.Inject

class GetQuestionnaireUseCase @Inject constructor(
    private val assessmentRepository: AssessmentRepository
) {
    operator fun invoke(): List<Question> = assessmentRepository.getQuestions()
}
