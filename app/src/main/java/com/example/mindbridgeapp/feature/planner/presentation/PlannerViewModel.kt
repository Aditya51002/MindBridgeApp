package com.example.mindbridgeapp.feature.planner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.model.TaskStatus
import com.example.mindbridgeapp.feature.planner.domain.usecase.DeleteSubjectUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.DeleteTaskUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GetSubjectsUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GetTasksForDateUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GetWeeklyTasksUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.SaveSubjectUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.SaveTaskUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.UpdateTaskStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlannerUiState(
    val selectedDate: String = DateUtils.getTodayLocalDate(),
    val weekAnchorDate: String = DateUtils.getTodayLocalDate(),
    val selectedSubjectFilterId: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlannerViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val getSubjectsUseCase: GetSubjectsUseCase,
    private val saveSubjectUseCase: SaveSubjectUseCase,
    private val deleteSubjectUseCase: DeleteSubjectUseCase,
    private val getTasksForDateUseCase: GetTasksForDateUseCase,
    private val getWeeklyTasksUseCase: GetWeeklyTasksUseCase,
    private val saveTaskUseCase: SaveTaskUseCase,
    private val updateTaskStatusUseCase: UpdateTaskStatusUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlannerUiState())
    val uiState: StateFlow<PlannerUiState> = _uiState.asStateFlow()

    val subjects: StateFlow<List<Subject>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(emptyList()) else getSubjectsUseCase(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val tasksForSelectedDate: StateFlow<List<StudyTask>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) {
                flowOf(emptyList())
            } else {
                _uiState.flatMapLatest { state ->
                    getTasksForDateUseCase(userId, state.selectedDate).map { list ->
                        if (state.selectedSubjectFilterId != null) {
                            list.filter { it.subjectId == state.selectedSubjectFilterId }
                        } else list
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val taskCountsByDate: StateFlow<Map<String, Int>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) {
                flowOf(emptyMap())
            } else {
                val startDate = DateUtils.getLocalDateOffset(-60)
                val endDate = DateUtils.getLocalDateOffset(60)
                getWeeklyTasksUseCase(userId, startDate, endDate).map { tasks ->
                    tasks.groupingBy { it.scheduledDate }.eachCount()
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap()
        )

    fun setSelectedDate(date: String) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
    }

    fun jumpToDate(date: String) {
        _uiState.value = _uiState.value.copy(
            selectedDate = date,
            weekAnchorDate = date
        )
    }

    fun previousWeek() {
        val newAnchor = DateUtils.shiftDate(_uiState.value.weekAnchorDate, -7)
        val newSelected = DateUtils.shiftDate(_uiState.value.selectedDate, -7)
        _uiState.value = _uiState.value.copy(
            weekAnchorDate = newAnchor,
            selectedDate = newSelected
        )
    }

    fun nextWeek() {
        val newAnchor = DateUtils.shiftDate(_uiState.value.weekAnchorDate, 7)
        val newSelected = DateUtils.shiftDate(_uiState.value.selectedDate, 7)
        _uiState.value = _uiState.value.copy(
            weekAnchorDate = newAnchor,
            selectedDate = newSelected
        )
    }

    fun jumpToToday() {
        val today = DateUtils.getTodayLocalDate()
        _uiState.value = _uiState.value.copy(
            selectedDate = today,
            weekAnchorDate = today
        )
    }

    fun setSelectedSubjectFilter(subjectId: String?) {
        _uiState.value = _uiState.value.copy(selectedSubjectFilterId = subjectId)
    }

    fun createSubject(name: String, description: String?, colorKey: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            val result = saveSubjectUseCase(userId, name, description, colorKey)
            if (result is Result.Success) {
                onDone()
            } else if (result is Result.Error) {
                _uiState.value = _uiState.value.copy(errorMessage = result.message)
            }
        }
    }

    fun deleteSubject(subjectId: String) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            deleteSubjectUseCase(userId, subjectId)
        }
    }

    fun createTask(
        taskId: String?,
        subjectId: String?,
        title: String,
        description: String?,
        scheduledDate: String,
        startTime: String?,
        estimatedDurationMinutes: Int,
        priority: TaskPriority,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            val result = saveTaskUseCase(
                userId = userId,
                taskId = taskId,
                subjectId = subjectId,
                title = title,
                description = description,
                scheduledDate = scheduledDate,
                startTime = startTime,
                estimatedDurationMinutes = estimatedDurationMinutes,
                priority = priority
            )
            if (result is Result.Success) {
                onDone()
            } else if (result is Result.Error) {
                _uiState.value = _uiState.value.copy(errorMessage = result.message)
            }
        }
    }

    fun toggleTaskCompletion(task: StudyTask) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            val newStatus = if (task.status == TaskStatus.COMPLETED) TaskStatus.PENDING else TaskStatus.COMPLETED
            updateTaskStatusUseCase(userId, task.id, newStatus)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            deleteTaskUseCase(userId, taskId)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
