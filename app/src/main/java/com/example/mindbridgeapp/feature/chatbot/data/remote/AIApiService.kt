package com.example.mindbridgeapp.feature.chatbot.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

interface AIApiService {

    @POST("api/v1/ai/conversations")
    suspend fun createConversation(
        @Body request: CreateConversationRequest
    ): Response<ConversationDto>

    @GET("api/v1/ai/conversations")
    suspend fun getConversations(
        @Query("type") type: String? = null
    ): Response<List<ConversationDto>>

    @GET("api/v1/ai/conversations/{conversationId}/messages")
    suspend fun getMessages(
        @Path("conversationId") conversationId: String
    ): Response<List<ChatMessageDto>>

    @POST("api/v1/ai/conversations/{conversationId}/messages")
    suspend fun sendMessage(
        @Path("conversationId") conversationId: String,
        @Body request: SendMessageRequest
    ): Response<SendMessageResponse>

    @DELETE("api/v1/ai/conversations/{conversationId}")
    suspend fun deleteConversation(
        @Path("conversationId") conversationId: String
    ): Response<Unit>

    @POST("api/v1/ai/study-plans/generate")
    suspend fun generateStudyPlan(
        @Body request: GeneratePlanRequest
    ): Response<GeneratePlanResponse>

    @PATCH("api/v1/planner/study-plans/{planId}")
    suspend fun updateStudyPlan(
        @Path("planId") planId: String,
        @Body request: StudyPlanUpdateRequest
    ): Response<ResponseBody>

    @PATCH("api/v1/planner/study-plans/{planId}")
    suspend fun updateStudyPlanStatus(
        @Path("planId") planId: String,
        @Body request: StudyPlanStatusUpdateRequest
    ): Response<ResponseBody>
}
