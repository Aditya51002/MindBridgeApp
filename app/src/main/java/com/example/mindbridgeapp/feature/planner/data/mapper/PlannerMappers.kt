package com.example.mindbridgeapp.feature.planner.data.mapper

import com.example.mindbridgeapp.data.local.entity.StudySessionEntity
import com.example.mindbridgeapp.data.local.entity.StudyTaskEntity
import com.example.mindbridgeapp.data.local.entity.SubjectEntity
import com.example.mindbridgeapp.feature.planner.domain.model.SessionStatus
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import com.example.mindbridgeapp.feature.planner.domain.model.StudySession
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.model.TaskStatus

fun SubjectEntity.toDomain(): Subject = Subject(
    id = id,
    userId = userId,
    name = name,
    description = description,
    colorKey = colorKey,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Subject.toEntity(): SubjectEntity = SubjectEntity(
    id = id,
    userId = userId,
    name = name,
    description = description,
    colorKey = colorKey,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun StudyTaskEntity.toDomain(subjectMap: Map<String, SubjectEntity> = emptyMap()): StudyTask {
    val subject = subjectId?.let { subjectMap[it] }
    return StudyTask(
        id = id,
        userId = userId,
        subjectId = subjectId,
        subjectName = subject?.name,
        subjectColorKey = subject?.colorKey ?: "#8B7CF6",
        title = title,
        description = description,
        scheduledDate = scheduledDate,
        startTime = startTime,
        estimatedDurationMinutes = estimatedDurationMinutes,
        priority = TaskPriority.fromName(priority),
        status = TaskStatus.fromName(status),
        createdAt = createdAt,
        updatedAt = updatedAt,
        completedAt = completedAt,
        studyPlanId = studyPlanId,
        source = source
    )
}

fun StudyTask.toEntity(): StudyTaskEntity = StudyTaskEntity(
    id = id,
    userId = userId,
    subjectId = subjectId,
    title = title,
    description = description,
    scheduledDate = scheduledDate,
    startTime = startTime,
    estimatedDurationMinutes = estimatedDurationMinutes,
    priority = priority.name,
    status = status.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    completedAt = completedAt,
    studyPlanId = studyPlanId,
    source = source
)

fun StudySessionEntity.toDomain(): StudySession = StudySession(
    id = id,
    userId = userId,
    taskId = taskId,
    subjectId = subjectId,
    title = title,
    startedAt = startedAt,
    plannedDurationMinutes = plannedDurationMinutes,
    accumulatedPausedDurationMillis = accumulatedPausedDurationMillis,
    lastPausedAt = lastPausedAt,
    endedAt = endedAt,
    actualFocusDurationMillis = actualFocusDurationMillis,
    status = SessionStatus.fromName(status),
    sessionType = SessionType.fromName(sessionType)
)

fun StudySession.toEntity(): StudySessionEntity = StudySessionEntity(
    id = id,
    userId = userId,
    taskId = taskId,
    subjectId = subjectId,
    title = title,
    startedAt = startedAt,
    plannedDurationMinutes = plannedDurationMinutes,
    accumulatedPausedDurationMillis = accumulatedPausedDurationMillis,
    lastPausedAt = lastPausedAt,
    endedAt = endedAt,
    actualFocusDurationMillis = actualFocusDurationMillis,
    status = status.name,
    sessionType = sessionType.name
)
