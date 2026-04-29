package com.example.rantalks.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.rantalks.ui.screens.InputScreen
import com.example.rantalks.ui.screens.ManageQuestionsScreen
import com.example.rantalks.ui.screens.QuestionScreen
import com.example.rantalks.ui.screens.QuestionsListScreen
import com.example.rantalks.ui.viewmodel.JengaViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: JengaViewModel = hiltViewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Input.route
    ) {
        composable(
            route = Screen.Input.route,
            enterTransition = { fadeIn(tween(500)) },
            exitTransition = { fadeOut(tween(500)) }
        ) {
            InputScreen(
                onShowQuestion = { number ->
                    navController.navigate(Screen.Question.createRoute(number))
                },
                onManageQuestions = {
                    navController.navigate(Screen.Manage.route)
                }
            )
        }

        composable(
            route = Screen.Manage.route,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(500)
                ) + fadeIn()
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(500)
                ) + fadeOut()
            }
        ) {
            ManageQuestionsScreen(
                viewModel = viewModel,
                onViewAll = { navController.navigate(Screen.List.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.List.route,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                ) + fadeIn()
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(500)
                ) + fadeOut()
            }
        ) {
            QuestionsListScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Question.route,
            arguments = listOf(
                navArgument("number") { type = NavType.IntType }
            ),
            enterTransition = {
                scaleIn(tween(500)) + fadeIn()
            },
            exitTransition = {
                scaleOut(tween(500)) + fadeOut()
            }
        ) { backStackEntry ->
            val number = backStackEntry.arguments?.getInt("number") ?: 0
            QuestionScreen(
                number = number,
                viewModel = viewModel,
                onBack = {
                    viewModel.clearQuestion()
                    navController.popBackStack()
                }
            )
        }
    }
}
