package com.example.mindbridgeapp.feature.learningprofile.domain.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAnswersRequest
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAssessmentDefinitionDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningProfileDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningProfileSnapshotDto

interface LearningProfileRepository {
    suspend fun getAssessmentDefinition(): Result<LearningAssessmentDefinitionDto>
    suspend fun getProfile(): Result<LearningProfileDto>
    suspend fun saveDraft(request: LearningAnswersRequest): Result<LearningProfileDto>
    suspend fun skipAssessment(): Result<LearningProfileDto>
    suspend fun submitAssessment(request: LearningAnswersRequest): Result<LearningProfileDto>
    suspend fun updateProfile(request: LearningAnswersRequest): Result<LearningProfileDto>
    suspend fun getProfileHistory(): Result<List<LearningProfileSnapshotDto>>
    suspend fun deleteProfile(): Result<Unit>
}
