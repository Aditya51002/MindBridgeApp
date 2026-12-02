package com.example.mindbridgeapp.feature.learningprofile.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAnswerDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningChoiceDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningQuestionDto
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Composable
fun LearningProfileRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LearningProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LearningProfileScreen(
        state = state,
        onBackClick = {
            if (state.mode != LearningProfileScreenMode.PROFILE && state.answers.isNotEmpty()) {
                viewModel.saveDraftAndThen(onBackClick)
            } else {
                onBackClick()
            }
        },
        onRetry = viewModel::refresh,
        onStart = viewModel::startAssessment,
        onSkip = viewModel::skipAssessment,
        onSingleSelected = viewModel::selectSingle,
        onMultipleToggled = viewModel::toggleMultiple,
        onOtherChanged = viewModel::updateOtherText,
        onNext = viewModel::nextQuestion,
        onPrevious = viewModel::previousQuestion,
        onEditQuestion = viewModel::editQuestion,
        onSubmit = viewModel::submitAssessment,
        onDelete = viewModel::deleteProfile,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningProfileScreen(
    state: LearningProfileUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onStart: () -> Unit,
    onSkip: () -> Unit,
    onSingleSelected: (String, String) -> Unit,
    onMultipleToggled: (String, String) -> Unit,
    onOtherChanged: (String, String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onEditQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    val title = when (state.mode) {
        LearningProfileScreenMode.QUESTION -> "Your learning profile"
        LearningProfileScreenMode.REVIEW -> "Review your answers"
        LearningProfileScreenMode.PROFILE -> "Learning profile"
        else -> "Learning & well-being"
    }

    Scaffold(
        topBar = {
            CalmWeekTopAppBar(title = title, onNavigateBack = onBackClick)
        },
        modifier = modifier
    ) { contentPadding ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(contentPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            AnimatedContent(targetState = state.mode, label = "learning-profile-screen") { mode ->
                when (mode) {
                    LearningProfileScreenMode.LOADING -> LoadingContent()
                    LearningProfileScreenMode.HOME -> HomeContent(
                        state = state,
                        onRetry = onRetry,
                        onStart = onStart,
                        onSkip = onSkip
                    )
                    LearningProfileScreenMode.QUESTION -> QuestionContent(
                        state = state,
                        onSingleSelected = onSingleSelected,
                        onMultipleToggled = onMultipleToggled,
                        onOtherChanged = onOtherChanged,
                        onNext = onNext,
                        onPrevious = onPrevious
                    )
                    LearningProfileScreenMode.REVIEW -> ReviewContent(
                        state = state,
                        onEditQuestion = onEditQuestion,
                        onSubmit = onSubmit,
                        onBack = onPrevious
                    )
                    LearningProfileScreenMode.PROFILE -> ProfileContent(
                        state = state,
                        onEdit = onStart,
                        onDelete = { showDeleteConfirmation = true }
                    )
                }
            }
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete learning profile?") },
            text = { Text("This removes your saved assessment answers, current profile, and profile history from your account.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirmation = false
                    onDelete()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun LoadingContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun HomeContent(
    state: LearningProfileUiState,
    onRetry: () -> Unit,
    onStart: () -> Unit,
    onSkip: () -> Unit
) {
    val status = state.profile?.status ?: "NOT_STARTED"
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        state.errorMessage?.let { ErrorMessage(it, onRetry) }
        CalmWeekCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    "A little about how you learn",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Your answers help MindBridge tailor study plans to your preferences. This is a non-clinical self-reflection, not a diagnosis. It takes about 5–7 minutes.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        CalmWeekCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoRow(Icons.Default.Lock, "Private to your account", "You can view, edit, skip, or delete this information.")
                InfoRow(Icons.Default.CheckCircle, "Used for personalization", "Study plans use your preferences. Wellness chat uses them only when you choose to share assessment context.")
            }
        }
        state.profile?.let {
            Text(
                when (status) {
                    "IN_PROGRESS" -> "Your progress is saved (${it.completionPercentage}%). Resume whenever you're ready."
                    "SKIPPED" -> "You skipped this earlier. You can complete it whenever it feels useful."
                    "NEEDS_UPDATING" -> "The questions have changed since your last assessment. Review and update your profile."
                    else -> "Your assessment is ready to continue."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        CalmWeekPrimaryButton(
            text = if (status == "IN_PROGRESS") "Resume assessment" else "Start assessment",
            onClick = onStart,
            enabled = state.definition != null
        )
        if (status == "NOT_STARTED" || status == "SKIPPED") {
            CalmWeekOutlinedButton(text = "Skip for now", onClick = onSkip)
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun QuestionContent(
    state: LearningProfileUiState,
    onSingleSelected: (String, String) -> Unit,
    onMultipleToggled: (String, String) -> Unit,
    onOtherChanged: (String, String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val question = state.currentQuestion ?: return
    val sectionNames = listOf("focus", "studyHabits", "motivation", "wellbeing", "learningPreferences", "goals")
    val sectionNumber = sectionNames.indexOf(question.category) + 1
    val selected = selectedValues(state.answers[question.id])
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Section $sectionNumber of 6 · ${categoryTitle(question.category)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Question ${state.currentQuestionIndex + 1} of ${state.definition?.questions?.size ?: 20}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(
            progress = { state.questionProgress / 100f },
            modifier = Modifier.fillMaxWidth()
        )
        val (categoryQuestion, categoryCount) = state.currentCategoryProgress
        Text("Section progress: $categoryQuestion of $categoryCount", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        CalmWeekCard(modifier = Modifier.animateContentSize()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(categoryTitle(question.category), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(question.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
        }
        Text(
            if (question.type == "multiple") "Choose all that apply" else "Choose one",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        question.choices.forEach { choice ->
            ChoiceCard(
                choice = choice,
                selected = choice.value in selected,
                multiple = question.type == "multiple",
                onClick = {
                    if (question.type == "multiple") onMultipleToggled(question.id, choice.value)
                    else onSingleSelected(question.id, choice.value)
                }
            )
        }
        if (question.allowOther && "other" in selected) {
            OutlinedTextField(
                value = state.answers[question.id]?.otherText.orEmpty(),
                onValueChange = { onOtherChanged(question.id, it.take(200)) },
                label = { Text("Tell us a little more") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            CalmWeekOutlinedButton(
                text = if (state.currentQuestionIndex == 0) "Exit" else "Previous",
                onClick = onPrevious,
                modifier = Modifier.weight(1f),
                fullWidth = false
            )
            CalmWeekPrimaryButton(
                text = if (state.currentQuestionIndex == (state.definition?.questions?.lastIndex ?: 19)) "Review answers" else "Next",
                onClick = onNext,
                enabled = selected.isNotEmpty() && !(question.allowOther && "other" in selected && state.answers[question.id]?.otherText.isNullOrBlank()),
                modifier = Modifier.weight(1f),
                fullWidth = false
            )
        }
    }
}

@Composable
private fun ChoiceCard(
    choice: LearningChoiceDto,
    selected: Boolean,
    multiple: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Card(
        modifier = Modifier.fillMaxWidth().toggleable(
            value = selected,
            role = if (multiple) Role.Checkbox else Role.RadioButton,
            onValueChange = { onClick() }
        ),
        shape = shape,
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (multiple) Checkbox(checked = selected, onCheckedChange = null)
            else RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(10.dp))
            Text(
                choice.label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ReviewContent(
    state: LearningProfileUiState,
    onEditQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    val questions = state.definition?.questions.orEmpty()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Check your responses. You can change any answer before creating your profile.", style = MaterialTheme.typography.bodyLarge)
        questions.forEachIndexed { index, question ->
            val answer = state.answers[question.id]
            CalmWeekCard(modifier = Modifier.fillMaxWidth().clickable { onEditQuestion(index) }) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(categoryTitle(question.category), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(question.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(answerLabels(question, answer), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        CalmWeekOutlinedButton(text = "Back to question", onClick = onBack)
        CalmWeekPrimaryButton(
            text = if (state.profile?.profileVersion != null && state.profile.profileVersion > 0) "Save profile" else "Create my profile",
            onClick = onSubmit,
            isLoading = state.isSubmitting
        )
    }
}

@Composable
private fun ProfileContent(
    state: LearningProfileUiState,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val questions = state.definition?.questions.orEmpty()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.profile?.status == "NEEDS_UPDATING") {
            Text(
                "The assessment has a newer version. Update your answers to keep these preferences current.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
        CalmWeekCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Your preferences, in your words", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "These are self-reported preferences, not fixed traits. You can update or delete them at any time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.profile?.profileVersion?.let { Text("Profile version $it", style = MaterialTheme.typography.labelMedium) }
            }
        }
        val categories = questions.map { it.category }.distinct()
        categories.forEach { category ->
            val items = questions.filter { it.category == category }
            CalmWeekCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(categoryTitle(category), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    items.forEach { question ->
                        Text(question.text, style = MaterialTheme.typography.labelLarge)
                        Text(
                            answerLabels(question, state.profile?.answers?.get(question.id)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        CalmWeekPrimaryButton(text = "Edit my answers", onClick = onEdit)
        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.DeleteOutline, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Delete learning profile")
        }
    }
}

@Composable
private fun ErrorMessage(message: String, onRetry: () -> Unit) {
    CalmWeekCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
            TextButton(onClick = onRetry) { Text("Retry") }
        }
    }
}

private fun answerLabels(question: LearningQuestionDto, answer: LearningAnswerDto?): String {
    val selected = selectedValues(answer)
    val labels = question.choices.filter { it.value in selected }.map { it.label }
    val detail = answer?.otherText?.takeIf { "other" in selected }
    return (labels + listOfNotNull(detail)).joinToString().ifBlank { "Not answered" }
}

private fun selectedValues(answer: LearningAnswerDto?): List<String> = when (val value = answer?.selected) {
    is JsonArray -> value.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
    is JsonPrimitive -> value.contentOrNull?.let(::listOf).orEmpty()
    else -> emptyList()
}

private fun categoryTitle(category: String): String = when (category) {
    "focus" -> "Focus & concentration"
    "studyHabits" -> "Study habits & time management"
    "motivation" -> "Motivation & goals"
    "wellbeing" -> "Stress & emotional management"
    "learningPreferences" -> "Learning preferences"
    "goals" -> "Goals & self-awareness"
    else -> category
}
