package com.example.mindbridgeapp

import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.auth.domain.model.AuthResult
import com.example.mindbridgeapp.feature.auth.domain.model.AuthSession
import com.example.mindbridgeapp.feature.auth.domain.model.User
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.ProposedStudySession
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlanSource
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlanStatus
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.repository.StudyPlanRepository
import com.example.mindbridgeapp.feature.planner.domain.usecase.AcceptStudyPlanUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GenerateStudyPlanUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.RejectStudyPlanUseCase
import com.example.mindbridgeapp.feature.planner.presentation.studyplan.StudyPlanPreviewViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudyPlanPreviewViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var authRepo: StubAuthRepository
    private lateinit var studyPlanRepo: StubStudyPlanRepository
    private lateinit var viewModel: StudyPlanPreviewViewModel

    private val samplePlan = GeneratedStudyPlan(
        planId = "plan_1",
        title = "Exam Prep Plan",
        summary = "Two focused sessions",
        status = "DRAFT",
        sessions = listOf(
            ProposedStudySession(
                temporaryId = "temp_1",
                subjectId = "subj_1",
                title = "Java Revision",
                description = "Core concepts",
                date = "2026-11-24",
                startTime = "09:00",
                endTime = "10:30",
                durationMinutes = 90,
                sessionType = "FOCUS",
                priority = TaskPriority.HIGH
            ),
            ProposedStudySession(
                temporaryId = "temp_2",
                subjectId = "subj_2",
                title = "DBMS Practice",
                description = "SQL queries",
                date = "2026-11-24",
                startTime = "10:45",
                endTime = "11:45",
                durationMinutes = 60,
                sessionType = "FOCUS",
                priority = TaskPriority.MEDIUM
            )
        )
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepo = StubAuthRepository("user_123")
        studyPlanRepo = StubStudyPlanRepository()
        viewModel = StudyPlanPreviewViewModel(
            ObserveAuthSessionUseCase(authRepo),
            GenerateStudyPlanUseCase(studyPlanRepo),
            AcceptStudyPlanUseCase(studyPlanRepo),
            RejectStudyPlanUseCase(studyPlanRepo)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun setPreviewPlan_andRemoveSession_updatesGeneratedPlan() {
        viewModel.setPreviewPlan(samplePlan)
        assertEquals(2, viewModel.uiState.value.generatedPlan?.sessions?.size)

        viewModel.removeSession("temp_1")
        val remaining = viewModel.uiState.value.generatedPlan?.sessions
        assertEquals(1, remaining?.size)
        assertEquals("temp_2", remaining?.first()?.temporaryId)
    }

    @Test
    fun acceptPlan_savesPlanOnce_andPreventsDuplicateAcceptance() = runTest {
        viewModel.setPreviewPlan(samplePlan)

        viewModel.acceptPlan()
        viewModel.acceptPlan()

        assertTrue(viewModel.uiState.value.isAccepted)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(1, studyPlanRepo.acceptCalls)
        assertEquals("user_123", studyPlanRepo.lastAcceptedUserId)
        assertEquals(2, studyPlanRepo.lastAcceptedPlan?.sessions?.size)
    }

    @Test
    fun acceptPlan_whenUnauthenticated_showsErrorAndDoesNotMarkAccepted() = runTest {
        authRepo.setUserId(null)
        viewModel.setPreviewPlan(samplePlan)

        viewModel.acceptPlan()

        assertFalse(viewModel.uiState.value.isAccepted)
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals(0, studyPlanRepo.acceptCalls)
    }

    @Test
    fun rejectPlan_clearsPlanAndMarksRejected() = runTest {
        viewModel.setPreviewPlan(samplePlan)

        viewModel.rejectPlan()

        assertTrue(viewModel.uiState.value.isRejected)
        assertNull(viewModel.uiState.value.generatedPlan)
        assertEquals(1, studyPlanRepo.rejectCalls)
    }

    @Test
    fun dateUtils_shiftDate_navigatesAcrossMonthBoundary() {
        val shifted = DateUtils.shiftDate("2026-12-01", -7)
        assertEquals("2026-11-24", shifted)

        val window = DateUtils.getDateWindow("2026-11-24")
        assertTrue(window.contains("2026-11-24"))
        assertEquals(7, window.size)
    }

    private class StubAuthRepository(initialUserId: String?) : AuthRepository {
        private val session = MutableStateFlow(
            AuthSession(
                userId = initialUserId,
                userName = "Student",
                email = "student@calmweek.app",
                token = if (initialUserId != null) "tok" else null,
                isOnboardingCompleted = true,
                isLoggedIn = initialUserId != null
            )
        )

        fun setUserId(userId: String?) {
            session.value = session.value.copy(userId = userId, isLoggedIn = userId != null)
        }

        override fun observeSession(): Flow<AuthSession> = session
        override suspend fun setOnboardingCompleted() {}
        override fun login(email: String, password: String): Flow<AuthResult<User>> = flowOf()
        override fun register(fullName: String, email: String, password: String): Flow<AuthResult<User>> = flowOf()
        override fun requestPasswordReset(email: String): Flow<AuthResult<String>> = flowOf()
        override suspend fun logout() {}
    }

    private class StubStudyPlanRepository : StudyPlanRepository {
        var acceptCalls = 0
        var rejectCalls = 0
        var lastAcceptedUserId: String? = null
        var lastAcceptedPlan: GeneratedStudyPlan? = null

        override suspend fun generateStudyPlan(
            userId: String,
            studentRequirements: String,
            availabilityContext: String
        ): Result<GeneratedStudyPlan> = Result.Error(message = "Not used")

        override suspend fun acceptStudyPlan(userId: String, plan: GeneratedStudyPlan): Result<StudyPlan> {
            acceptCalls++
            lastAcceptedUserId = userId
            lastAcceptedPlan = plan
            return Result.Success(
                StudyPlan(
                    id = plan.planId,
                    userId = userId,
                    title = plan.title,
                    description = plan.summary,
                    status = StudyPlanStatus.ACCEPTED,
                    source = StudyPlanSource.AI_GENERATED,
                    generationId = plan.planId,
                    createdAt = 1L,
                    updatedAt = 1L,
                    acceptedAt = 1L,
                    timezone = "UTC"
                )
            )
        }

        override suspend fun rejectStudyPlan(userId: String, planId: String): Result<Unit> {
            rejectCalls++
            return Result.Success(Unit)
        }

        override fun getStudyPlans(userId: String): Flow<List<StudyPlan>> = flowOf(emptyList())
    }
}
