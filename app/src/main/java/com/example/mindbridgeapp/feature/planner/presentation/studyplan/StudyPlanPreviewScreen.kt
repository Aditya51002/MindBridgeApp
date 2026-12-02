package com.example.mindbridgeapp.feature.planner.presentation.studyplan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekErrorState
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekLoadingIndicator
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekSuccessMessage
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.ProposedStudySession
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyPlanPreviewCard(
    plan: GeneratedStudyPlan,
    isLoading: Boolean,
    errorMessage: String?,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onRemoveSession: (String) -> Unit,
    modifier: Modifier = Modifier,
    isAccepted: Boolean = false,
    isRejected: Boolean = false,
    isInteractive: Boolean = true,
    onEditSession: ((ProposedStudySession) -> Unit)? = null
) {
    var editingSession by remember { mutableStateOf<ProposedStudySession?>(null) }

    val statusLabel = when {
        isAccepted -> "ACCEPTED"
        isRejected -> "REJECTED"
        else -> plan.status.uppercase(Locale.US).ifBlank { "DRAFT" }
    }
    val statusContainerColor = when (statusLabel) {
        "ACCEPTED" -> MaterialTheme.colorScheme.secondaryContainer
        "REJECTED" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val statusContentColor = when (statusLabel) {
        "ACCEPTED" -> MaterialTheme.colorScheme.onSecondaryContainer
        "REJECTED" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    CalmWeekCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
    ) {
        Column(modifier = Modifier.padding(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Generated",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${plan.sessions.size} proposed ${if (plan.sessions.size == 1) "session" else "sessions"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                SessionMetaBadge(
                    text = statusLabel,
                    containerColor = statusContainerColor,
                    contentColor = statusContentColor
                )
            }

            if (!plan.subject.isNullOrBlank() || !plan.units.isNullOrBlank() || !plan.examDate.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    plan.subject?.takeIf { it.isNotBlank() }?.let { subject ->
                        SessionMetaBadge(
                            text = subject,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    plan.units?.takeIf { it.isNotBlank() }?.let { units ->
                        SessionMetaBadge(
                            text = units,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    plan.examDate?.takeIf { it.isNotBlank() }?.let { examDate ->
                        SessionMetaBadge(
                            text = "Exam: ${DateUtils.formatDateForDisplay(examDate)}",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = plan.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            plan.explanation?.takeIf { it.isNotBlank() && it != plan.summary }?.let { note ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (plan.sessions.isEmpty() && !isRejected) {
                Text(
                    text = "All proposed sessions were removed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                val editable = isInteractive && !isAccepted && !isRejected && !isLoading
                plan.sessions.forEach { session ->
                    ProposedSessionItem(
                        session = session,
                        canEdit = editable && onEditSession != null,
                        canRemove = editable,
                        onEdit = { editingSession = session },
                        onRemove = { onRemoveSession(session.temporaryId) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            AnimatedVisibility(visible = errorMessage != null) {
                errorMessage?.let { msg ->
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        CalmWeekErrorState(
                            title = "Could Not Update Plan",
                            message = msg,
                            retryLabel = null
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isAccepted) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    CalmWeekSuccessMessage(
                        message = "Study plan accepted and saved to your planner."
                    )
                }
            }

            AnimatedVisibility(visible = isRejected) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Plan dismissed. Ask CalmWeek AI anytime to generate a new plan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (isInteractive && !isAccepted && !isRejected) {
                Spacer(modifier = Modifier.height(12.dp))

                if (isLoading) {
                    CalmWeekLoadingIndicator(
                        message = "Saving study plan...",
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalmWeekOutlinedButton(
                            text = "Reject",
                            onClick = onReject,
                            icon = Icons.Default.Close,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )

                        CalmWeekPrimaryButton(
                            text = "Accept Plan",
                            onClick = onAccept,
                            enabled = plan.sessions.isNotEmpty(),
                            icon = Icons.Default.Check,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                    }
                }
            }
        }
    }

    editingSession?.let { target ->
        EditProposedSessionDialog(
            session = target,
            onDismiss = { editingSession = null },
            onSave = { updated ->
                onEditSession?.invoke(updated)
                editingSession = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProposedSessionItem(
    session: ProposedStudySession,
    canEdit: Boolean,
    canRemove: Boolean,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subjectLabel = formatSubjectLabel(session.subjectId)
    val sessionTypeLabel = formatSessionTypeLabel(session.sessionType)
    val formattedDate = DateUtils.formatDateForDisplay(session.date)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SessionMetaBadge(
                        text = subjectLabel,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    SessionMetaBadge(
                        text = sessionTypeLabel,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    SessionMetaBadge(
                        text = session.priority.label,
                        containerColor = session.priority.color.copy(alpha = 0.16f),
                        contentColor = session.priority.color
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (session.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = session.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$formattedDate • ${session.startTime} - ${session.endTime} (${session.durationMinutes} min)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (canEdit) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit session",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (canRemove) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove session",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditProposedSessionDialog(
    session: ProposedStudySession,
    onDismiss: () -> Unit,
    onSave: (ProposedStudySession) -> Unit
) {
    var title by remember { mutableStateOf(session.title) }
    var date by remember { mutableStateOf(session.date) }
    var startTime by remember { mutableStateOf(session.startTime) }
    var durationText by remember { mutableStateOf(session.durationMinutes.toString()) }
    var priority by remember { mutableStateOf(session.priority) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Proposed Session") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Session Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Duration (minutes)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { option ->
                        FilterChip(
                            selected = priority == option,
                            onClick = { priority = option },
                            label = { Text(option.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val mins = durationText.toIntOrNull()?.coerceIn(5, 360) ?: session.durationMinutes
                    onSave(
                        session.copy(
                            title = title.trim().ifBlank { session.title },
                            date = date.trim().ifBlank { session.date },
                            startTime = startTime.trim().ifBlank { session.startTime },
                            durationMinutes = mins,
                            priority = priority
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun SessionMetaBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

private fun formatSubjectLabel(subjectId: String): String {
    if (subjectId.isBlank()) return "General"
    return subjectId
        .removePrefix("subj_")
        .replace("_", " ")
        .split(" ")
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            word.replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase(Locale.US) else ch.toString()
            }
        }
        .ifBlank { "General" }
}

private fun formatSessionTypeLabel(sessionType: String): String {
    return when (sessionType.uppercase(Locale.US)) {
        "SHORT_BREAK" -> "Short Break"
        "LONG_BREAK" -> "Long Break"
        "FOCUS" -> "Focus"
        else -> sessionType.replace("_", " ")
    }
}
