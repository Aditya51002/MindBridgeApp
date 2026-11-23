package com.example.mindbridgeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.mindbridgeapp.data.local.entity.AssessmentAnswerEntity
import com.example.mindbridgeapp.data.local.entity.AssessmentEntity
import com.example.mindbridgeapp.data.local.relation.AssessmentWithAnswers
import kotlinx.coroutines.flow.Flow

@Dao
interface AssessmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAssessment(assessment: AssessmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAnswers(answers: List<AssessmentAnswerEntity>)

    @Transaction
    fun insertAssessmentWithAnswers(
        assessment: AssessmentEntity,
        answers: List<AssessmentAnswerEntity>
    ) {
        insertAssessment(assessment)
        insertAnswers(answers)
    }

    @Transaction
    @Query("SELECT * FROM assessment_records WHERE id = :assessmentId AND userId = :userId LIMIT 1")
    fun getAssessmentWithAnswersById(assessmentId: String, userId: String): Flow<AssessmentWithAnswers?>

    @Transaction
    @Query("SELECT * FROM assessment_records WHERE userId = :userId ORDER BY completedAt DESC LIMIT 1")
    fun getLatestAssessmentForUser(userId: String): Flow<AssessmentWithAnswers?>

    @Transaction
    @Query("SELECT * FROM assessment_records WHERE userId = :userId ORDER BY completedAt DESC")
    fun getAssessmentHistoryForUser(userId: String): Flow<List<AssessmentWithAnswers>>
}
