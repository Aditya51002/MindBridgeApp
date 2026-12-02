package com.example.mindbridgeapp

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAnswerDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAnswersRequest
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAssessmentDefinitionDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningChoiceDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningProfileDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningProfileSnapshotDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningQuestionDto
import com.example.mindbridgeapp.feature.learningprofile.domain.repository.LearningProfileRepository
import com.example.mindbridgeapp.feature.learningprofile.presentation.LearningProfileScreenMode
import com.example.mindbridgeapp.feature.learningprofile.presentation.LearningProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearningProfileViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: FakeLearningProfileRepository
    private lateinit var viewModel: LearningProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeLearningProfileRepository()
        viewModel = LearningProfileViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun answersPersistAcrossNavigationAndProgressTracksSection() {
        viewModel.startAssessment()
        assertEquals(5, viewModel.uiState.value.questionProgress)
        assertEquals(1 to 5, viewModel.uiState.value.currentCategoryProgress)

        viewModel.nextQuestion()
        assertEquals("Choose an answer to continue.", viewModel.uiState.value.errorMessage)
        viewModel.selectSingle("q1", "25-45")
        viewModel.nextQuestion()
        assertEquals(1, viewModel.uiState.value.currentQuestionIndex)
        viewModel.previousQuestion()
        assertEquals("25-45", (viewModel.uiState.value.answers.getValue("q1").selected as JsonPrimitive).content)
    }

    @Test
    fun multipleSelectionSupportsExclusiveChoices() {
        viewModel.startAssessment()
        viewModel.toggleMultiple("q2", "phone")
        viewModel.toggleMultiple("q2", "noise")
        assertEquals(
            listOf("phone", "noise"),
            (viewModel.uiState.value.answers.getValue("q2").selected as JsonArray).map { (it as JsonPrimitive).content }
        )
        viewModel.toggleMultiple("q2", "rarely-distracted")
        assertEquals(
            listOf("rarely-distracted"),
            (viewModel.uiState.value.answers.getValue("q2").selected as JsonArray).map { (it as JsonPrimitive).content }
        )
    }

    @Test
    fun restoresDraftAtFirstUnansweredQuestion() {
        repository.profile = LearningProfileDto(
            status = "IN_PROGRESS",
            completionPercentage = 5,
            answers = mapOf("q1" to LearningAnswerDto(JsonPrimitive("25-45")))
        )
        viewModel.refresh()
        viewModel.startAssessment()
        assertEquals(1, viewModel.uiState.value.currentQuestionIndex)
        assertEquals(LearningProfileScreenMode.QUESTION, viewModel.uiState.value.mode)
    }

    @Test
    fun requiredAnswersGateReviewAndSuccessfulSubmissionShowsProfile() = runTest {
        viewModel.startAssessment()
        viewModel.nextQuestion()
        assertEquals(LearningProfileScreenMode.QUESTION, viewModel.uiState.value.mode)
        fillAndReview()
        viewModel.submitAssessment()
        assertEquals(1, repository.submitCalls)
        assertEquals(LearningProfileScreenMode.PROFILE, viewModel.uiState.value.mode)
        assertFalse(viewModel.uiState.value.isSubmitting)
    }

    @Test
    fun failedSubmissionKeepsAnswersAvailableForRetry() = runTest {
        repository.submitResult = Result.Error(message = "Service unavailable.")
        viewModel.startAssessment()
        fillAndReview()
        viewModel.submitAssessment()
        assertEquals(LearningProfileScreenMode.REVIEW, viewModel.uiState.value.mode)
        assertEquals("Service unavailable.", viewModel.uiState.value.errorMessage)
        assertEquals(20, viewModel.uiState.value.answers.size)
    }

    @Test
    fun completedProfileCanBeEditedAndSubmittedAsAnUpdate() = runTest {
        repository.profile = LearningProfileDto(
            status = "COMPLETED",
            completionPercentage = 100,
            profileVersion = 1,
            answers = completeAnswers()
        )
        viewModel.refresh()
        viewModel.startAssessment()
        viewModel.selectSingle("q1", "25-45")
        viewModel.uiState.value.definition!!.questions.indices.forEach { viewModel.nextQuestion() }
        viewModel.submitAssessment()
        assertEquals(1, repository.updateCalls)
        assertEquals(LearningProfileScreenMode.PROFILE, viewModel.uiState.value.mode)
    }

    private fun fillAndReview() {
        viewModel.uiState.value.definition!!.questions.forEach { question ->
            if (question.type == "multiple") viewModel.toggleMultiple(question.id, question.choices.first().value)
            else viewModel.selectSingle(question.id, question.choices.first().value)
            viewModel.nextQuestion()
        }
        assertEquals(LearningProfileScreenMode.REVIEW, viewModel.uiState.value.mode)
    }
}

private class FakeLearningProfileRepository : LearningProfileRepository {
    var profile = LearningProfileDto("NOT_STARTED", 0)
    var submitResult: Result<LearningProfileDto> = Result.Success(profile.copy(status = "COMPLETED", completionPercentage = 100, profileVersion = 1))
    var submitCalls = 0
    var updateCalls = 0
    private val questions = listOf(
        question("q1", "focus", "single", "under-15", "25-45", "over-60"),
        question("q2", "focus", "multiple", "phone", "noise", "rarely-distracted"),
        question("q3", "focus", "single", "morning", "evening"),
        question("q4", "focus", "single", "sometimes", "rarely"),
        question("q5", "focus", "single", "short-break", "other"),
        question("q6", "studyHabits", "single", "1-2", "2-4"),
        question("q7", "studyHabits", "single", "sometimes", "most-days"),
        question("q8", "studyHabits", "single", "1-week", "2-3-weeks"),
        question("q9", "studyHabits", "single", "time-management", "usually-complete"),
        question("q10", "motivation", "multiple", "grades", "career"),
        question("q11", "motivation", "single", "persist", "ask-help"),
        question("q12", "motivation", "single", "small-goals", "encouragement"),
        question("q13", "wellbeing", "single", "calm", "overwhelmed"),
        question("q14", "wellbeing", "single", "break", "talk"),
        question("q15", "wellbeing", "multiple", "listen", "practical-solutions"),
        question("q16", "learningPreferences", "multiple", "reading", "videos"),
        question("q17", "learningPreferences", "multiple", "rereading", "active-recall"),
        question("q18", "learningPreferences", "single", "strict", "flexible"),
        question("q19", "goals", "single", "concentration", "consistency"),
        question("q20", "goals", "multiple", "study-routine", "all")
    )
    private val definition = LearningAssessmentDefinitionDto("learning-profile-v1", 5, questions)

    override suspend fun getAssessmentDefinition() = Result.Success(definition)
    override suspend fun getProfile() = Result.Success(profile)
    override suspend fun saveDraft(request: LearningAnswersRequest): Result<LearningProfileDto> {
        profile = profile.copy(status = "IN_PROGRESS", answers = profile.answers + request.answers)
        return Result.Success(profile)
    }
    override suspend fun skipAssessment() = Result.Success(profile.copy(status = "SKIPPED"))
    override suspend fun submitAssessment(request: LearningAnswersRequest): Result<LearningProfileDto> {
        submitCalls++
        return submitResult
    }
    override suspend fun updateProfile(request: LearningAnswersRequest): Result<LearningProfileDto> {
        updateCalls++
        return Result.Success(profile.copy(status = "COMPLETED", profileVersion = 2))
    }
    override suspend fun getProfileHistory(): Result<List<LearningProfileSnapshotDto>> = Result.Success(emptyList())
    override suspend fun deleteProfile(): Result<Unit> = Result.Success(Unit)
}

private fun completeAnswers(): Map<String, LearningAnswerDto> = listOf(
    "q1" to "under-15", "q2" to "phone", "q3" to "morning", "q4" to "sometimes", "q5" to "short-break",
    "q6" to "1-2", "q7" to "sometimes", "q8" to "1-week", "q9" to "time-management", "q10" to "grades",
    "q11" to "persist", "q12" to "small-goals", "q13" to "calm", "q14" to "break", "q15" to "listen",
    "q16" to "reading", "q17" to "rereading", "q18" to "strict", "q19" to "concentration", "q20" to "study-routine"
).associate { (id, value) ->
    id to LearningAnswerDto(if (id in setOf("q2", "q10", "q15", "q16", "q17", "q20")) JsonArray(listOf(JsonPrimitive(value))) else JsonPrimitive(value))
}

private fun question(id: String, category: String, type: String, vararg values: String) = LearningQuestionDto(
    id = id,
    category = category,
    text = "Question $id",
    type = type,
    choices = values.map { LearningChoiceDto(it, it) },
    exclusiveChoices = if (id == "q2") listOf("rarely-distracted") else emptyList(),
    allowOther = id == "q5"
)
