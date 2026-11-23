package com.example.mindbridgeapp.feature.planner.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekEmptyState
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekProgressIndicator
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.model.TaskStatus
import com.example.mindbridgeapp.feature.planner.presentation.PlannerViewModel
import com.example.mindbridgeapp.feature.planner.presentation.subjects.SubjectDialog
import com.example.mindbridgeapp.feature.planner.presentation.subjects.parseHexColor
import com.example.mindbridgeapp.feature.planner.presentation.tasks.TaskCreateSheet

@Composable
fun PlannerDashboardRoute(
    onStartSessionForTask: (taskId: String, title: String) -> Unit,
    onNavigateToHistory: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlannerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val tasks by viewModel.tasksForSelectedDate.collectAsStateWithLifecycle()

    PlannerDashboardScreen(
        selectedDate = uiState.selectedDate,
        selectedSubjectFilterId = uiState.selectedSubjectFilterId,
        subjects = subjects,
        tasks = tasks,
        onDateSelected = { viewModel.setSelectedDate(it) },
        onSubjectFilterSelected = { viewModel.setSelectedSubjectFilter(it) },
        onToggleTaskCompletion = { viewModel.toggleTaskCompletion(it) },
        onDeleteTask = { viewModel.deleteTask(it) },
        onSaveSubject = { name, desc, color ->
            viewModel.createSubject(name, desc, color) {}
        },
        onSaveTask = { taskId, subjectId, title, desc, date, time, duration, priority ->
            viewModel.createTask(taskId, subjectId, title, desc, date, time, duration, priority) {}
        },
        onStartSessionForTask = onStartSessionForTask,
        onNavigateToHistory = onNavigateToHistory,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerDashboardScreen(
    selectedDate: String,
    selectedSubjectFilterId: String?,
    subjects: List<Subject>,
    tasks: List<StudyTask>,
    onDateSelected: (String) -> Unit,
    onSubjectFilterSelected: (String?) -> Unit,
    onToggleTaskCompletion: (StudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSaveSubject: (name: String, description: String?, colorKey: String) -> Unit,
    onSaveTask: (
        taskId: String?,
        subjectId: String?,
        title: String,
        description: String?,
        scheduledDate: String,
        startTime: String?,
        estimatedDurationMinutes: Int,
        priority: TaskPriority
    ) -> Unit,
    onStartSessionForTask: (taskId: String, title: String) -> Unit,
    onNavigateToHistory: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSubjectDialog by remember { mutableStateOf(false) }
    var showTaskSheet by remember { mutableStateOf(false) }
    var selectedTaskToEdit by remember { mutableStateOf<StudyTask?>(null) }

    val completedCount = tasks.count { it.status == TaskStatus.COMPLETED }
    val progress = if (tasks.isNotEmpty()) completedCount.toFloat() / tasks.size else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Smart Study Planner",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(imageVector = Icons.Default.History, contentDescription = "History")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedTaskToEdit = null
                    showTaskSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Task")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Progress Bar Card
                item {
                    CalmWeekCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Today's Study Progress",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = DateUtils.formatDateForDisplay(selectedDate),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "$completedCount / ${tasks.size} Tasks",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            CalmWeekProgressIndicator(
                                progress = progress,
                                showPercentage = true,
                                height = 8.dp
                            )
                        }
                    }
                }

                // Date Selector Row
                item {
                    Text(
                        text = "Select Date",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val today = DateUtils.getTodayLocalDate()
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listOf(-2, -1, 0, 1, 2, 3, 4)) { offset ->
                            val date = DateUtils.getLocalDateOffset(offset)
                            val isSelected = date == selectedDate
                            val isToday = date == today

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else if (isToday) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable { onDateSelected(date) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = DateUtils.getShortDayName(date),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = date.takeLast(2),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Subject Filters Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Filter by Subject",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CalmWeekOutlinedButton(
                            text = "+ Subject",
                            onClick = { showSubjectDialog = true },
                            fullWidth = false
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChipItem(
                                name = "All",
                                isSelected = selectedSubjectFilterId == null,
                                onClick = { onSubjectFilterSelected(null) }
                            )
                        }

                        items(subjects) { subject ->
                            FilterChipItem(
                                name = subject.name,
                                colorKey = subject.colorKey,
                                isSelected = selectedSubjectFilterId == subject.id,
                                onClick = { onSubjectFilterSelected(subject.id) }
                            )
                        }
                    }
                }

                // Task List
                if (tasks.isEmpty()) {
                    item {
                        CalmWeekEmptyState(
                            title = "No Tasks Scheduled",
                            description = "Your week is a blank page. Let's plan one small step.",
                            actionLabel = "Add Study Task",
                            onActionClick = {
                                selectedTaskToEdit = null
                                showTaskSheet = true
                            }
                        )
                    }
                } else {
                    items(tasks, key = { it.id }) { task ->
                        StudyTaskItem(
                            task = task,
                            onToggleCompletion = { onToggleTaskCompletion(task) },
                            onStartSession = { onStartSessionForTask(task.id, task.title) },
                            onDeleteClick = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }

    if (showSubjectDialog) {
        SubjectDialog(
            onDismissRequest = { showSubjectDialog = false },
            onSaveSubject = { name, desc, color ->
                onSaveSubject(name, desc, color)
                showSubjectDialog = false
            }
        )
    }

    if (showTaskSheet) {
        TaskCreateSheet(
            subjects = subjects,
            existingTask = selectedTaskToEdit,
            onDismissRequest = { showTaskSheet = false },
            onSaveTask = { taskId, subjectId, title, desc, date, time, duration, priority ->
                onSaveTask(taskId, subjectId, title, desc, date, time, duration, priority)
                showTaskSheet = false
            }
        )
    }
}

@Composable
private fun FilterChipItem(
    name: String,
    colorKey: String = "#8B7CF6",
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = parseHexColor(colorKey)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) color else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StudyTaskItem(
    task: StudyTask,
    onToggleCompletion: () -> Unit,
    onStartSession: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = task.status == TaskStatus.COMPLETED
    val subjectColor = parseHexColor(task.subjectColorKey ?: "#8B7CF6")

    CalmWeekCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = { onToggleCompletion() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (task.subjectName != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(subjectColor.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = task.subjectName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = subjectColor
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(task.priority.color.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.priority.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = task.priority.color
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )

                if (!task.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Est. ${task.estimatedDurationMinutes} mins ${if (!task.startTime.isNullOrEmpty()) "• Start: ${task.startTime}" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (!isCompleted) {
                IconButton(onClick = onStartSession) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start Study Session",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Task",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
