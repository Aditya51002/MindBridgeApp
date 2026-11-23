package com.example.mindbridgeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mindbridgeapp.data.local.entity.StudySessionEntity
import com.example.mindbridgeapp.data.local.entity.StudyTaskEntity
import com.example.mindbridgeapp.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannerDao {

    // Subject operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSubject(subject: SubjectEntity)

    @Update
    fun updateSubject(subject: SubjectEntity)

    @Query("DELETE FROM subjects WHERE id = :subjectId AND userId = :userId")
    fun deleteSubject(subjectId: String, userId: String)

    @Query("SELECT * FROM subjects WHERE userId = :userId ORDER BY name ASC")
    fun getSubjectsForUser(userId: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE id = :subjectId AND userId = :userId LIMIT 1")
    fun getSubjectById(subjectId: String, userId: String): Flow<SubjectEntity?>

    // Task operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTask(task: StudyTaskEntity)

    @Update
    fun updateTask(task: StudyTaskEntity)

    @Query("DELETE FROM study_tasks WHERE id = :taskId AND userId = :userId")
    fun deleteTask(taskId: String, userId: String)

    @Query("SELECT * FROM study_tasks WHERE id = :taskId AND userId = :userId LIMIT 1")
    fun getTaskById(taskId: String, userId: String): Flow<StudyTaskEntity?>

    @Query("SELECT * FROM study_tasks WHERE userId = :userId AND scheduledDate = :scheduledDate ORDER BY priority DESC, createdAt ASC")
    fun getTasksForDate(userId: String, scheduledDate: String): Flow<List<StudyTaskEntity>>

    @Query("SELECT * FROM study_tasks WHERE userId = :userId AND scheduledDate BETWEEN :startDate AND :endDate ORDER BY scheduledDate ASC, priority DESC")
    fun getTasksForDateRange(userId: String, startDate: String, endDate: String): Flow<List<StudyTaskEntity>>

    @Query("SELECT * FROM study_tasks WHERE userId = :userId AND subjectId = :subjectId ORDER BY scheduledDate DESC")
    fun getTasksForSubject(userId: String, subjectId: String): Flow<List<StudyTaskEntity>>

    @Query("SELECT * FROM study_tasks WHERE userId = :userId ORDER BY scheduledDate DESC")
    fun getAllTasksForUser(userId: String): Flow<List<StudyTaskEntity>>

    // Session operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSession(session: StudySessionEntity)

    @Update
    fun updateSession(session: StudySessionEntity)

    @Query("SELECT * FROM study_sessions WHERE id = :sessionId AND userId = :userId LIMIT 1")
    fun getSessionById(sessionId: String, userId: String): Flow<StudySessionEntity?>

    @Query("SELECT * FROM study_sessions WHERE userId = :userId AND (status = 'RUNNING' OR status = 'PAUSED') ORDER BY startedAt DESC LIMIT 1")
    fun getActiveSessionForUser(userId: String): Flow<StudySessionEntity?>

    @Query("SELECT * FROM study_sessions WHERE userId = :userId AND status = 'COMPLETED' ORDER BY startedAt DESC")
    fun getCompletedSessionsForUser(userId: String): Flow<List<StudySessionEntity>>
}
