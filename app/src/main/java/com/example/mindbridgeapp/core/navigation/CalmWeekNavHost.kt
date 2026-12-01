package com.example.mindbridgeapp.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mindbridgeapp.core.ui.preview.DesignSystemShowcaseScreen
import com.example.mindbridgeapp.feature.assessment.presentation.history.AssessmentHistoryRoute
import com.example.mindbridgeapp.feature.assessment.presentation.introduction.AssessmentIntroductionRoute
import com.example.mindbridgeapp.feature.assessment.presentation.questionnaire.AssessmentQuestionnaireRoute
import com.example.mindbridgeapp.feature.assessment.presentation.questionnaire.AssessmentReviewRoute
import com.example.mindbridgeapp.feature.assessment.presentation.result.AssessmentResultRoute
import com.example.mindbridgeapp.feature.auth.presentation.AuthViewModel
import com.example.mindbridgeapp.feature.auth.presentation.forgotpassword.ForgotPasswordRoute
import com.example.mindbridgeapp.feature.auth.presentation.login.LoginRoute
import com.example.mindbridgeapp.feature.auth.presentation.onboarding.OnboardingScreen
import com.example.mindbridgeapp.feature.auth.presentation.register.RegisterRoute
import com.example.mindbridgeapp.feature.auth.presentation.splash.SplashRoute
import com.example.mindbridgeapp.feature.chatbot.presentation.chat.ChatRoute
import com.example.mindbridgeapp.feature.home.HomeRoute
import com.example.mindbridgeapp.feature.mood.presentation.history.MoodHistoryRoute
import com.example.mindbridgeapp.feature.planner.presentation.dashboard.PlannerDashboardRoute
import com.example.mindbridgeapp.feature.planner.presentation.history.StudyHistoryRoute
import com.example.mindbridgeapp.feature.planner.presentation.session.StudySessionRoute

@Composable
fun CalmWeekNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ScreenRoute.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ScreenRoute.Splash.route) {
            SplashRoute(
                onNavigateNext = { targetRoute ->
                    navController.navigate(targetRoute) {
                        popUpTo(ScreenRoute.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoute.Onboarding.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            OnboardingScreen(
                onOnboardingFinished = {
                    authViewModel.completeOnboarding {
                        navController.navigate(ScreenRoute.Login.route) {
                            popUpTo(ScreenRoute.Onboarding.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(ScreenRoute.Login.route) {
            LoginRoute(
                onLoginSuccess = {
                    navController.navigate(ScreenRoute.Home.route) {
                        popUpTo(ScreenRoute.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(ScreenRoute.Register.route)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(ScreenRoute.ForgotPassword.route)
                }
            )
        }

        composable(ScreenRoute.Register.route) {
            RegisterRoute(
                onRegisterSuccess = {
                    navController.navigate(ScreenRoute.Home.route) {
                        popUpTo(ScreenRoute.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoute.ForgotPassword.route) {
            ForgotPasswordRoute(
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoute.Home.route) {
            HomeRoute(
                onNavigateToRoute = { route ->
                    navController.navigate(route)
                },
                onLogoutSuccess = {
                    navController.navigate(ScreenRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoute.MoodHistory.route) {
            MoodHistoryRoute(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Assessment Routes
        composable(ScreenRoute.AssessmentIntro.route) {
            AssessmentIntroductionRoute(
                onStartAssessmentClick = {
                    navController.navigate(ScreenRoute.AssessmentQuestionnaire.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoute.AssessmentQuestionnaire.route) {
            AssessmentQuestionnaireRoute(
                onNavigateToReview = {
                    navController.navigate(ScreenRoute.AssessmentReview.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoute.AssessmentReview.route) {
            AssessmentReviewRoute(
                onSubmitSuccess = { assessmentId ->
                    navController.navigate(ScreenRoute.AssessmentResult.createRoute(assessmentId)) {
                        popUpTo(ScreenRoute.AssessmentIntro.route) { inclusive = true }
                    }
                },
                onEditQuestionClick = { _ ->
                    navController.popBackStack()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "${ScreenRoute.AssessmentResult.route}?assessmentId={assessmentId}",
            arguments = listOf(
                navArgument("assessmentId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val assessmentId = backStackEntry.arguments?.getString("assessmentId")
            AssessmentResultRoute(
                assessmentId = assessmentId,
                onRetakeClick = {
                    navController.navigate(ScreenRoute.AssessmentQuestionnaire.route) {
                        popUpTo(ScreenRoute.Home.route)
                    }
                },
                onHistoryClick = {
                    navController.navigate(ScreenRoute.AssessmentHistory.route)
                },
                onHomeClick = {
                    navController.popBackStack(ScreenRoute.Home.route, inclusive = false)
                }
            )
        }

        composable(ScreenRoute.AssessmentHistory.route) {
            AssessmentHistoryRoute(
                onSelectAssessment = { assessmentId ->
                    navController.navigate(ScreenRoute.AssessmentResult.createRoute(assessmentId))
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Planner Routes
        composable(ScreenRoute.PlannerDashboard.route) {
            PlannerDashboardRoute(
                onStartSessionForTask = { taskId, title ->
                    navController.navigate(ScreenRoute.StudySession.createRoute(taskId, title))
                },
                onNavigateToAIPlanner = {
                    navController.navigate(ScreenRoute.AISupport.route)
                },
                onNavigateToHistory = {
                    navController.navigate(ScreenRoute.StudyHistory.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "${ScreenRoute.StudySession.route}?taskId={taskId}&taskTitle={taskTitle}",
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("taskTitle") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            val taskTitle = backStackEntry.arguments?.getString("taskTitle")
            StudySessionRoute(
                taskId = taskId,
                taskTitle = taskTitle,
                onFinishSession = {
                    navController.popBackStack()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoute.StudyHistory.route) {
            StudyHistoryRoute(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }



        // AI Assistant Route
        composable(ScreenRoute.AISupport.route) {
            ChatRoute(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoute.DesignSystemShowcase.route) {
            DesignSystemShowcaseScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
