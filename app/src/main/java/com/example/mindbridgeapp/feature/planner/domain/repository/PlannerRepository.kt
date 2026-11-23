package com.example.mindbridgeapp.feature.planner.domain.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import com.example.mindbridgeapp.feature.planner.domain.model.StudySession
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow

interface PlannerRepository {
    // Subject Operations
    fun getSubjects(userId: String): Flow<List<Subject>>
    suspend fun saveSubject(userId: String, name: String, description: String?, colorKey: String): Result<Subject>
    suspend fun deleteSubject(userId: String, subjectId: String): Result<Unit>

    // Task Operations
    fun getTasksForDate(userId: String, date: String): Flow<List<StudyTask>>
    fun getTasksForDateRange(userId: String, startDate: String, endDate: String): Flow<List<StudyTask>>
    fun getTaskById(userId: String, taskId: String): Flow<StudyTask?>
    suspend fun saveTask(
        userId: String,
        taskId: String?,
        subjectId: String?,
        title: String,
        description: String?,
        scheduledDate: String,
        startTime: String?,
        estimatedDurationMinutes: Int,
        priority: TaskPriority
    ): Result<StudyTask>
    suspend fun updateTaskStatus(userId: String, taskId: String, status: TaskStatus): Result<Unit>
    suspend fun deleteTask(userId: String, taskId: String): Result<Unit>

    // Session Operations
    fun getActiveSession(userId: String): Flow<StudySession?>
    fun getSessionById(userId: String, sessionId: String): Flow<StudySession?>
    fun getCompletedSessions(userId: String): Flow<List<StudySession>>
    suspend fun startSession(
        userId: String,
        taskId: String?,
        subjectId: String?,
        title: String,
        plannedDurationMinutes: Int,
        sessionType: SessionType
    ): Result<StudySession>
    suspend fun pauseSession(userId: String, sessionId: String): Result<StudySession>
    suspend fun resumeSession(userId: String, sessionId: String): Result<StudySession>
    suspend fun finishSession(userId: String, sessionId: String): Result<StudySession>
    suspend fun cancelSession(userId: String, sessionId: String): Result<StudySession>
}
