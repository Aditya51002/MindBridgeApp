package com.example.mindbridgeapp.feature.mood.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.mood.domain.model.DayMoodItem
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType
import com.example.mindbridgeapp.feature.mood.domain.usecase.GetMoodHistoryUseCase
import com.example.mindbridgeapp.feature.mood.domain.usecase.GetTodayMoodUseCase
import com.example.mindbridgeapp.feature.mood.domain.usecase.GetWeeklyMoodOverviewUseCase
import com.example.mindbridgeapp.feature.mood.domain.usecase.SaveMoodCheckInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardMoodUiState(
    val greeting: String = "",
    val userName: String = "Student",
    val todayEntry: MoodEntryDomain? = null,
    val weeklyDayItems: List<DayMoodItem> = emptyList(),
    val weeklyCheckInCount: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccessMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MoodViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val getTodayMoodUseCase: GetTodayMoodUseCase,
    private val getWeeklyMoodOverviewUseCase: GetWeeklyMoodOverviewUseCase,
    private val getMoodHistoryUseCase: GetMoodHistoryUseCase,
    private val saveMoodCheckInUseCase: SaveMoodCheckInUseCase
) : ViewModel() {

    private val _saveState = MutableStateFlow<Result<MoodEntryDomain>?>(null)
    val saveState: StateFlow<Result<MoodEntryDomain>?> = _saveState.asStateFlow()

    val dashboardState: StateFlow<DashboardMoodUiState> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            val userName = session.userName?.split(" ")?.firstOrNull() ?: "Student"
            val greeting = "${DateUtils.getCurrentGreeting()}, $userName!"

            if (userId.isEmpty()) {
                flowOf(DashboardMoodUiState(greeting = greeting, userName = userName))
            } else {
                combine(
                    getTodayMoodUseCase(userId),
                    getWeeklyMoodOverviewUseCase(userId),
                    getWeeklyMoodOverviewUseCase.getWeeklyCheckInCount(userId)
                ) { todayMood, weeklyList, count ->
                    val dayOfWeekDates = DateUtils.getDaysOfWeekDates()
                    val dayItems = dayOfWeekDates.map { (label, dateStr) ->
                        DayMoodItem(
                            dayLabel = label,
                            dateStr = dateStr,
                            moodEntry = weeklyList.find { it.localDate == dateStr }
                        )
                    }

                    DashboardMoodUiState(
                        greeting = greeting,
                        userName = userName,
                        todayEntry = todayMood,
                        weeklyDayItems = dayItems,
                        weeklyCheckInCount = count,
                        isLoading = false
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardMoodUiState(isLoading = true)
        )

    val moodHistory: StateFlow<List<MoodEntryDomain>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(emptyList()) else getMoodHistoryUseCase(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun saveCheckIn(
        mood: MoodType,
        intensity: Int,
        note: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _saveState.value = Result.Loading
            val sessionData = observeAuthSessionUseCase().stateIn(viewModelScope).value
            val userId = sessionData.userId.orEmpty()

            if (userId.isEmpty()) {
                _saveState.value = Result.Error(message = "Please sign in to record check-ins.")
                return@launch
            }

            val result = saveMoodCheckInUseCase(
                userId = userId,
                mood = mood,
                intensity = intensity,
                note = note
            )

            _saveState.value = result
            if (result is Result.Success) {
                onSuccess()
            }
        }
    }

    fun clearSaveState() {
        _saveState.value = null
    }
}
