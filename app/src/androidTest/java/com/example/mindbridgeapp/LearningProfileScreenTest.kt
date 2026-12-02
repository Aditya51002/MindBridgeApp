package com.example.mindbridgeapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAssessmentDefinitionDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningChoiceDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningQuestionDto
import com.example.mindbridgeapp.feature.learningprofile.presentation.LearningProfileScreen
import com.example.mindbridgeapp.feature.learningprofile.presentation.LearningProfileScreenMode
import com.example.mindbridgeapp.feature.learningprofile.presentation.LearningProfileUiState
import org.junit.Rule
import org.junit.Test

class LearningProfileScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersOptionalAssessmentIntroduction() {
        composeRule.setContent {
            MaterialTheme {
                LearningProfileScreen(
                    state = LearningProfileUiState(
                        mode = LearningProfileScreenMode.HOME,
                        definition = definition
                    ),
                    onBackClick = {},
                    onRetry = {},
                    onStart = {},
                    onSkip = {},
                    onSingleSelected = { _, _ -> },
                    onMultipleToggled = { _, _ -> },
                    onOtherChanged = { _, _ -> },
                    onNext = {},
                    onPrevious = {},
                    onEditQuestion = {},
                    onSubmit = {},
                    onDelete = {}
                )
            }
        }

        composeRule.onNodeWithText("A little about how you learn").assertIsDisplayed()
        composeRule.onNodeWithText("Skip for now").assertIsDisplayed()
    }

    @Test
    fun rendersOneQuestionAndSelectionControls() {
        composeRule.setContent {
            MaterialTheme {
                LearningProfileScreen(
                    state = LearningProfileUiState(
                        mode = LearningProfileScreenMode.QUESTION,
                        definition = definition,
                        currentQuestionIndex = 0
                    ),
                    onBackClick = {},
                    onRetry = {},
                    onStart = {},
                    onSkip = {},
                    onSingleSelected = { _, _ -> },
                    onMultipleToggled = { _, _ -> },
                    onOtherChanged = { _, _ -> },
                    onNext = {},
                    onPrevious = {},
                    onEditQuestion = {},
                    onSubmit = {},
                    onDelete = {}
                )
            }
        }

        composeRule.onNodeWithText("How long can you focus?").assertIsDisplayed()
        composeRule.onNodeWithText("25–45 minutes").assertIsDisplayed()
        composeRule.onNodeWithText("Question 1 of 1").assertIsDisplayed()
    }

    private val definition = LearningAssessmentDefinitionDto(
        version = "learning-profile-v1",
        estimatedMinutes = 5,
        questions = listOf(
            LearningQuestionDto(
                id = "q1",
                category = "focus",
                text = "How long can you focus?",
                type = "single",
                choices = listOf(
                    LearningChoiceDto("under-15", "Less than 15 minutes"),
                    LearningChoiceDto("25-45", "25–45 minutes")
                )
            )
        )
    )
}
