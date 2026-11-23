package com.example.mindbridgeapp.core.ui.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mindbridgeapp.core.designsystem.theme.CalmWeekTheme
import com.example.mindbridgeapp.core.ui.bottomsheet.CalmWeekBottomSheet
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekIconButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekSecondaryButton
import com.example.mindbridgeapp.core.ui.cards.BentoCard
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.cards.ProgressCard
import com.example.mindbridgeapp.core.ui.cards.RecommendationCard
import com.example.mindbridgeapp.core.ui.cards.SectionHeader
import com.example.mindbridgeapp.core.ui.dialogs.CalmWeekAlertDialog
import com.example.mindbridgeapp.core.ui.dialogs.CalmWeekConfirmationDialog
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekEmptyState
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekErrorState
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekLoadingIndicator
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekProgressIndicator
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekSuccessMessage
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekMultilineTextField
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekPasswordField
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekSearchField
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekTextField
import com.example.mindbridgeapp.core.ui.wellness.MoodSelector
import com.example.mindbridgeapp.core.ui.wellness.SleepOption
import com.example.mindbridgeapp.core.ui.wellness.SleepQualitySelector
import com.example.mindbridgeapp.core.ui.wellness.StressIndicator
import com.example.mindbridgeapp.core.ui.wellness.StressLevel
import com.example.mindbridgeapp.core.ui.wellness.WellnessScoreCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignSystemShowcaseScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDarkTheme by remember { mutableStateOf(false) }

    CalmWeekTheme(darkTheme = isDarkTheme) {
        var showAlertDialog by remember { mutableStateOf(false) }
        var showConfirmDialog by remember { mutableStateOf(false) }
        var showBottomSheet by remember { mutableStateOf(false) }

        // Local state for demonstration
        var textValue by remember { mutableStateOf("CalmWeek Student") }
        var passwordValue by remember { mutableStateOf("ExamStress2026") }
        var searchValue by remember { mutableStateOf("Mindfulness") }
        var multilineValue by remember { mutableStateOf("Feeling calm and focused after studying.") }

        var selectedMoodId by remember { mutableStateOf<String?>("good") }
        var currentStressLevel by remember { mutableStateOf(StressLevel.MODERATE) }
        var wellnessScore by remember { mutableIntStateOf(82) }
        var selectedSleepOption by remember { mutableStateOf<SleepOption?>(null) }
        val progressValue by remember { mutableFloatStateOf(0.68f) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Design System Showcase",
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
                        IconButton(onClick = { isDarkTheme = !isDarkTheme }) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.Nightlight,
                                contentDescription = "Toggle Theme"
                            )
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // 1. Buttons Section
                    SectionHeader(title = "Buttons", subtitle = "Pill shapes, loading, disabled, icons")
                    CalmWeekPrimaryButton(
                        text = "Primary Button",
                        onClick = { wellnessScore = (wellnessScore + 5).coerceAtMost(100) },
                        icon = Icons.Default.Add
                    )
                    CalmWeekPrimaryButton(
                        text = "Primary Button Loading",
                        onClick = {},
                        isLoading = true
                    )
                    CalmWeekSecondaryButton(
                        text = "Secondary Button",
                        onClick = {}
                    )
                    CalmWeekOutlinedButton(
                        text = "Outlined Button",
                        onClick = {}
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalmWeekIconButton(
                            icon = Icons.Default.Favorite,
                            contentDescription = "Favorite",
                            onClick = {}
                        )
                        CalmWeekIconButton(
                            icon = Icons.Default.Star,
                            contentDescription = "Star",
                            onClick = {},
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }

                    HorizontalDivider()

                    // 2. Cards & Bento Grid Section
                    SectionHeader(title = "Cards & Bento Grid", subtitle = "Soft surfaces and Bento cards")
                    CalmWeekCard {
                        Text(
                            text = "Standard CalmWeek Card",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Clean surface with subtle Neo-Brutalist border and soft corners.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    BentoCard(
                        title = "Bento Grid Card",
                        subtitle = "Designed for quick glanceable student metrics",
                        icon = Icons.Default.Star
                    ) {
                        Text(
                            text = "Bento cards format wellness content with clear visual hierarchy.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    ProgressCard(
                        title = "Study Balance Progress",
                        progress = progressValue,
                        progressText = "${(progressValue * 100).toInt()}% Goal"
                    )

                    RecommendationCard(
                        category = "Exam Stress Tip",
                        title = "5-Minute Box Breathing",
                        description = "Practice 4-4-4-4 breathing to lower heart rate and restore exam focus.",
                        onActionClick = {}
                    )

                    HorizontalDivider()

                    // 3. Inputs Section
                    SectionHeader(title = "Input Components", subtitle = "State-hoisted fields, passwords & search")
                    CalmWeekTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        label = "Student Name",
                        placeholder = "Enter name"
                    )

                    CalmWeekPasswordField(
                        value = passwordValue,
                        onValueChange = { passwordValue = it },
                        label = "Password"
                    )

                    CalmWeekSearchField(
                        query = searchValue,
                        onQueryChange = { searchValue = it },
                        placeholder = "Search relaxation audio..."
                    )

                    CalmWeekMultilineTextField(
                        value = multilineValue,
                        onValueChange = { multilineValue = it },
                        label = "Journaling Note"
                    )

                    HorizontalDivider()

                    // 4. Wellness UI Components
                    SectionHeader(title = "Wellness Components", subtitle = "Mood, stress, sleep & wellness score")
                    WellnessScoreCard(score = wellnessScore)

                    Text(
                        text = "How are you feeling right now?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    MoodSelector(
                        selectedMoodId = selectedMoodId,
                        onMoodSelected = { selectedMoodId = it.id }
                    )

                    StressIndicator(
                        level = currentStressLevel,
                        showScale = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CalmWeekOutlinedButton(
                            text = "Cycle Stress Level",
                            onClick = {
                                currentStressLevel = when (currentStressLevel) {
                                    StressLevel.LOW -> StressLevel.MODERATE
                                    StressLevel.MODERATE -> StressLevel.ELEVATED
                                    StressLevel.ELEVATED -> StressLevel.HIGH
                                    StressLevel.HIGH -> StressLevel.LOW
                                }
                            },
                            fullWidth = true
                        )
                    }

                    SleepQualitySelector(
                        selectedOption = selectedSleepOption,
                        onOptionSelected = { selectedSleepOption = it }
                    )

                    HorizontalDivider()

                    // 5. Dialogs & Bottom Sheet Section
                    SectionHeader(title = "Dialogs & Bottom Sheets", subtitle = "Interactive modal overlays")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalmWeekSecondaryButton(
                            text = "Alert Dialog",
                            onClick = { showAlertDialog = true },
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                        CalmWeekSecondaryButton(
                            text = "Confirm Dialog",
                            onClick = { showConfirmDialog = true },
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                    }
                    CalmWeekPrimaryButton(
                        text = "Open Bottom Sheet",
                        onClick = { showBottomSheet = true }
                    )

                    HorizontalDivider()

                    // 6. Feedback & Message States
                    SectionHeader(title = "Feedback States", subtitle = "Success, Error, Empty & Progress")
                    CalmWeekSuccessMessage(message = "Your daily mood check-in was recorded!")
                    CalmWeekProgressIndicator(
                        progress = progressValue,
                        label = "Daily Mindfulness Goal"
                    )
                    CalmWeekLoadingIndicator(message = "Syncing local wellness preferences...")
                    CalmWeekErrorState(
                        title = "Network Disconnected",
                        message = "Showing offline cached wellness exercises.",
                        onRetry = {}
                    )
                    CalmWeekEmptyState(
                        title = "No Journal Entries Yet",
                        description = "Start recording your thoughts to track your exam stress trends.",
                        actionLabel = "New Entry",
                        onActionClick = {}
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        // Dialog Triggers
        if (showAlertDialog) {
            CalmWeekAlertDialog(
                title = "Exam Prep Wellness Tip",
                message = "Remember to take a 10-minute break every hour during study sessions.",
                onDismissRequest = { showAlertDialog = false },
                onConfirm = { showAlertDialog = false }
            )
        }

        if (showConfirmDialog) {
            CalmWeekConfirmationDialog(
                title = "Reset Check-in Data?",
                message = "Are you sure you want to reset demo wellness status?",
                onConfirm = {
                    wellnessScore = 80
                    showConfirmDialog = false
                },
                onDismiss = { showConfirmDialog = false }
            )
        }

        if (showBottomSheet) {
            CalmWeekBottomSheet(
                onDismissRequest = { showBottomSheet = false }
            ) {
                Text(
                    text = "Wellness Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Choose an exercise to practice right now:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                CalmWeekPrimaryButton(
                    text = "5-Min Guided Meditation",
                    onClick = { showBottomSheet = false }
                )
                Spacer(modifier = Modifier.height(10.dp))
                CalmWeekSecondaryButton(
                    text = "Exam Relaxation Breathing",
                    onClick = { showBottomSheet = false }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
