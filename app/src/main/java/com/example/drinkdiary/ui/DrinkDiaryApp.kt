package com.example.drinkdiary.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.drinkdiary.ui.components.AppBottomBar
import com.example.drinkdiary.ui.components.QuickRecordSheet
import com.example.drinkdiary.ui.screens.CalendarScreen
import com.example.drinkdiary.ui.screens.StatsScreen
import com.example.drinkdiary.ui.screens.TodayScreen

enum class AppTab { TODAY, CALENDAR, STATS }

@Composable
fun DrinkDiaryApp(viewModel: DrinkViewModel = viewModel()) {
    MaterialTheme {
        var selectedTab by remember { mutableStateOf(AppTab.TODAY) }
        var previousTab by remember { mutableStateOf(AppTab.TODAY) }
        var showQuickRecord by remember { mutableStateOf(false) }
        val records by viewModel.records.collectAsStateWithLifecycle()

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                AppBottomBar(
                    selectedTab = selectedTab,
                    onSelected = {
                        previousTab = selectedTab
                        selectedTab = it
                    },
                    onQuickRecord = { showQuickRecord = true }
                )
            }
        ) { padding ->
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                    (slideInHorizontally { it / 5 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 5 } + fadeOut())
                },
                label = "main-tab-transition",
                modifier = Modifier.padding(padding)
            ) { tab ->
                when (tab) {
                    AppTab.TODAY -> TodayScreen(records)
                    AppTab.CALENDAR -> CalendarScreen(records)
                    AppTab.STATS -> StatsScreen(records)
                }
            }
        }

        if (showQuickRecord) {
            QuickRecordSheet(
                onDismiss = { showQuickRecord = false },
                onSave = { record ->
                    viewModel.add(record)
                    showQuickRecord = false
                }
            )
        }
    }
}
