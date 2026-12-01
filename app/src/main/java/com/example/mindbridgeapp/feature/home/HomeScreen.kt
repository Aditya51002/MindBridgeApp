package com.example.mindbridgeapp.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Psychology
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.navigation.ScreenRoute
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.BentoCard
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.cards.SectionHeader
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekSuccessMessage
import com.example.mindbridgeapp.feature.auth.presentation.AuthViewModel
import com.example.mindbridgeapp.feature.mood.domain.model.DayMoodItem
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType
import com.example.mindbridgeapp.feature.mood.presentation.DashboardMoodUiState
import com.example.mindbridgeapp.feature.mood.presentation.MoodViewModel
import com.example.mindbridgeapp.feature.mood.presentation.checkin.MoodCheckInSheet

@Composable
fun HomeRoute(
    onNavigateToRoute: (String) -> Unit,
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    moodViewModel: MoodViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val dashboardState by moodViewModel.dashboardState.collectAsStateWithLifecycle()
    val saveState by moodViewModel.saveState.collectAsStateWithLifecycle()

    HomeScreen(
        dashboardState = dashboardState,
        saveState = saveState,
        onNavigateToRoute = onNavigateToRoute,
        onSaveMoodCheckIn = { mood, intensity, note ->
            moodViewModel.saveCheckIn(mood, intensity, note) {
                // Success
            }
        },
        onLogoutClick = {
            authViewModel.logout(onLogoutSuccess)
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    dashboardState: DashboardMoodUiState,
    saveState: com.example.mindbridgeapp.core.common.Result<MoodEntryDomain>?,
    onNavigateToRoute: (String) -> Unit,
    onSaveMoodCheckIn: (MoodType, Int, String?) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCheckInSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = dashboardState.greeting,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = DateUtils.formatDateForDisplay(DateUtils.getTodayLocalDate()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { /* Non-functional placeholder */ }) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = "Notifications"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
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
            if (dashboardState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                HomeDashboardContent(
                    dashboardState = dashboardState,
                    saveState = saveState,
                    onOpenCheckIn = { showCheckInSheet = true },
                    onNavigateToRoute = onNavigateToRoute,
                    onLogoutClick = onLogoutClick
                )
            }
        }
    }

    if (showCheckInSheet) {
        MoodCheckInSheet(
            existingEntry = dashboardState.todayEntry,
            onDismissRequest = { showCheckInSheet = false },
            onSaveCheckIn = { mood, intensity, note ->
                onSaveMoodCheckIn(mood, intensity, note)
                showCheckInSheet = false
            }
        )
    }
}

@Composable
private fun HomeDashboardContent(
    dashboardState: DashboardMoodUiState,
    saveState: com.example.mindbridgeapp.core.common.Result<MoodEntryDomain>?,
    onOpenCheckIn: () -> Unit,
    onNavigateToRoute: (String) -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (saveState is com.example.mindbridgeapp.core.common.Result.Success) {
            CalmWeekSuccessMessage(message = "Your daily mood check-in has been saved!")
        }

        // Daily Mood Bento Card
        BentoCard(
            title = "Today's Mood Status",
            subtitle = if (dashboardState.todayEntry == null) "Not checked in yet today" else "Checked in for today",
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ) {
            if (dashboardState.todayEntry != null) {
                val entry = dashboardState.todayEntry
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = entry.mood.emoji, fontSize = 40.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.mood.label,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Intensity level: ${entry.intensity}/5",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!entry.note.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"${entry.note}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                CalmWeekOutlinedButton(
                    text = "Edit Today's Check-in",
                    onClick = onOpenCheckIn,
                    fullWidth = true
                )
            } else {
                Text(
                    text = "Take a moment to record your mood and build self-awareness during your exam week.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                CalmWeekPrimaryButton(
                    text = "Complete Daily Check-in",
                    onClick = onOpenCheckIn
                )
            }
        }

        // Weekly Mood Overview
        CalmWeekCard {
            SectionHeader(
                title = "Weekly Mood Overview",
                subtitle = "This week's daily check-in pattern",
                actionText = "History",
                onActionClick = { onNavigateToRoute(ScreenRoute.MoodHistory.route) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dashboardState.weeklyDayItems.forEach { dayItem ->
                    WeeklyDayColumn(dayItem = dayItem)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Wellness Summary Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Check-ins completed this week: ${dashboardState.weeklyCheckInCount}/7. Consistent daily reflection helps balance study habits.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Quick Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CalmWeekOutlinedButton(
                text = "Stress Assessment",
                onClick = { onNavigateToRoute(ScreenRoute.AssessmentIntro.route) },
                icon = Icons.Default.Psychology,
                modifier = Modifier.weight(1f),
                fullWidth = false
            )
            CalmWeekOutlinedButton(
                text = "Mood History",
                onClick = { onNavigateToRoute(ScreenRoute.MoodHistory.route) },
                icon = Icons.Default.History,
                modifier = Modifier.weight(1f),
                fullWidth = false
            )
        }

        // Quick Access Bento Grid for Future Modules
        SectionHeader(title = "Future Wellness Modules", subtitle = "Coming soon in upcoming phases")

        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FutureFeatureCard(
                title = "Study Planner",
                subtitle = "Active • Phase 5",
                onClick = { onNavigateToRoute(ScreenRoute.PlannerDashboard.route) },
                modifier = Modifier.weight(1f)
            )
            FutureFeatureCard(
                title = "AI Support",
                subtitle = "Active • Phase 6",
                onClick = { onNavigateToRoute(ScreenRoute.AISupport.route) },
                modifier = Modifier.weight(1f)
            )
        }

        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FutureFeatureCard(
                title = "Wellness Insights",
                subtitle = "Active • Phase 7",
                onClick = { onNavigateToRoute(ScreenRoute.Insights.route) },
                modifier = Modifier.weight(1f)
            )
            FutureFeatureCard(
                title = "Nearby Support",
                subtitle = "Active • Phase 8",
                onClick = { onNavigateToRoute(ScreenRoute.NearbySupport.route) },
                modifier = Modifier.weight(1f)
            )
            FutureFeatureCard(
                title = "UI Showcase",
                subtitle = "Design System",
                onClick = { onNavigateToRoute(ScreenRoute.DesignSystemShowcase.route) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Logout Button
        CalmWeekOutlinedButton(
            text = "Log Out",
            onClick = onLogoutClick
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun WeeklyDayColumn(
    dayItem: DayMoodItem,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = dayItem.dayLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (dayItem.moodEntry != null) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
                .border(
                    width = 1.dp,
                    color = if (dayItem.moodEntry != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (dayItem.moodEntry != null) {
                Text(text = dayItem.moodEntry.mood.emoji, fontSize = 18.sp)
            } else {
                Text(text = "—", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
private fun FutureFeatureCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    BentoCard(
        title = title,
        subtitle = subtitle,
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        onClick = onClick,
        modifier = modifier
    )
}
