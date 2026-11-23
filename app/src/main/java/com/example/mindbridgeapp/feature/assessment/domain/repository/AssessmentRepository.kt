package com.example.mindbridgeapp.feature.assessment.domain.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.assessment.domain.model.Question
import kotlinx.coroutines.flow.Flow

interface AssessmentRepository {
    fun getQuestions(): List<Question>
    fun getLatestAssessment(userId: String): Flow<AssessmentResultDomain?>
    fun getAssessmentById(userId: String, assessmentId: String): Flow<AssessmentResultDomain?>
    fun getAssessmentHistory(userId: String): Flow<List<AssessmentResultDomain>>
    suspend fun submitAssessment(userId: String, answers: Map<String, Int>): Result<AssessmentResultDomain>
}
