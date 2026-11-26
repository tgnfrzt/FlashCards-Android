package com.example.flashcards.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.flashcards.data.tools.DocumentMerger
import com.example.flashcards.data.tools.PdfToDocxConverter
import com.example.flashcards.ui.screens.errorqueue.ErrorQueueScreen
import com.example.flashcards.ui.screens.flashcards.EditFlashcardScreen
import com.example.flashcards.ui.screens.flashcards.FlashcardListScreen
import com.example.flashcards.ui.screens.groups.ManageGroupsScreen
import com.example.flashcards.ui.screens.home.HomeScreen
import com.example.flashcards.ui.screens.importflow.ImportScreen
import com.example.flashcards.ui.screens.importflow.ReviewImportScreen
import com.example.flashcards.ui.screens.main.MainScreen
import com.example.flashcards.ui.screens.messages.MessagesScreen
import com.example.flashcards.ui.screens.quiz.QuizResultScreen
import com.example.flashcards.ui.screens.quiz.QuizScreen
import com.example.flashcards.ui.screens.settings.SettingsScreen
import com.example.flashcards.ui.screens.stats.StatsScreen
import com.example.flashcards.ui.screens.tools.ToolsScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    converter: PdfToDocxConverter,
    merger: DocumentMerger,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.HOME,
        modifier = modifier
    ) {
        composable(NavRoutes.HOME) {
            MainScreen(
                onStartLearningClick = { navController.navigate("quiz/0") },
                onStartErrorQueueClick = { navController.navigate("quiz/incorrect") },
                onStartMultiQuiz = { groupIds -> navController.navigate(NavRoutes.quizMulti(groupIds)) },
                onGroupClick = { groupId -> navController.navigate(NavRoutes.flashcardList(groupId)) },
                onSettingsClick = { navController.navigate(NavRoutes.SETTINGS) },
                onMessagesClick = { navController.navigate(NavRoutes.MESSAGES) },
                onImportClick = { navController.navigate(NavRoutes.IMPORT) },
                toolsContent = {
                    ToolsScreen(
                        converter = converter,
                        merger = merger
                    )
                },
                errorQueueContent = {
                    ErrorQueueScreen(
                        onStartErrorQuiz = { navController.navigate("quiz/incorrect") }
                    )
                }
            )
        }

        composable(NavRoutes.MANAGE_GROUPS) {
            ManageGroupsScreen(
                onBack = { navController.popBackStack() },
                onStartMultiQuiz = { groupIds ->
                    navController.navigate(NavRoutes.quizMulti(groupIds))
                },
                onGroupClick = { groupId ->
                    navController.navigate(NavRoutes.flashcardList(groupId))
                },
                onImportClick = { navController.navigate(NavRoutes.IMPORT) }
            )
        }

        composable(NavRoutes.IMPORT) {
            ImportScreen(
                onBack = { navController.popBackStack() },
                onNavigateToReview = { groupName ->
                    navController.navigate(NavRoutes.reviewImport(groupName))
                }
            )
        }

        composable(
            route = NavRoutes.REVIEW_IMPORT,
            arguments = listOf(navArgument("groupName") { type = NavType.StringType })
        ) { backStack ->
            val groupName = backStack.arguments?.getString("groupName") ?: ""
            ReviewImportScreen(
                initialGroupName = groupName,
                onBack = { navController.popBackStack() },
                onSaved = { groupId ->
                    navController.navigate(NavRoutes.flashcardList(groupId)) {
                        popUpTo(NavRoutes.HOME)
                    }
                }
            )
        }

        composable(
            route = NavRoutes.FLASHCARD_LIST,
            arguments = listOf(navArgument("groupId") { type = NavType.LongType })
        ) { backStack ->
            val groupId = backStack.arguments?.getLong("groupId") ?: return@composable
            FlashcardListScreen(
                groupId = groupId,
                onBack = { navController.popBackStack() },
                onStudyClick = { navController.navigate(NavRoutes.quiz(groupId)) },
                onAddCard = { navController.navigate(NavRoutes.editFlashcard(groupId)) },
                onEditCard = { cardId -> navController.navigate(NavRoutes.editFlashcard(groupId, cardId)) },
                onStatsClick = { navController.navigate(NavRoutes.stats(groupId)) }
            )
        }

        composable(
            route = NavRoutes.EDIT_FLASHCARD,
            arguments = listOf(
                navArgument("groupId") { type = NavType.LongType },
                navArgument("cardId") { type = NavType.LongType; defaultValue = -1L }
            )
        ) { backStack ->
            val groupId = backStack.arguments?.getLong("groupId") ?: return@composable
            val cardId = backStack.arguments?.getLong("cardId")?.takeIf { it != -1L }
            EditFlashcardScreen(
                groupId = groupId,
                cardId = cardId,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = NavRoutes.QUIZ,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStack ->
            val groupIdStr = backStack.arguments?.getString("groupId") ?: "0"
            val firstGroupId = groupIdStr.split(",").firstOrNull()?.toLongOrNull() ?: 0L
            QuizScreen(
                groupId = firstGroupId,
                onBack = { navController.popBackStack() },
                onSessionComplete = { sessionId ->
                    navController.navigate(NavRoutes.quizResult(sessionId, firstGroupId)) {
                        popUpTo(NavRoutes.HOME)
                    }
                }
            )
        }

        composable(
            route = NavRoutes.QUIZ_RESULT,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.LongType },
                navArgument("groupId") { type = NavType.LongType }
            )
        ) { backStack ->
            val sessionId = backStack.arguments?.getLong("sessionId") ?: return@composable
            val groupId = backStack.arguments?.getLong("groupId") ?: return@composable
            QuizResultScreen(
                sessionId = sessionId,
                groupId = groupId,
                onHome = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.HOME) { inclusive = true }
                    }
                },
                onStudyAgain = {
                    navController.navigate(NavRoutes.quiz(groupId)) {
                        popUpTo(NavRoutes.HOME)
                    }
                }
            )
        }

        composable(
            route = NavRoutes.STATS,
            arguments = listOf(navArgument("groupId") { type = NavType.LongType })
        ) { backStack ->
            val groupId = backStack.arguments?.getLong("groupId") ?: return@composable
            StatsScreen(
                groupId = groupId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }

        composable(NavRoutes.MESSAGES) {
            MessagesScreen(onBack = { navController.popBackStack() })
        }
    }
}
