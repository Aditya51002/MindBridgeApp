package com.example.mindbridgeapp.feature.planner.presentation.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.planner.domain.model.SessionStatus
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import com.example.mindbridgeapp.feature.planner.domain.model.StudySession
import com.example.mindbridgeapp.feature.planner.domain.preferences.TimerPreferences
import com.example.mindbridgeapp.feature.planner.domain.timer.TimerCalculator
import com.example.mindbridgeapp.feature.planner.domain.timer.TimerState
import com.example.mindbridgeapp.feature.planner.domain.usecase.CancelSessionUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.FinishSessionUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GetActiveSessionUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GetSessionByIdUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GetStudyHistoryUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GetTimerPreferencesUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.PauseSessionUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.ResumeSessionUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.StartStudySessionUseCase
import android.content.Context
import com.example.mindbridgeapp.feature.notifications.NotificationHistoryStore
import com.example.mindbridgeapp.feature.planner.domain.usecase.UpdateTimerPreferencesUseCase
import com.example.mindbridgeapp.feature.planner.reminder.StudyNotificationHelper
import com.example.mindbridgeapp.feature.planner.reminder.StudyTimerAlarmScheduler
import com.example.mindbridgeapp.feature.planner.reminder.TimerAlarmStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StudyTimerViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val getActiveSessionUseCase: GetActiveSessionUseCase,
    private val getSessionByIdUseCase: GetSessionByIdUseCase,
    private val getStudyHistoryUseCase: GetStudyHistoryUseCase,
    private val startStudySessionUseCase: StartStudySessionUseCase,
    private val pauseSessionUseCase: PauseSessionUseCase,
    private val resumeSessionUseCase: ResumeSessionUseCase,
    private val finishSessionUseCase: FinishSessionUseCase,
    private val cancelSessionUseCase: CancelSessionUseCase,
    private val getTimerPreferencesUseCase: GetTimerPreferencesUseCase,
    private val updateTimerPreferencesUseCase: UpdateTimerPreferencesUseCase,
    private val alarmScheduler: StudyTimerAlarmScheduler,
    private val alarmStorage: TimerAlarmStorage,
    private val notificationHistoryStore: NotificationHistoryStore,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _timerTick = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(100L) // 100ms for smooth progress rings
        }
    }

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _exactAlarmFallbackActive = MutableStateFlow(false)
    val exactAlarmFallbackActive: StateFlow<Boolean> = _exactAlarmFallbackActive.asStateFlow()

    val preferences: StateFlow<TimerPreferences> = getTimerPreferencesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TimerPreferences())

    val activeSession: StateFlow<StudySession?> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(null) else getActiveSessionUseCase(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val timerState: StateFlow<TimerState?> = activeSession
        .flatMapLatest { session ->
            if (session == null) {
                flowOf(null)
            } else {
                _timerTick.flatMapLatest { now ->
                    flowOf(
                        TimerCalculator.calculateState(
                            startedAt = session.startedAt,
                            plannedDurationMinutes = session.plannedDurationMinutes,
                            accumulatedPausedDurationMillis = session.accumulatedPausedDurationMillis,
                            lastPausedAt = session.lastPausedAt,
                            status = session.status,
                            currentTimeMillis = now
                        )
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val completedHistory: StateFlow<List<StudySession>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(emptyList()) else getStudyHistoryUseCase(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun startSession(
        taskId: String?,
        subjectId: String?,
        title: String,
        durationMinutes: Int = 25,
        sessionType: SessionType = SessionType.FOCUS
    ) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            val result = startStudySessionUseCase(
                userId = userId,
                taskId = taskId,
                subjectId = subjectId,
                title = title.ifBlank { "Study Session" },
                plannedDurationMinutes = durationMinutes,
                sessionType = sessionType
            )
            if (result is Result.Success) {
                val precision = alarmScheduler.scheduleForSession(
                    sessionId = result.data.id,
                    userId = userId,
                    title = result.data.title,
                    sessionType = result.data.sessionType,
                    remainingMillis = durationMinutes * 60_000L,
                    durationMinutes = durationMinutes
                )
                _exactAlarmFallbackActive.value = precision == com.example.mindbridgeapp.feature.planner.reminder.AlarmSchedulePrecision.INEXACT_FALLBACK
            } else if (result is Result.Error) {
                _errorMessage.value = result.message
            }
        }
    }

    fun pauseSession(sessionId: String) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            val result = pauseSessionUseCase(userId, sessionId)
            if (result is Result.Success) {
                val paused = result.data
                val state = TimerCalculator.calculateState(
                    startedAt = paused.startedAt,
                    plannedDurationMinutes = paused.plannedDurationMinutes,
                    accumulatedPausedDurationMillis = paused.accumulatedPausedDurationMillis,
                    lastPausedAt = paused.lastPausedAt,
                    status = paused.status
                )
                alarmScheduler.pauseAlarm(
                    sessionId = paused.id,
                    remainingMillis = state.remainingMillis
                )
            }
        }
    }

    fun resumeSession(sessionId: String) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            val result = resumeSessionUseCase(userId, sessionId)
            if (result is Result.Success) {
                val resumed = result.data
                val state = TimerCalculator.calculateState(
                    startedAt = resumed.startedAt,
                    plannedDurationMinutes = resumed.plannedDurationMinutes,
                    accumulatedPausedDurationMillis = resumed.accumulatedPausedDurationMillis,
                    lastPausedAt = resumed.lastPausedAt,
                    status = resumed.status
                )
                val precision = alarmScheduler.scheduleForSession(
                    sessionId = resumed.id,
                    userId = userId,
                    title = resumed.title,
                    sessionType = resumed.sessionType,
                    remainingMillis = state.remainingMillis,
                    durationMinutes = resumed.plannedDurationMinutes
                )
                _exactAlarmFallbackActive.value = precision == com.example.mindbridgeapp.feature.planner.reminder.AlarmSchedulePrecision.INEXACT_FALLBACK
            }
        }
    }

    fun finishSession(
        sessionId: String,
        notifyIfNaturalCompletion: Boolean = false,
        onFinished: () -> Unit
    ) {
        viewModelScope.launch {
            alarmScheduler.cancelAlarm()
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            val result = finishSessionUseCase(userId, sessionId)
            if (result is Result.Success) {
                val finished = result.data
                if (notifyIfNaturalCompletion && alarmStorage.tryMarkSessionNotified(finished.id)) {
                    val prefs = preferences.value
                    val isBreak = finished.sessionType == SessionType.SHORT_BREAK ||
                        finished.sessionType == SessionType.LONG_BREAK
                    val title = if (isBreak) "Break time is over!" else "Study session completed!"
                    val body = if (isBreak) {
                        "Hope you feel refreshed. Ready to get back to studying?"
                    } else {
                        "Great work on ${finished.title}! Your study block is complete. Time to take a short break."
                    }
                    notificationHistoryStore.addNotification(
                        id = "timer_${finished.id}",
                        title = title,
                        message = body,
                        type = if (isBreak) "BREAK_COMPLETE" else "STUDY_COMPLETE"
                    )
                    StudyNotificationHelper.showTimerCompletionNotification(
                        context = appContext,
                        sessionId = finished.id,
                        sessionTitle = finished.title,
                        sessionType = finished.sessionType,
                        soundEnabled = prefs.completionSoundEnabled,
                        vibrationEnabled = prefs.completionVibrationEnabled
                    )
                }
                onFinished()
            }
        }
    }

    fun cancelSession(sessionId: String, onCancelled: () -> Unit) {
        viewModelScope.launch {
            alarmScheduler.cancelAlarm()
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            cancelSessionUseCase(userId, sessionId)
            onCancelled()
        }
    }

    fun getSessionById(sessionId: String): StateFlow<StudySession?> {
        return observeAuthSessionUseCase()
            .flatMapLatest { session ->
                val userId = session.userId.orEmpty()
                if (userId.isEmpty()) flowOf(null) else getSessionByIdUseCase(userId, sessionId)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    }

    fun updatePreferences(prefs: TimerPreferences) {
        viewModelScope.launch {
            updateTimerPreferencesUseCase(prefs)
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
