package com.example.mindbridgeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.mindbridgeapp.data.local.entity.StudyPlanEntity
import com.example.mindbridgeapp.data.local.entity.StudyTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class StudyPlanDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract fun insertStudyPlan(studyPlan: StudyPlanEntity): Long

    @Update
    abstract fun updateStudyPlan(studyPlan: StudyPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insertStudyTasks(tasks: List<StudyTaskEntity>)

    @Query("SELECT * FROM study_plans WHERE id = :planId AND userId = :userId LIMIT 1")
    abstract fun getStudyPlanById(planId: String, userId: String): Flow<StudyPlanEntity?>

    @Query("SELECT * FROM study_plans WHERE userId = :userId ORDER BY createdAt DESC")
    abstract fun getStudyPlansForUser(userId: String): Flow<List<StudyPlanEntity>>

    @Query("DELETE FROM study_plans WHERE id = :planId AND userId = :userId")
    abstract fun deleteStudyPlan(planId: String, userId: String)

    @Transaction
    open fun acceptPlan(plan: StudyPlanEntity, tasks: List<StudyTaskEntity>): Boolean {
        val rowId = insertStudyPlan(plan)
        if (rowId == -1L) {
            // Already exists and was ignored
            return false
        }
        insertStudyTasks(tasks)
        return true
    }
}
