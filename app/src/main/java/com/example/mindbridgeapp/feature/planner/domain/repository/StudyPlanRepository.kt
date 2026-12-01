package com.example.mindbridgeapp.feature.planner.domain.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlan
import kotlinx.coroutines.flow.Flow

interface StudyPlanRepository {
    suspend fun generateStudyPlan(userId: String, studentRequirements: String, availabilityContext: String): Result<GeneratedStudyPlan>
    suspend fun acceptStudyPlan(userId: String, plan: GeneratedStudyPlan): Result<StudyPlan>
    suspend fun rejectStudyPlan(userId: String, planId: String): Result<Unit>
    fun getStudyPlans(userId: String): Flow<List<StudyPlan>>
}
