package com.example.drinkdiary.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.drinkdiary.ui.AppTab

@Composable
fun AppBottomBar(
    selectedTab: AppTab,
    onSelected: (AppTab) -> Unit,
    onQuickRecord: () -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == AppTab.TODAY,
            onClick = { onSelected(AppTab.TODAY) },
            icon = { Icon(Icons.Outlined.Home, null) },
            label = { Text("今天") }
        )
        NavigationBarItem(
            selected = selectedTab == AppTab.CALENDAR,
            onClick = { onSelected(AppTab.CALENDAR) },
            icon = { Icon(Icons.Outlined.CalendarMonth, null) },
            label = { Text("日历") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onQuickRecord,
            icon = { Icon(Icons.Rounded.Add, "记一杯") },
            label = { Text("记一杯") }
        )
        NavigationBarItem(
            selected = selectedTab == AppTab.STATS,
            onClick = { onSelected(AppTab.STATS) },
            icon = { Icon(Icons.Outlined.BarChart, null) },
            label = { Text("统计") }
        )
    }
}
