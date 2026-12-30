package com.example.drinkdiary.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.drinkdiary.data.DrinkCategory
import com.example.drinkdiary.data.DrinkRecord
import com.example.drinkdiary.ui.components.label
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(records: List<DrinkRecord>, modifier: Modifier = Modifier) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now()
    val todayRecords = remember(records, today) {
        records.filter {
            Instant.ofEpochMilli(it.recordedAt).atZone(zone).toLocalDate() == today
        }.sortedByDescending { it.recordedAt }
    }
    val totalGrams = todayRecords.sumOf { it.alcoholGrams.toDouble() }
    val cupCount = todayRecords.count { it.category != DrinkCategory.NON_ALCOHOL }
    val kindCount = todayRecords.map { it.category }.distinct().size
    val dateFormatter = remember { DateTimeFormatter.ofPattern("M月d日 · EEEE", Locale.CHINA) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.CHINA) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column {
            Text(
                today.format(dateFormatter),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                "今天喝了什么？",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 5.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryCard(
                title = "纯酒精",
                value = String.format(Locale.CHINA, "%.1f", totalGrams),
                unit = "g",
                icon = Icons.Outlined.WaterDrop,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1.35f)
            )
            SummaryCard(
                title = "杯数",
                value = cupCount.toString(),
                unit = "杯",
                icon = Icons.Outlined.LocalDrink,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "种类",
                value = kindCount.toString(),
                unit = "类",
                icon = Icons.Outlined.Category,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("今天的记录", style = MaterialTheme.typography.titleMedium)
            Text(
                todayRecords.size.toString() + " 条",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (todayRecords.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Outlined.Opacity,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(34.dp)
                    )
                    Text("还没有记录", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "点击下方“记一杯”，几秒钟就能完成",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyColumn {
                    items(todayRecords, key = { it.id }) { record ->
                        val time = Instant.ofEpochMilli(record.recordedAt)
                            .atZone(zone).format(timeFormatter)
                        ListItem(
                            leadingContent = {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(
                                            record.category.tint().copy(alpha = 0.14f),
                                            RoundedCornerShape(13.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        record.category.icon(),
                                        contentDescription = null,
                                        tint = record.category.tint()
                                    )
                                }
                            },
                            headlineContent = {
                                Text(record.displayName(), fontWeight = FontWeight.Medium)
                            },
                            supportingContent = {
                                Text(
                                    listOfNotNull(
                                        time,
                                        record.abv?.let { formatAbv(it) },
                                        record.volumeMl?.let { "$it ml" }
                                    ).joinToString(" · ")
                                )
                            },
                            trailingContent = {
                                val g = record.alcoholGrams
                                Text(
                                    if (g > 0.05f) String.format(Locale.CHINA, "%.1f g", g) else "—",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        )
                    }
                }
            }
        }
    }
}

private fun formatAbv(abv: Float): String =
    if (abv == abv.toInt().toFloat()) "${abv.toInt()}°"
    else String.format(Locale.CHINA, "%.1f°", abv)

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = tint)
                Text(title, style = MaterialTheme.typography.labelLarge)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, style = MaterialTheme.typography.titleLarge)
                Text(
                    " " + unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun DrinkRecord.displayName(): String {
    val name = listOfNotNull(brand, productName).joinToString(" · ")
    return name.ifBlank { category.label() }
}

private fun DrinkCategory.icon(): ImageVector = when (this) {
    DrinkCategory.NON_ALCOHOL -> Icons.Outlined.WaterDrop
    else -> Icons.Outlined.LocalDrink
}

@Composable
private fun DrinkCategory.tint(): androidx.compose.ui.graphics.Color = when (this) {
    DrinkCategory.BAIJIU -> MaterialTheme.colorScheme.primary
    DrinkCategory.PIJIU -> MaterialTheme.colorScheme.secondary
    DrinkCategory.HONGJIU -> MaterialTheme.colorScheme.primary
    DrinkCategory.HUANGJIU -> MaterialTheme.colorScheme.secondary
    DrinkCategory.YANGJIU -> MaterialTheme.colorScheme.primary
    DrinkCategory.QINGJIU -> MaterialTheme.colorScheme.secondary
    DrinkCategory.OTHER -> MaterialTheme.colorScheme.primary
    DrinkCategory.NON_ALCOHOL -> MaterialTheme.colorScheme.tertiary
}
