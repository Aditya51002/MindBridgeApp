package com.example.mindbridgeapp.feature.planner.data.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.core.sync.RemoteStudyTaskDto
import com.example.mindbridgeapp.core.sync.SyncRepository
import com.example.mindbridgeapp.data.local.dao.PlannerDao
import com.example.mindbridgeapp.data.local.entity.StudySessionEntity
import com.example.mindbridgeapp.data.local.entity.StudyTaskEntity
import com.example.mindbridgeapp.data.local.entity.SubjectEntity
import com.example.mindbridgeapp.feature.planner.data.mapper.toDomain
import com.example.mindbridgeapp.feature.planner.data.mapper.toEntity
import com.example.mindbridgeapp.feature.planner.domain.model.SessionStatus
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import com.example.mindbridgeapp.feature.planner.domain.model.StudySession
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.model.TaskStatus
import com.example.mindbridgeapp.feature.planner.domain.repository.PlannerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlannerRepositoryImpl @Inject constructor(
    private val plannerDao: PlannerDao,
    private val syncRepository: SyncRepository,
    private val json: Json
) : PlannerRepository {

    override fun getSubjects(userId: String): Flow<List<Subject>> {
        return plannerDao.getSubjectsForUser(userId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveSubject(
        userId: String,
        name: String,
        description: String?,
        colorKey: String
    ): Result<Subject> {
        return withContext(Dispatchers.IO) {
            try {
                if (name.isBlank()) {
                    return@withContext Result.Error(message = "Subject name cannot be empty.")
                }
                val now = System.currentTimeMillis()
                val subject = Subject(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    name = name.trim(),
                    description = description?.trim(),
                    colorKey = colorKey,
                    createdAt = now,
                    updatedAt = now
                )
                plannerDao.insertSubject(subject.toEntity())
                Result.Success(subject)
            } catch (e: Exception) {
                Result.Error(e, "Failed to save subject: ${e.message}")
            }
        }
    }

    override suspend fun deleteSubject(userId: String, subjectId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                plannerDao.deleteSubject(subjectId, userId)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e, "Failed to delete subject: ${e.message}")
            }
        }
    }

    override fun getTasksForDate(userId: String, date: String): Flow<List<StudyTask>> {
        return combine(
            plannerDao.getTasksForDate(userId, date),
            plannerDao.getSubjectsForUser(userId)
        ) { tasks, subjects ->
            val subjectMap = subjects.associateBy { it.id }
            tasks.map { it.toDomain(subjectMap) }
        }
    }

    override fun getTasksForDateRange(
        userId: String,
        startDate: String,
        endDate: String
    ): Flow<List<StudyTask>> {
        return combine(
            plannerDao.getTasksForDateRange(userId, startDate, endDate),
            plannerDao.getSubjectsForUser(userId)
        ) { tasks, subjects ->
            val subjectMap = subjects.associateBy { it.id }
            tasks.map { it.toDomain(subjectMap) }
        }
    }

    override fun getTaskById(userId: String, taskId: String): Flow<StudyTask?> {
        return combine(
            plannerDao.getTaskById(taskId, userId),
            plannerDao.getSubjectsForUser(userId)
        ) { task, subjects ->
            task?.toDomain(subjects.associateBy { it.id })
        }
    }

    override suspend fun saveTask(
        userId: String,
        taskId: String?,
        subjectId: String?,
        title: String,
        description: String?,
        scheduledDate: String,
        startTime: String?,
        estimatedDurationMinutes: Int,
        priority: TaskPriority
    ): Result<StudyTask> {
        return withContext(Dispatchers.IO) {
            try {
                if (title.isBlank()) {
                    return@withContext Result.Error(message = "Task title cannot be empty.")
                }
                if (estimatedDurationMinutes <= 0) {
                    return@withContext Result.Error(message = "Estimated duration must be positive.")
                }

                val now = System.currentTimeMillis()
                val id = taskId ?: UUID.randomUUID().toString()

                val task = StudyTask(
                    id = id,
                    userId = userId,
                    subjectId = subjectId,
                    title = title.trim(),
                    description = description?.trim(),
                    scheduledDate = scheduledDate,
                    startTime = startTime,
                    estimatedDurationMinutes = estimatedDurationMinutes,
                    priority = priority,
                    status = TaskStatus.PENDING,
                    createdAt = now,
                    updatedAt = now
                )

                val entity = task.toEntity()
                plannerDao.insertTask(entity)
                syncRepository.enqueueChange(
                    userId = userId,
                    entityType = "STUDY_TASK",
                    entityId = entity.id,
                    operation = if (taskId != null) "UPDATE" else "CREATE",
                    payloadJson = json.encodeToString(entity.toSyncDto(isDeleted = false)),
                    clientUpdatedAt = now
                )
                Result.Success(task)
            } catch (e: Exception) {
                Result.Error(e, "Failed to save task: ${e.message}")
            }
        }
    }

    override suspend fun updateTaskStatus(
        userId: String,
        taskId: String,
        status: TaskStatus
    ): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val existing = plannerDao.getTaskById(taskId, userId).first()
                    ?: return@withContext Result.Error(message = "Task not found.")

                val now = System.currentTimeMillis()
                val updated = existing.copy(
                    status = status.name,
                    updatedAt = now,
                    completedAt = if (status == TaskStatus.COMPLETED) now else null
                )

                plannerDao.updateTask(updated)
                syncRepository.enqueueChange(
                    userId = userId,
                    entityType = "STUDY_TASK",
                    entityId = updated.id,
                    operation = "UPDATE",
                    payloadJson = json.encodeToString(updated.toSyncDto(isDeleted = false)),
                    clientUpdatedAt = now
                )
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e, "Failed to update task status: ${e.message}")
            }
        }
    }

    override suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val existing = plannerDao.getTaskById(taskId, userId).first()
                plannerDao.deleteTask(taskId, userId)
                if (existing != null) {
                    val now = System.currentTimeMillis()
                    syncRepository.enqueueChange(
                        userId = userId,
                        entityType = "STUDY_TASK",
                        entityId = existing.id,
                        operation = "DELETE",
                        payloadJson = json.encodeToString(existing.copy(updatedAt = now).toSyncDto(isDeleted = true)),
                        clientUpdatedAt = now
                    )
                }
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e, "Failed to delete task: ${e.message}")
            }
        }
    }

    override fun getActiveSession(userId: String): Flow<StudySession?> {
        return plannerDao.getActiveSessionForUser(userId).map { it?.toDomain() }
    }

    override fun getSessionById(userId: String, sessionId: String): Flow<StudySession?> {
        return plannerDao.getSessionById(sessionId, userId).map { it?.toDomain() }
    }

    override fun getCompletedSessions(userId: String): Flow<List<StudySession>> {
        return plannerDao.getCompletedSessionsForUser(userId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun startSession(
        userId: String,
        taskId: String?,
        subjectId: String?,
        title: String,
        plannedDurationMinutes: Int,
        sessionType: SessionType
    ): Result<StudySession> {
        return withContext(Dispatchers.IO) {
            try {
                val active = plannerDao.getActiveSessionForUser(userId).first()
                if (active != null) {
                    return@withContext Result.Error(message = "You already have an active study session in progress.")
                }

                val now = System.currentTimeMillis()
                val session = StudySession(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    taskId = taskId,
                    subjectId = subjectId,
                    title = title,
                    startedAt = now,
                    plannedDurationMinutes = plannedDurationMinutes,
                    accumulatedPausedDurationMillis = 0L,
                    lastPausedAt = null,
                    endedAt = null,
                    actualFocusDurationMillis = 0L,
                    status = SessionStatus.RUNNING,
                    sessionType = sessionType
                )

                plannerDao.insertSession(session.toEntity())
                Result.Success(session)
            } catch (e: Exception) {
                Result.Error(e, "Failed to start session: ${e.message}")
            }
        }
    }

    override suspend fun pauseSession(userId: String, sessionId: String): Result<StudySession> {
        return withContext(Dispatchers.IO) {
            try {
                val entity = plannerDao.getSessionById(sessionId, userId).first()
                    ?: return@withContext Result.Error(message = "Session not found.")

                if (entity.status != SessionStatus.RUNNING.name) {
                    return@withContext Result.Error(message = "Only running sessions can be paused.")
                }

                val now = System.currentTimeMillis()
                val updated = entity.copy(
                    status = SessionStatus.PAUSED.name,
                    lastPausedAt = now
                )

                plannerDao.updateSession(updated)
                Result.Success(updated.toDomain())
            } catch (e: Exception) {
                Result.Error(e, "Failed to pause session: ${e.message}")
            }
        }
    }

    override suspend fun resumeSession(userId: String, sessionId: String): Result<StudySession> {
        return withContext(Dispatchers.IO) {
            try {
                val entity = plannerDao.getSessionById(sessionId, userId).first()
                    ?: return@withContext Result.Error(message = "Session not found.")

                if (entity.status != SessionStatus.PAUSED.name) {
                    return@withContext Result.Error(message = "Only paused sessions can be resumed.")
                }

                val now = System.currentTimeMillis()
                val pauseStart = entity.lastPausedAt ?: now
                val pauseDuration = (now - pauseStart).coerceAtLeast(0L)

                val updated = entity.copy(
                    status = SessionStatus.RUNNING.name,
                    lastPausedAt = null,
                    accumulatedPausedDurationMillis = entity.accumulatedPausedDurationMillis + pauseDuration
                )

                plannerDao.updateSession(updated)
                Result.Success(updated.toDomain())
            } catch (e: Exception) {
                Result.Error(e, "Failed to resume session: ${e.message}")
            }
        }
    }

    override suspend fun finishSession(userId: String, sessionId: String): Result<StudySession> {
        return withContext(Dispatchers.IO) {
            try {
                val entity = plannerDao.getSessionById(sessionId, userId).first()
                    ?: return@withContext Result.Error(message = "Session not found.")

                if (entity.status == SessionStatus.COMPLETED.name) {
                    return@withContext Result.Success(entity.toDomain())
                }

                val now = System.currentTimeMillis()
                var accumulatedPause = entity.accumulatedPausedDurationMillis
                if (entity.status == SessionStatus.PAUSED.name && entity.lastPausedAt != null) {
                    accumulatedPause += (now - entity.lastPausedAt).coerceAtLeast(0L)
                }

                val totalElapsed = (now - entity.startedAt).coerceAtLeast(0L)
                val focusDuration = (totalElapsed - accumulatedPause).coerceAtLeast(0L)

                val updated = entity.copy(
                    status = SessionStatus.COMPLETED.name,
                    endedAt = now,
                    lastPausedAt = null,
                    accumulatedPausedDurationMillis = accumulatedPause,
                    actualFocusDurationMillis = focusDuration
                )

                plannerDao.updateSession(updated)

                // If associated with a task, mark task as completed
                entity.taskId?.let { taskId ->
                    updateTaskStatus(userId, taskId, TaskStatus.COMPLETED)
                }

                Result.Success(updated.toDomain())
            } catch (e: Exception) {
                Result.Error(e, "Failed to finish session: ${e.message}")
            }
        }
    }

    override suspend fun cancelSession(userId: String, sessionId: String): Result<StudySession> {
        return withContext(Dispatchers.IO) {
            try {
                val entity = plannerDao.getSessionById(sessionId, userId).first()
                    ?: return@withContext Result.Error(message = "Session not found.")

                val now = System.currentTimeMillis()
                val updated = entity.copy(
                    status = SessionStatus.CANCELLED.name,
                    endedAt = now,
                    lastPausedAt = null
                )

                plannerDao.updateSession(updated)
                Result.Success(updated.toDomain())
            } catch (e: Exception) {
                Result.Error(e, "Failed to cancel session: ${e.message}")
            }
        }
    }

    private fun StudyTaskEntity.toSyncDto(isDeleted: Boolean): RemoteStudyTaskDto = RemoteStudyTaskDto(
        id = id,
        subjectId = subjectId,
        title = title,
        description = description,
        scheduledDate = scheduledDate,
        startTime = startTime,
        estimatedDurationMinutes = estimatedDurationMinutes,
        priority = priority,
        status = status,
        createdAt = createdAt,
        updatedAt = updatedAt,
        completedAt = completedAt,
        studyPlanId = studyPlanId,
        source = source,
        isDeleted = isDeleted
    )
}
