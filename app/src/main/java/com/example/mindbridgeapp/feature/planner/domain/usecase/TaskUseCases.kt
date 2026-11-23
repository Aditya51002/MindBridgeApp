package com.example.mindbridgeapp.feature.planner.domain.usecase

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.model.TaskStatus
import com.example.mindbridgeapp.feature.planner.domain.repository.PlannerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTasksForDateUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    operator fun invoke(userId: String, date: String): Flow<List<StudyTask>> {
        return plannerRepository.getTasksForDate(userId, date)
    }
}

class GetWeeklyTasksUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    operator fun invoke(userId: String, startDate: String, endDate: String): Flow<List<StudyTask>> {
        return plannerRepository.getTasksForDateRange(userId, startDate, endDate)
    }
}

class GetTaskByIdUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    operator fun invoke(userId: String, taskId: String): Flow<StudyTask?> {
        return plannerRepository.getTaskById(userId, taskId)
    }
}

class SaveTaskUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(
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
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.saveTask(
            userId = userId,
            taskId = taskId,
            subjectId = subjectId,
            title = title,
            description = description,
            scheduledDate = scheduledDate,
            startTime = startTime,
            estimatedDurationMinutes = estimatedDurationMinutes,
            priority = priority
        )
    }
}

class UpdateTaskStatusUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(userId: String, taskId: String, status: TaskStatus): Result<Unit> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.updateTaskStatus(userId, taskId, status)
    }
}

class DeleteTaskUseCase @Inject constructor(
    private val plannerRepository: PlannerRepository
) {
    suspend operator fun invoke(userId: String, taskId: String): Result<Unit> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return plannerRepository.deleteTask(userId, taskId)
    }
}
