package com.example.mindbridgeapp.feature.learningprofile.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT

interface LearningProfileApiService {

    @GET("api/v1/learning-assessment")
    suspend fun getAssessmentDefinition(): Response<LearningAssessmentDefinitionDto>

    @GET("api/v1/learning-assessment/status")
    suspend fun getAssessmentStatus(): Response<LearningProfileDto>

    @PUT("api/v1/learning-assessment/draft")
    suspend fun saveDraft(@Body request: LearningAnswersRequest): Response<LearningProfileDto>

    @POST("api/v1/learning-assessment/skip")
    suspend fun skipAssessment(): Response<LearningProfileDto>

    @POST("api/v1/learning-assessment/submit")
    suspend fun submitAssessment(@Body request: LearningAnswersRequest): Response<LearningProfileDto>

    @GET("api/v1/learning-profile")
    suspend fun getProfile(): Response<LearningProfileDto>

    @PATCH("api/v1/learning-profile")
    suspend fun updateProfile(@Body request: LearningAnswersRequest): Response<LearningProfileDto>

    @GET("api/v1/learning-profile/history")
    suspend fun getProfileHistory(): Response<List<LearningProfileSnapshotDto>>

    @DELETE("api/v1/learning-profile")
    suspend fun deleteProfile(): Response<ResponseBody>
}
