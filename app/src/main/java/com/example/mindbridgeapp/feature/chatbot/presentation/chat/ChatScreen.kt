package com.example.mindbridgeapp.feature.chatbot.presentation.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekErrorState
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekTextField
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.MessageRole
import com.example.mindbridgeapp.feature.chatbot.presentation.ChatViewModel
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.presentation.studyplan.StudyPlanPreviewCard
import com.example.mindbridgeapp.feature.planner.presentation.studyplan.StudyPlanPreviewViewModel
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val defaultSuggestedPrompts = listOf(
    "Create a study plan for my upcoming exams.",
    "I'm feeling stressed about exams.",
    "Help me organize my study routine.",
    "I need a quick relaxation exercise.",
    "I'm struggling to stay motivated.",
    "Help me reflect on how my week is going."
)

@Composable
fun ChatRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    chatViewModel: ChatViewModel = hiltViewModel(),
    studyPlanViewModel: StudyPlanPreviewViewModel = hiltViewModel()
) {
    val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()
    val conversations by chatViewModel.conversations.collectAsStateWithLifecycle()
    val messages by chatViewModel.currentMessages.collectAsStateWithLifecycle()
    val studyPlanState by studyPlanViewModel.uiState.collectAsStateWithLifecycle()

    ChatScreen(
        uiState = uiState,
        conversations = conversations,
        messages = messages,
        studyPlanState = studyPlanState,
        onSendMessage = { chatViewModel.sendMessage(it) },
        onStartNewChat = { chatViewModel.startNewConversation() },
        onSelectConversation = { chatViewModel.selectConversation(it) },
        onDeleteConversation = { chatViewModel.deleteConversation(it) },
        onToggleMoodContext = { chatViewModel.toggleMoodContext(it) },
        onToggleAssessmentContext = { chatViewModel.toggleAssessmentContext(it) },
        onToggleStudyContext = { chatViewModel.toggleStudyContext(it) },
        onSyncPreviewPlan = { studyPlanViewModel.setPreviewPlan(it) },
        onAcceptPlan = { studyPlanViewModel.acceptPlan() },
        onRejectPlan = { studyPlanViewModel.rejectPlan() },
        onRemoveSession = { studyPlanViewModel.removeSession(it) },
        onClearError = { chatViewModel.clearError() },
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    uiState: com.example.mindbridgeapp.feature.chatbot.presentation.ChatUiState,
    conversations: List<Conversation>,
    messages: List<ChatMessage>,
    studyPlanState: com.example.mindbridgeapp.feature.planner.presentation.studyplan.StudyPlanPreviewUiState,
    onSendMessage: (String) -> Unit,
    onStartNewChat: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onToggleMoodContext: (Boolean) -> Unit,
    onToggleAssessmentContext: (Boolean) -> Unit,
    onToggleStudyContext: (Boolean) -> Unit,
    onAcceptPlan: () -> Unit,
    onRejectPlan: () -> Unit,
    onRemoveSession: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSyncPreviewPlan: (GeneratedStudyPlan) -> Unit = {},
    onClearError: () -> Unit = {}
) {
    var inputText by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    val jsonParser = remember { Json { ignoreUnknownKeys = true } }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "CalmWeek AI",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Your supportive wellness companion",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onStartNewChat) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "New Chat")
                    }
                    IconButton(onClick = { showHistorySheet = true }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.List, contentDescription = "Chat History")
                    }
                    IconButton(onClick = { showSettingsSheet = true }) {
                        Icon(imageVector = Icons.Default.Tune, contentDescription = "Context Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalmWeekTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = "",
                        placeholder = "Ask for a study plan or wellness support...",
                        modifier = Modifier.weight(1f),
                        singleLine = false
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank() && !uiState.isSending) {
                                onSendMessage(inputText.trim())
                                inputText = ""
                            }
                        },
                        enabled = inputText.isNotBlank() && !uiState.isSending,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank() && !uiState.isSending) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        if (uiState.isSending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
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
            Column(modifier = Modifier.fillMaxSize()) {
                val activeContexts = buildList {
                    if (uiState.contextPreferences.includeMoodSummary) add("Mood")
                    if (uiState.contextPreferences.includeAssessmentSummary) add("Stress Assessment")
                    if (uiState.contextPreferences.includeStudySummary) add("Study Progress")
                }

                AnimatedVisibility(visible = activeContexts.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Context:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        activeContexts.forEach { label ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = uiState.errorMessage != null) {
                    uiState.errorMessage?.let { error ->
                        CalmWeekErrorState(
                            title = "Message Error",
                            message = error,
                            retryLabel = "Dismiss",
                            onRetry = onClearError,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }

                if (messages.isEmpty() && !uiState.isSending) {
                    // Welcome View
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "What's on your mind today?",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Ask for a personalized study plan, talk through exam stress, or check in on your week.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        Text(
                            text = "Suggested Prompts",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            defaultSuggestedPrompts.forEachIndexed { index, prompt ->
                                PromptChip(
                                    text = prompt,
                                    isHighlighted = index == 0,
                                    onClick = {
                                        onSendMessage(prompt)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    // Chat Messages List
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(messages, key = { it.id }) { message ->
                            if (message.role == MessageRole.ASSISTANT && message.content.trim().startsWith("{") && message.content.contains("planId")) {
                                val parsedPlan = try {
                                    jsonParser.decodeFromString<GeneratedStudyPlan>(message.content.trim())
                                } catch (_: Exception) { null }

                                if (parsedPlan != null) {
                                    val isLatestMessage = message.id == messages.lastOrNull()?.id
                                    if (isLatestMessage) {
                                        LaunchedEffect(parsedPlan.planId) {
                                            onSyncPreviewPlan(parsedPlan)
                                        }
                                    }

                                    val matchesSyncedPlan = studyPlanState.generatedPlan?.planId == parsedPlan.planId
                                    val displayPlan = if (isLatestMessage && matchesSyncedPlan) {
                                        studyPlanState.generatedPlan ?: parsedPlan
                                    } else {
                                        parsedPlan
                                    }
                                    val isAccepted = isLatestMessage && studyPlanState.isAccepted && matchesSyncedPlan
                                    val isRejected = isLatestMessage && studyPlanState.isRejected

                                    StudyPlanPreviewCard(
                                        plan = displayPlan,
                                        isLoading = studyPlanState.isLoading && isLatestMessage,
                                        errorMessage = if (isLatestMessage) studyPlanState.errorMessage else null,
                                        isAccepted = isAccepted,
                                        isRejected = isRejected,
                                        isInteractive = isLatestMessage,
                                        onAccept = onAcceptPlan,
                                        onReject = onRejectPlan,
                                        onRemoveSession = onRemoveSession,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                } else {
                                    ChatMessageBubble(message = message)
                                }
                            } else {
                                ChatMessageBubble(message = message)
                            }
                        }

                        if (uiState.isSending) {
                            item {
                                TypingIndicatorBubble()
                            }
                        }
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
            onStartNewConversation = onStartNewChat,
            onDeleteConversation = onDeleteConversation,
            onDismissRequest = { showHistorySheet = false }
        )
    }

    if (showSettingsSheet) {
        ContextSettingsSheet(
            preferences = uiState.contextPreferences,
            onToggleMood = onToggleMoodContext,
            onToggleAssessment = onToggleAssessmentContext,
            onToggleStudy = onToggleStudyContext,
            onDismissRequest = { showSettingsSheet = false }
        )
    }
}

@Composable
private fun PromptChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    val bgColor = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val fgColor = if (isHighlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        if (isHighlighted) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = fgColor
        )
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == MessageRole.USER
    val bubbleColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    val dateStr = SimpleDateFormat("HH:mm", Locale.US).format(Date(message.createdAt))

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
                .background(bubbleColor)
                .padding(14.dp)
        ) {
            Column {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
private fun TypingIndicatorBubble() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "CalmWeek AI is thinking...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp
                )
            }
        }
    }
}
