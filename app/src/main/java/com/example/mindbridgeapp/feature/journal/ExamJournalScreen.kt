package com.example.mindbridgeapp.feature.journal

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.ui.bottomsheet.CalmWeekBottomSheet
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekEmptyState
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekMultilineTextField
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekTextField
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType
import java.util.UUID

data class ExamJournalEntryUi(
    val id: String = UUID.randomUUID().toString(),
    val date: String = DateUtils.getTodayLocalDate(),
    val prompt: String,
    val content: String,
    val mood: MoodType? = null
)

private val examJournalPrompts = listOf(
    "What is worrying you about your upcoming exams?",
    "Which subject is causing the most pressure?",
    "What did you accomplish today?",
    "What distracted you during your study session?",
    "What is one thing you want to improve tomorrow?"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamJournalScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExamJournalViewModel = hiltViewModel()
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<ExamJournalEntryUi?>(null) }
    var viewingEntry by remember { mutableStateOf<ExamJournalEntryUi?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Exam Stress Journal",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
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
                    editingEntry = null
                    showEditorSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "New Journal Entry")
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Your reflections are saved locally on this device and sync automatically when online.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (entries.isEmpty()) {
                    item {
                        CalmWeekEmptyState(
                            title = "No Journal Reflections Yet",
                            description = "Write down what's on your mind during exam preparation to clear mental clutter.",
                            actionLabel = "Write Reflection",
                            onActionClick = {
                                editingEntry = null
                                showEditorSheet = true
                            }
                        )
                    }
                } else {
                    items(entries, key = { it.id }) { entry ->
                        CalmWeekCard(
                            onClick = { viewingEntry = entry }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    entry.mood?.let { mood ->
                                        Text(text = mood.emoji, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = DateUtils.formatDateForDisplay(entry.date),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Row {
                                    IconButton(
                                        onClick = {
                                            editingEntry = entry
                                            showEditorSheet = true
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit entry",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteEntry(entry.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete entry",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            Text(
                                text = entry.prompt,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = entry.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditorSheet) {
        JournalEditorSheet(
            existing = editingEntry,
            onDismiss = { showEditorSheet = false },
            onSave = { prompt, content, mood ->
                viewModel.saveEntry(
                    existingId = editingEntry?.id,
                    prompt = prompt,
                    content = content,
                    mood = mood
                )
                showEditorSheet = false
            }
        )
    }

    viewingEntry?.let { entry ->
        CalmWeekBottomSheet(onDismissRequest = { viewingEntry = null }) {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                Text(
                    text = DateUtils.formatDateForDisplay(entry.date),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = entry.prompt,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = entry.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(18.dp))
                CalmWeekOutlinedButton(
                    text = "Close",
                    onClick = { viewingEntry = null }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun JournalEditorSheet(
    existing: ExamJournalEntryUi?,
    onDismiss: () -> Unit,
    onSave: (prompt: String, content: String, mood: MoodType?) -> Unit
) {
    var selectedPrompt by remember { mutableStateOf(existing?.prompt ?: examJournalPrompts.first()) }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var selectedMood by remember { mutableStateOf(existing?.mood) }

    CalmWeekBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = if (existing == null) "New Exam Reflection" else "Edit Reflection",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Choose a prompt",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                examJournalPrompts.forEach { prompt ->
                    val isSelected = prompt == selectedPrompt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { selectedPrompt = prompt }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            CalmWeekTextField(
                value = selectedPrompt,
                onValueChange = { selectedPrompt = it },
                label = "Prompt"
            )

            Spacer(modifier = Modifier.height(10.dp))

            CalmWeekMultilineTextField(
                value = content,
                onValueChange = { content = it },
                label = "Your reflection",
                placeholder = "Write freely about your exam preparation...",
                minHeight = 100.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Optional mood tag",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MoodType.entries.forEach { mood ->
                    val isSelected = selectedMood == mood
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { selectedMood = if (isSelected) null else mood }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = mood.emoji, fontSize = 18.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            CalmWeekPrimaryButton(
                text = "Save Reflection",
                enabled = content.isNotBlank(),
                onClick = { onSave(selectedPrompt.ifBlank { "Exam Reflection" }, content.trim(), selectedMood) }
            )
        }
    }
}
