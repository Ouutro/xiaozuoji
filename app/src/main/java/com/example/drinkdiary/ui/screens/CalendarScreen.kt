package com.example.drinkdiary.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.drinkdiary.data.DrinkCategory
import com.example.drinkdiary.data.DrinkRecord
import com.example.drinkdiary.ui.components.label
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarScreen(records: List<DrinkRecord>, modifier: Modifier = Modifier) {
    val zone = ZoneId.systemDefault()
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val days = remember(month) {
        val offset = month.atDay(1).dayOfWeek.value % 7
        buildList {
            repeat(offset) { add(null) }
            repeat(month.lengthOfMonth()) { add(month.atDay(it + 1)) }
            while (size % 7 != 0) add(null)
        }
    }
    val recordsByDate = remember(records) {
        records.groupBy {
            Instant.ofEpochMilli(it.recordedAt).atZone(zone).toLocalDate()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "日历",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    month.year.toString() + "年 " + month.monthValue + "月",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            IconButton(onClick = { month = month.minusMonths(1) }) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "上个月")
            }
            TextButton(onClick = { month = YearMonth.now() }) {
                Text("今天")
            }
            IconButton(onClick = { month = month.plusMonths(1) }) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "下个月")
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("日", "一", "二", "三", "四", "五", "六").forEach {
                        Text(
                            it,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(days) { _, date ->
                        if (date == null) {
                            Box(modifier = Modifier.aspectRatio(1f))
                        } else {
                            val dayRecords = recordsByDate[date].orEmpty()
                            val isToday = date == LocalDate.now()
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(
                                        if (isToday) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { selectedDate = date },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        date.dayOfMonth.toString(),
                                        fontWeight = if (isToday) FontWeight.Medium else FontWeight.Normal
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        if (dayRecords.any { it.category == DrinkCategory.NON_ALCOHOL }) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .background(
                                                        MaterialTheme.colorScheme.tertiary,
                                                        CircleShape
                                                    )
                                            )
                                        }
                                        if (dayRecords.any { it.category != DrinkCategory.NON_ALCOHOL }) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .background(
                                                        MaterialTheme.colorScheme.secondary,
                                                        CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Text(
            "橙色圆点表示当天喝了酒，蓝色圆点表示无酒精饮料",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    selectedDate?.let { date ->
        val dateRecords = recordsByDate[date].orEmpty()
            .sortedByDescending { it.recordedAt }
        val formatter = DateTimeFormatter.ofPattern("M月d日 · EEEE", Locale.CHINA)
        AlertDialog(
            onDismissRequest = { selectedDate = null },
            title = { Text(date.format(formatter)) },
            text = {
                if (dateRecords.isEmpty()) {
                    Text("这一天没有记录")
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(dateRecords, key = { it.id }) { record ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        listOfNotNull(record.brand, record.productName)
                                            .joinToString(" · ")
                                            .ifBlank { record.category.name },
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        listOfNotNull(
                                            record.volumeMl?.let { "$it ml" },
                                            record.abv?.let { it.toInt().toString() + "°" },
                                            record.alcoholGrams.takeIf { it > 0.05f }
                                                ?.let { String.format(Locale.CHINA, "%.1f g", it) }
                                        ).joinToString(" · ").ifBlank { "未填写详情" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDate = null }) {
                    Text("关闭")
                }
            }
        )
    }
}
