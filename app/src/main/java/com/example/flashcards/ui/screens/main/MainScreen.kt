package com.example.flashcards.ui.screens.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.flashcards.ui.components.GlassBox
import com.example.flashcards.ui.screens.dashboard.DashboardScreen
import com.example.flashcards.ui.screens.groups.ManageGroupsScreen
import com.example.flashcards.ui.theme.GlassPanelBg
import com.example.flashcards.ui.theme.NeonBlue
import com.example.flashcards.ui.theme.Slate400

enum class MainTab(val title: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.BarChart),
    LESSONS("Lecții", Icons.Default.Folder),
    ERROR_QUEUE("Reînvățare", Icons.Default.Refresh),
    TOOLS("Utilitare", Icons.Default.Build)
}

@Composable
fun MainScreen(
    onStartLearningClick: () -> Unit,
    onStartErrorQueueClick: () -> Unit,
    onStartMultiQuiz: (List<Long>) -> Unit,
    onGroupClick: (Long) -> Unit,
    onSettingsClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onImportClick: () -> Unit,
    toolsContent: @Composable () -> Unit,
    errorQueueContent: @Composable () -> Unit
) {
    var selectedTab by remember { mutableStateOf(MainTab.DASHBOARD) }

    GlassBox(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(
                    containerColor = GlassPanelBg,
                    contentColor = Slate400
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonBlue,
                                selectedTextColor = NeonBlue,
                                indicatorColor = NeonBlue.copy(alpha = 0.2f),
                                unselectedIconColor = Slate400,
                                unselectedTextColor = Slate400
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = Color.Transparent
            ) {
                when (selectedTab) {
                    MainTab.DASHBOARD -> DashboardScreen(
                        onStartLearningClick = onStartLearningClick,
                        onStartErrorQueueClick = onStartErrorQueueClick,
                        onManageGroupsClick = { selectedTab = MainTab.LESSONS },
                        onSettingsClick = onSettingsClick,
                        onMessagesClick = onMessagesClick,
                        onImportClick = onImportClick
                    )
                    MainTab.LESSONS -> ManageGroupsScreen(
                        onBack = { selectedTab = MainTab.DASHBOARD },
                        onStartMultiQuiz = onStartMultiQuiz,
                        onGroupClick = onGroupClick,
                        onImportClick = onImportClick
                    )
                    MainTab.ERROR_QUEUE -> errorQueueContent()
                    MainTab.TOOLS -> toolsContent()
                }
            }
        }
    }
}
