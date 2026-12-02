package com.example.mindbridgeapp.feature.planner.presentation.aiplanner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopBarAction
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekErrorState
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekLoadingIndicator
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekTextField
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.presentation.chat.ConversationHistorySheet
import com.example.mindbridgeapp.feature.planner.domain.model.ProposedStudySession
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlanStatus
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.presentation.studyplan.StudyPlanPreviewCard

@Composable
fun AIStudyPlannerRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AIStudyPlannerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val conversations by viewModel.studyConversations.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val previousPlans by viewModel.previousPlans.collectAsStateWithLifecycle()

    AIStudyPlannerScreen(
        uiState = uiState,
        conversations = conversations,
        subjects = subjects,
        previousPlans = previousPlans,
        onGeneratePlan = { selectedSubjects, examDate, requirements, availability ->
            viewModel.generatePlan(selectedSubjects, examDate, requirements, availability)
        },
        onAcceptPlan = { viewModel.acceptPlan() },
        onRejectPlan = { viewModel.rejectPlan() },
        onEditSession = { viewModel.updateSession(it) },
        onRemoveSession = { viewModel.removeSession(it) },
        onNewPlanSession = { viewModel.startNewPlanSession() },
        onSelectConversation = { viewModel.selectConversation(it) },
        onDeleteConversation = { viewModel.deleteConversation(it) },
        onClearError = { viewModel.clearError() },
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AIStudyPlannerScreen(
    uiState: AIStudyPlannerUiState,
    conversations: List<Conversation>,
    subjects: List<Subject>,
    previousPlans: List<StudyPlan>,
    onGeneratePlan: (List<String>, String, String, String) -> Unit,
    onAcceptPlan: () -> Unit,
    onRejectPlan: () -> Unit,
    onEditSession: (ProposedStudySession) -> Unit,
    onRemoveSession: (String) -> Unit,
    onNewPlanSession: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onClearError: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubjects by remember { mutableStateOf(setOf<String>()) }
    var examDate by remember { mutableStateOf("") }
    var availability by remember { mutableStateOf("3 hours daily (evenings)") }
    var requirements by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }

    val previewState = uiState.previewState

    Scaffold(
        topBar = {
            CalmWeekTopAppBar(
                title = "AI Study Planner",
                subtitle = "Smart exam schedule builder",
                onNavigateBack = onBackClick,
                actions = {
                    CalmWeekTopBarAction(
                        icon = Icons.Default.Add,
                        contentDescription = "New Study Plan",
                        onClick = {
                            requirements = ""
                            onNewPlanSession()
                        }
                    )
                    CalmWeekTopBarAction(
                        icon = Icons.AutoMirrored.Filled.List,
                        contentDescription = "Study Plan History",
                        onClick = { showHistorySheet = true }
                    )
                }
            )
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
                item {
                    CalmWeekCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Build Your Exam Schedule",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (subjects.isNotEmpty()) {
                                Text(
                                    text = "Subjects to prioritize",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    subjects.forEach { subject ->
                                        val isSelected = selectedSubjects.contains(subject.name)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedSubjects = if (isSelected) {
                                                    selectedSubjects - subject.name
                                                } else {
                                                    selectedSubjects + subject.name
                                                }
                                            },
                                            label = { Text(subject.name) }
                                        )
                                    }
                                }
                            }

                            CalmWeekTextField(
                                value = examDate,
                                onValueChange = { examDate = it },
                                label = "Target Exam Date (optional)",
                                placeholder = "e.g. 2026-12-18"
                            )

                            CalmWeekTextField(
                                value = availability,
                                onValueChange = { availability = it },
                                label = "Daily Availability",
                                placeholder = "e.g. 3 hours/day after 5 PM"
                            )

                            CalmWeekTextField(
                                value = requirements,
                                onValueChange = { requirements = it },
                                label = "Topics, Units & Goals",
                                placeholder = "e.g. Cover DBMS normalization and Java concurrency with short breaks",
                                singleLine = false
                            )

                            CalmWeekPrimaryButton(
                                text = "Generate Study Plan",
                                icon = Icons.Default.AutoAwesome,
                                isLoading = previewState.isLoading && previewState.generatedPlan == null,
                                enabled = (requirements.isNotBlank() || selectedSubjects.isNotEmpty()) && !previewState.isLoading,
                                onClick = {
                                    onGeneratePlan(
                                        selectedSubjects.toList(),
                                        examDate,
                                        requirements.ifBlank { "Create a balanced revision plan for my selected subjects." },
                                        availability
                                    )
                                }
                            )
                        }
                    }
                }

                if (previewState.isLoading && previewState.generatedPlan == null) {
                    item {
                        CalmWeekLoadingIndicator(
                            message = "Generating your personalized study schedule...",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    }
                }

                if (previewState.errorMessage != null && previewState.generatedPlan == null) {
                    item {
                        CalmWeekErrorState(
                            title = "Could Not Generate Plan",
                            message = previewState.errorMessage,
                            retryLabel = "Dismiss",
                            onRetry = onClearError
                        )
                    }
                }

                previewState.generatedPlan?.let { plan ->
                    item {
                        StudyPlanPreviewCard(
                            plan = plan,
                            isLoading = previewState.isLoading,
                            errorMessage = previewState.errorMessage,
                            isAccepted = previewState.isAccepted,
                            isRejected = previewState.isRejected,
                            isInteractive = true,
                            onAccept = onAcceptPlan,
                            onReject = onRejectPlan,
                            onEditSession = onEditSession,
                            onRemoveSession = onRemoveSession
                        )
                    }
                }

                if (previousPlans.isNotEmpty()) {
                    item {
                        Text(
                            text = "Previously Generated Plans",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    items(previousPlans, key = { it.id }) { plan ->
                        PreviousPlanCard(plan = plan)
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        ConversationHistorySheet(
            conversations = conversations,
            activeConversationId = uiState.activeConversationId,
            onSelectConversation = onSelectConversation,
            onStartNewConversation = onNewPlanSession,
            onDeleteConversation = onDeleteConversation,
            onDismissRequest = { showHistorySheet = false }
        )
    }
}

@Composable
private fun PreviousPlanCard(plan: StudyPlan) {
    val badgeBg = when (plan.status) {
        StudyPlanStatus.ACCEPTED, StudyPlanStatus.ACTIVE, StudyPlanStatus.COMPLETED ->
            MaterialTheme.colorScheme.secondaryContainer
        StudyPlanStatus.REJECTED -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val badgeFg = when (plan.status) {
        StudyPlanStatus.ACCEPTED, StudyPlanStatus.ACTIVE, StudyPlanStatus.COMPLETED ->
            MaterialTheme.colorScheme.onSecondaryContainer
        StudyPlanStatus.REJECTED -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    CalmWeekCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                plan.description?.takeIf { it.isNotBlank() }?.let { desc ->
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = plan.status.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg
                )
            }
        }
    }
}
