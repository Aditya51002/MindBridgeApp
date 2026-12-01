package com.example.mindbridgeapp.feature.assessment.presentation.result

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.BentoCard
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.cards.SectionHeader
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekProgressIndicator
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.assessment.presentation.AssessmentViewModel

@Composable
fun AssessmentResultRoute(
    assessmentId: String?,
    onRetakeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenCalmCorner: () -> Unit = {},
    onOpenPlanner: () -> Unit = {},
    viewModel: AssessmentViewModel = hiltViewModel()
) {
    val resultState by if (!assessmentId.isNullOrEmpty()) {
        viewModel.getAssessmentById(assessmentId).collectAsStateWithLifecycle()
    } else {
        viewModel.latestAssessment.collectAsStateWithLifecycle()
    }

    AssessmentResultScreen(
        result = resultState,
        onRetakeClick = {
            viewModel.startNewAssessment()
            onRetakeClick()
        },
        onHistoryClick = onHistoryClick,
        onHomeClick = onHomeClick,
        onOpenCalmCorner = onOpenCalmCorner,
        onOpenPlanner = onOpenPlanner,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentResultScreen(
    result: AssessmentResultDomain?,
    onRetakeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenCalmCorner: () -> Unit = {},
    onOpenPlanner: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Assessment Result",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onHomeClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Home")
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
            if (result == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val category = result.category

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Result Overview Card
                    CalmWeekCard(
                        containerColor = category.color.copy(alpha = 0.12f),
                        borderColor = category.color.copy(alpha = 0.4f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(category.color)
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = category.label.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.surface
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "${result.totalScore} / ${result.maxScore}",
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = category.color,
                                fontSize = 44.sp
                            )

                            Text(
                                text = "Self-Reported Stress Score",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            CalmWeekProgressIndicator(
                                progress = result.totalScore.toFloat() / result.maxScore,
                                showPercentage = false,
                                color = category.color,
                                height = 10.dp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = category.summaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Recommendations Section
                    SectionHeader(
                        title = "Personalized Recommendations",
                        subtitle = "Supportive suggestions based on your responses"
                    )

                    result.recommendations.forEach { recommendation ->
                        BentoCard(
                            title = recommendation.title,
                            subtitle = recommendation.relatedCategory.label,
                            icon = Icons.Default.Lightbulb,
                            iconTint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Column {
                                Text(
                                    text = recommendation.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                                        .padding(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Suggested Action: ",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = recommendation.suggestedAction,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Disclaimer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Note: These recommendations are self-reflection tools for student wellness. If you feel overwhelmed, consider talking with a school counselor or trusted professional.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalmWeekOutlinedButton(
                            text = "Calm Corner",
                            onClick = onOpenCalmCorner,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                        CalmWeekOutlinedButton(
                            text = "Study Planner",
                            onClick = onOpenPlanner,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalmWeekOutlinedButton(
                            text = "Retake",
                            onClick = onRetakeClick,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                        CalmWeekOutlinedButton(
                            text = "History",
                            onClick = onHistoryClick,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                    }

                    CalmWeekPrimaryButton(
                        text = "Return to Dashboard",
                        onClick = onHomeClick
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
