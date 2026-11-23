package com.example.mindbridgeapp.feature.assessment.data.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.data.local.dao.AssessmentDao
import com.example.mindbridgeapp.data.local.entity.AssessmentAnswerEntity
import com.example.mindbridgeapp.data.local.entity.AssessmentEntity
import com.example.mindbridgeapp.feature.assessment.data.datasource.QuestionnaireProvider
import com.example.mindbridgeapp.feature.assessment.data.mapper.toDomain
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.assessment.domain.model.Question
import com.example.mindbridgeapp.feature.assessment.domain.repository.AssessmentRepository
import com.example.mindbridgeapp.feature.assessment.domain.scoring.StressScoringEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssessmentRepositoryImpl @Inject constructor(
    private val assessmentDao: AssessmentDao
) : AssessmentRepository {

    override fun getQuestions(): List<Question> = QuestionnaireProvider.questions

    override fun getLatestAssessment(userId: String): Flow<AssessmentResultDomain?> {
        return assessmentDao.getLatestAssessmentForUser(userId).map { it?.toDomain() }
    }

    override fun getAssessmentById(
        userId: String,
        assessmentId: String
    ): Flow<AssessmentResultDomain?> {
        return assessmentDao.getAssessmentWithAnswersById(assessmentId, userId).map { it?.toDomain() }
    }

    override fun getAssessmentHistory(userId: String): Flow<List<AssessmentResultDomain>> {
        return assessmentDao.getAssessmentHistoryForUser(userId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun submitAssessment(
        userId: String,
        answers: Map<String, Int>
    ): Result<AssessmentResultDomain> {
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val assessmentId = UUID.randomUUID().toString()

                val totalScore = StressScoringEngine.calculateTotalScore(answers)
                val category = StressScoringEngine.getCategoryForScore(totalScore)

                val assessmentEntity = AssessmentEntity(
                    id = assessmentId,
                    userId = userId,
                    totalScore = totalScore,
                    resultCategory = category.name,
                    completedAt = now,
                    createdAt = now
                )

                val answerEntities = answers.map { (questionId, score) ->
                    AssessmentAnswerEntity(
                        id = UUID.randomUUID().toString(),
                        assessmentId = assessmentId,
                        questionId = questionId,
                        selectedScore = score.coerceIn(1, 5)
                    )
                }

                assessmentDao.insertAssessmentWithAnswers(assessmentEntity, answerEntities)

                val domainResult = AssessmentResultDomain(
                    id = assessmentEntity.id,
                    userId = assessmentEntity.userId,
                    totalScore = totalScore,
                    category = category,
                    completedAt = now,
                    answers = answers,
                    recommendations = com.example.mindbridgeapp.feature.assessment.domain.recommendation.StressRecommendationEngine.generateRecommendations(answers)
                )

                Result.Success(domainResult)
            } catch (e: Exception) {
                Result.Error(e, "Failed to submit assessment: ${e.message}")
            }
        }
    }
}
