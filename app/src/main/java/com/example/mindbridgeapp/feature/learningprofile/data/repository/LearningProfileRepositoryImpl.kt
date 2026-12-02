package com.example.mindbridgeapp.feature.learningprofile.data.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.chatbot.data.remote.ApiErrorResponse
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAnswersRequest
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAssessmentDefinitionDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningProfileApiService
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningProfileDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningProfileSnapshotDto
import com.example.mindbridgeapp.feature.learningprofile.domain.repository.LearningProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningProfileRepositoryImpl @Inject constructor(
    private val api: LearningProfileApiService,
    private val json: Json
) : LearningProfileRepository {

    override suspend fun getAssessmentDefinition() = request("Could not load the learning assessment.") {
        api.getAssessmentDefinition()
    }

    override suspend fun getProfile() = request("Could not load your learning profile.") {
        api.getProfile()
    }

    override suspend fun saveDraft(request: LearningAnswersRequest) = request("Could not save your assessment progress.") {
        api.saveDraft(request)
    }

    override suspend fun skipAssessment() = request("Could not save your assessment choice.") {
        api.skipAssessment()
    }

    override suspend fun submitAssessment(request: LearningAnswersRequest) = request("Could not complete the learning assessment.") {
        api.submitAssessment(request)
    }

    override suspend fun updateProfile(request: LearningAnswersRequest) = request("Could not update your learning profile.") {
        api.updateProfile(request)
    }

    override suspend fun getProfileHistory() = request("Could not load your profile history.") {
        api.getProfileHistory()
    }

    override suspend fun deleteProfile(): Result<Unit> {
        return try {
            val response = api.deleteProfile()
            if (response.isSuccessful) Result.Success(Unit) else Result.Error(message = errorMessage(response, "Could not delete your learning profile."))
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Result.Error(error, "Could not delete your learning profile: ${error.message}")
        }
    }

    private suspend fun <T : Any> request(
        fallbackMessage: String,
        call: suspend () -> Response<T>
    ): Result<T> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.Success(body)
            } else {
                Result.Error(message = errorMessage(response, "$fallbackMessage (HTTP ${response.code()})."))
            }
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Result.Error(error, "$fallbackMessage ${error.message.orEmpty()}".trim())
        }
    }

    private fun <T> errorMessage(response: Response<T>, fallback: String): String {
        val body = response.errorBody()?.string() ?: return fallback
        return try {
            json.decodeFromString<ApiErrorResponse>(body).message
        } catch (_: SerializationException) {
            fallback
        }
    }
}
