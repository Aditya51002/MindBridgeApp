package com.example.mindbridgeapp.feature.planner.presentation.session

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekProgressIndicator
import com.example.mindbridgeapp.feature.planner.domain.model.SessionStatus
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import com.example.mindbridgeapp.feature.planner.domain.model.StudySession
import com.example.mindbridgeapp.feature.planner.domain.timer.TimerState
import com.example.mindbridgeapp.feature.planner.reminder.StudyNotificationHelper

@Composable
fun StudySessionRoute(
    taskId: String?,
    taskTitle: String?,
    onFinishSession: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StudyTimerViewModel = hiltViewModel()
) {
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(timerState?.isFinished) {
        if (timerState?.isFinished == true && activeSession?.status == SessionStatus.RUNNING) {
            val session = activeSession ?: return@LaunchedEffect
            viewModel.finishSession(session.id) {
                StudyNotificationHelper.showBreakReminderNotification(
                    context,
                    title = "Focus Session Completed!",
                    message = "Great work on ${session.title}! Time for a 5-minute break."
                )
                Toast.makeText(context, "Session completed! Time for a break.", Toast.LENGTH_LONG).show()
                onFinishSession()
            }
        }
    }

    StudySessionScreen(
        taskTitle = taskTitle ?: "Standalone Focus Session",
        activeSession = activeSession,
        timerState = timerState,
        onStartSession = { duration, type ->
            viewModel.startSession(
                taskId = taskId,
                subjectId = null,
                title = taskTitle ?: "Focus Session",
                durationMinutes = duration,
                sessionType = type
            )
        },
        onPauseSession = { sessionId -> viewModel.pauseSession(sessionId) },
        onResumeSession = { sessionId -> viewModel.resumeSession(sessionId) },
        onFinishSession = { sessionId ->
            viewModel.finishSession(sessionId, onFinishSession)
        },
        onCancelSession = { sessionId ->
            viewModel.cancelSession(sessionId, onFinishSession)
        },
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudySessionScreen(
    taskTitle: String,
    activeSession: StudySession?,
    timerState: TimerState?,
    onStartSession: (durationMinutes: Int, type: SessionType) -> Unit,
    onPauseSession: (sessionId: String) -> Unit,
    onResumeSession: (sessionId: String) -> Unit,
    onFinishSession: (sessionId: String) -> Unit,
    onCancelSession: (sessionId: String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Study Session",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = activeSession?.title ?: taskTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Timer Dial Card
                CalmWeekCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val remainingSeconds = (timerState?.remainingMillis ?: (25 * 60 * 1000L)) / 1000
                        val minutes = remainingSeconds / 60
                        val seconds = remainingSeconds % 60
                        val formattedTime = String.format("%02d:%02d", minutes, seconds)

                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            fontSize = 64.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        CalmWeekProgressIndicator(
                            progress = timerState?.progress ?: 0f,
                            showPercentage = false,
                            height = 12.dp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val statusText = when (activeSession?.status) {
                            SessionStatus.RUNNING -> "Session in progress..."
                            SessionStatus.PAUSED -> "Session paused"
                            SessionStatus.COMPLETED -> "Session completed"
                            else -> "Ready to start focus"
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Preset Duration Options (if no active session)
                if (activeSession == null) {
                    Text(
                        text = "Choose Focus Preset",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CalmWeekOutlinedButton(
                            text = "25m Focus",
                            onClick = { onStartSession(25, SessionType.FOCUS) },
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                        CalmWeekOutlinedButton(
                            text = "5m Break",
                            onClick = { onStartSession(5, SessionType.SHORT_BREAK) },
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                        CalmWeekOutlinedButton(
                            text = "15m Break",
                            onClick = { onStartSession(15, SessionType.LONG_BREAK) },
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                    }
                } else {
                    val session = activeSession
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (session.status == SessionStatus.RUNNING) {
                            CalmWeekOutlinedButton(
                                text = "Pause",
                                onClick = { onPauseSession(session.id) },
                                icon = Icons.Default.Pause,
                                modifier = Modifier.weight(1f),
                                fullWidth = false
                            )
                        } else if (session.status == SessionStatus.PAUSED) {
                            CalmWeekOutlinedButton(
                                text = "Resume",
                                onClick = { onResumeSession(session.id) },
                                icon = Icons.Default.PlayArrow,
                                modifier = Modifier.weight(1f),
                                fullWidth = false
                            )
                        }

                        CalmWeekPrimaryButton(
                            text = "Finish",
                            onClick = { onFinishSession(session.id) },
                            icon = Icons.Default.Check,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    CalmWeekOutlinedButton(
                        text = "Cancel Session",
                        onClick = { onCancelSession(session.id) },
                        icon = Icons.Default.Close
                    )
                }
            }
        }
    }
}
