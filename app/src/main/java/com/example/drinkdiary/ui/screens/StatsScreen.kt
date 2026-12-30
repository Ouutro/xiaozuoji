package com.example.drinkdiary.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.drinkdiary.data.DrinkCategory
import com.example.drinkdiary.data.DrinkRecord
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatsScreen(records: List<DrinkRecord>, modifier: Modifier = Modifier) {
    val zone = ZoneId.systemDefault()
    val recentDays = remember {
        List(7) { LocalDate.now().minusDays((6 - it).toLong()) }
    }
    val recentRecords = remember(records) {
        records.filter { record ->
            val date = Instant.ofEpochMilli(record.recordedAt).atZone(zone).toLocalDate()
            date >= recentDays.first() && date <= recentDays.last()
        }
    }
    val gramsByDay = remember(recentRecords) {
        recentDays.map { day ->
            recentRecords.filter {
                Instant.ofEpochMilli(it.recordedAt).atZone(zone).toLocalDate() == day
            }.sumOf { it.alcoholGrams.toDouble() }.toFloat()
        }
    }
    val categoryCounts = remember(recentRecords) {
        mapOf(
            "白酒" to recentRecords.count { it.category == DrinkCategory.BAIJIU },
            "啤酒" to recentRecords.count { it.category == DrinkCategory.PIJIU },
            "红酒" to recentRecords.count { it.category == DrinkCategory.HONGJIU },
            "其他" to recentRecords.count {
                it.category == DrinkCategory.HUANGJIU ||
                    it.category == DrinkCategory.YANGJIU ||
                    it.category == DrinkCategory.QINGJIU ||
                    it.category == DrinkCategory.OTHER ||
                    it.category == DrinkCategory.NON_ALCOHOL
            }
        )
    }
    val brandRanking = remember(recentRecords) {
        recentRecords.mapNotNull { it.brand?.trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
            .take(4)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    "最近 7 天",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text("慢慢看见习惯", style = MaterialTheme.typography.headlineMedium)
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("每日纯酒精（克）", style = MaterialTheme.typography.titleMedium)
                    val maxValue = (gramsByDay.maxOrNull() ?: 0f).coerceAtLeast(1f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        val slot = size.width / 7f
                        val barWidth = slot * 0.48f
                        gramsByDay.forEachIndexed { index, value ->
                            val barHeight = (value / maxValue) * (size.height - 12f)
                            drawRoundRect(
                                color = Color(0xFFE88963),
                                topLeft = Offset(
                                    x = index * slot + (slot - barWidth) / 2f,
                                    y = size.height - barHeight
                                ),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(9f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        recentDays.forEach {
                            Text(
                                it.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINA),
                                modifier = Modifier.weight(1f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    val total = categoryCounts.values.sum().toFloat().coerceAtLeast(1f)
                    val colors = listOf(
                        Color(0xFFE88963),
                        Color(0xFFAD7959),
                        Color(0xFFB5514A),
                        Color(0xFF6EA7C2)
                    )
                    Canvas(modifier = Modifier.size(126.dp)) {
                        val stroke = Stroke(width = 24f)
                        val arcSize = Size(size.width - 30f, size.height - 30f)
                        var start = -90f
                        categoryCounts.values.forEachIndexed { index, count ->
                            val sweep = count / total * 360f
                            if (sweep > 0f) {
                                drawArc(
                                    color = colors[index],
                                    startAngle = start,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    style = stroke,
                                    topLeft = Offset(15f, 15f),
                                    size = arcSize
                                )
                            }
                            start += sweep
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("酒类分布", style = MaterialTheme.typography.titleMedium)
                        categoryCounts.entries.forEachIndexed { index, entry ->
                            LegendRow(
                                color = colors[index],
                                label = entry.key,
                                value = entry.value.toString() + " 次"
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Text("常喝的牌子", style = MaterialTheme.typography.titleMedium)
                    if (brandRanking.isEmpty()) {
                        Text(
                            "记了品牌后，这里会显示排行",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val maxCount = brandRanking.maxOf { it.second }.toFloat()
                        brandRanking.forEach { (brand, count) ->
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(brand, fontWeight = FontWeight.Medium)
                                    Text(
                                        count.toString() + " 次",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { count / maxCount },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(label)
        Text(
            value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
