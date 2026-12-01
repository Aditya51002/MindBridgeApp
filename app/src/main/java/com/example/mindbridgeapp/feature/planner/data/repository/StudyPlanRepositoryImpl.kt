package com.example.mindbridgeapp.feature.planner.data.repository

import androidx.room.withTransaction
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.core.sync.RemoteStudyTaskDto
import com.example.mindbridgeapp.core.sync.SyncRepository
import com.example.mindbridgeapp.data.local.dao.PlannerDao
import com.example.mindbridgeapp.data.local.dao.StudyPlanDao
import com.example.mindbridgeapp.data.local.database.CalmWeekDatabase
import com.example.mindbridgeapp.data.local.entity.StudyPlanEntity
import com.example.mindbridgeapp.data.local.entity.StudyTaskEntity
import com.example.mindbridgeapp.feature.chatbot.data.remote.AIApiService
import com.example.mindbridgeapp.feature.chatbot.data.remote.GeneratePlanRequest
import com.example.mindbridgeapp.feature.chatbot.data.remote.MockStudyPlanGenerator
import com.example.mindbridgeapp.feature.chatbot.data.remote.SubjectSummaryDto
import com.example.mindbridgeapp.feature.planner.data.mapper.toDomain
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.ProposedStudySession
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlanSource
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlanStatus
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.repository.StudyPlanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyPlanRepositoryImpl @Inject constructor(
    private val apiService: AIApiService,
    private val studyPlanDao: StudyPlanDao,
    private val plannerDao: PlannerDao,
    private val database: CalmWeekDatabase,
    private val syncRepository: SyncRepository,
    private val json: Json
) : StudyPlanRepository {

    override suspend fun generateStudyPlan(
        userId: String,
        studentRequirements: String,
        availabilityContext: String
    ): Result<GeneratedStudyPlan> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                val subjects = plannerDao.getSubjectsForUser(userId).first()
                val subjectSummaries = subjects.map { SubjectSummaryDto(it.id, it.name) }
                val req = GeneratePlanRequest(studentRequirements, subjectSummaries, availabilityContext)

                var generatedPlan: GeneratedStudyPlan? = null

                try {
                    val res = apiService.generateStudyPlan(req)
                    if (res.isSuccessful && res.body() != null) {
                        val body = res.body()!!
                        generatedPlan = GeneratedStudyPlan(
                            planId = body.planId,
                            title = body.title,
                            summary = body.summary,
                            status = body.status,
                            sessions = body.sessions.map { s ->
                                ProposedStudySession(
                                    temporaryId = s.temporaryId,
                                    subjectId = s.subjectId,
                                    title = s.title,
                                    description = s.description,
                                    date = s.date,
                                    startTime = s.startTime,
                                    endTime = s.endTime,
                                    durationMinutes = s.durationMinutes,
                                    sessionType = s.sessionType,
                                    priority = TaskPriority.fromName(s.priority)
                                )
                            }
                        )
                    }
                } catch (e: Exception) {
                    // Fallback to offline mock
                }

                if (generatedPlan == null) {
                    val mockRes = MockStudyPlanGenerator.generateMockPlan(req)
                    generatedPlan = GeneratedStudyPlan(
                        planId = mockRes.planId,
                        title = mockRes.title,
                        summary = mockRes.summary,
                        status = mockRes.status,
                        sessions = mockRes.sessions.map { s ->
                            ProposedStudySession(
                                temporaryId = s.temporaryId,
                                subjectId = s.subjectId,
                                title = s.title,
                                description = s.description,
                                date = s.date,
                                startTime = s.startTime,
                                endTime = s.endTime,
                                durationMinutes = s.durationMinutes,
                                sessionType = s.sessionType,
                                priority = TaskPriority.fromName(s.priority)
                            )
                        }
                    )
                }

                Result.Success(generatedPlan)
            } catch (e: Exception) {
                Result.Error(e, "Failed to generate study plan: ${e.message}")
            }
        }
    }

    override suspend fun acceptStudyPlan(userId: String, plan: GeneratedStudyPlan): Result<StudyPlan> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()

                val planEntity = StudyPlanEntity(
                    id = plan.planId,
                    userId = userId,
                    title = plan.title,
                    description = plan.summary,
                    status = StudyPlanStatus.ACCEPTED.name,
                    source = StudyPlanSource.AI_GENERATED.name,
                    generationId = plan.planId,
                    createdAt = now,
                    updatedAt = now,
                    acceptedAt = now,
                    timezone = "UTC"
                )

                val taskEntities = plan.sessions.map { s ->
                    StudyTaskEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        subjectId = s.subjectId,
                        title = s.title,
                        description = s.description,
                        scheduledDate = s.date,
                        startTime = s.startTime,
                        estimatedDurationMinutes = s.durationMinutes,
                        priority = s.priority.name,
                        status = "PENDING",
                        createdAt = now,
                        updatedAt = now,
                        completedAt = null,
                        studyPlanId = plan.planId,
                        source = StudyPlanSource.AI_GENERATED.name
                    )
                }

                var insertedTasks = false
                database.withTransaction {
                    val existing = studyPlanDao.getStudyPlanById(plan.planId, userId).first()
                    if (existing != null && existing.status == StudyPlanStatus.ACCEPTED.name) {
                        // Already accepted
                    } else {
                        studyPlanDao.insertStudyPlan(planEntity)
                        taskEntities.forEach { plannerDao.insertTask(it) }
                        insertedTasks = true
                    }
                }

                if (insertedTasks) {
                    taskEntities.forEach { entity ->
                        val dto = RemoteStudyTaskDto(
                            id = entity.id,
                            subjectId = entity.subjectId,
                            title = entity.title,
                            description = entity.description,
                            scheduledDate = entity.scheduledDate,
                            startTime = entity.startTime,
                            estimatedDurationMinutes = entity.estimatedDurationMinutes,
                            priority = entity.priority,
                            status = entity.status,
                            createdAt = entity.createdAt,
                            updatedAt = entity.updatedAt,
                            completedAt = entity.completedAt,
                            studyPlanId = entity.studyPlanId,
                            source = entity.source,
                            isDeleted = false
                        )
                        syncRepository.enqueueChange(
                            userId = userId,
                            entityType = "STUDY_TASK",
                            entityId = entity.id,
                            operation = "CREATE",
                            payloadJson = json.encodeToString(dto),
                            clientUpdatedAt = now
                        )
                    }
                }

                Result.Success(planEntity.toDomain())
            } catch (e: Exception) {
                Result.Error(e, "Failed to accept study plan: ${e.message}")
            }
        }
    }

    override suspend fun rejectStudyPlan(userId: String, planId: String): Result<Unit> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                studyPlanDao.deleteStudyPlan(planId, userId)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e, "Failed to reject plan: ${e.message}")
            }
        }
    }

    override fun getStudyPlans(userId: String): Flow<List<StudyPlan>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return studyPlanDao.getStudyPlansForUser(userId).map { list ->
            list.map { it.toDomain() }
        }
    }
}
