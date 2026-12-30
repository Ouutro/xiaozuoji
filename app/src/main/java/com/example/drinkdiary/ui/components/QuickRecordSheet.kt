package com.example.drinkdiary.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.drinkdiary.data.DrinkCategory
import com.example.drinkdiary.data.DrinkRecord
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickRecordSheet(
    onDismiss: () -> Unit,
    onSave: (DrinkRecord) -> Unit
) {
    var category by remember { mutableStateOf(DrinkCategory.BAIJIU) }
    var volumeMl by remember { mutableStateOf<Int?>(50) }
    var volumeText by remember { mutableStateOf("50") }
    var abv by remember { mutableStateOf(52f) }
    var abvText by remember { mutableStateOf("52") }
    var brand by remember { mutableStateOf("") }
    var productName by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val grams = (abv / 100f) * (volumeMl ?: 0) * 0.8f

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
                .heightIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("记一杯", style = MaterialTheme.typography.headlineSmall)

            // 酒类：两行 chips
            val all = DrinkCategory.entries
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(all.take(4), all.drop(4)).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { item ->
                            FilterChip(
                                selected = category == item,
                                onClick = {
                                    category = item
                                    val first = item.volumes().first()
                                    volumeMl = first.second
                                    volumeText = first.second.toString()
                                    abv = item.defaultAbv()
                                    abvText = item.defaultAbv().toInt().toString()
                                },
                                label = { Text(item.label()) }
                            )
                        }
                    }
                }
            }

            // 容量预设
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                category.volumes().forEach { (name, ml) ->
                    FilterChip(
                        selected = volumeMl == ml,
                        onClick = {
                            volumeMl = ml
                            volumeText = ml.toString()
                        },
                        label = { Text("$name ${ml}ml") }
                    )
                }
            }

            OutlinedTextField(
                value = volumeText,
                onValueChange = {
                    volumeText = it
                    volumeMl = it.filter(Char::isDigit).toIntOrNull()
                },
                label = { Text("容量（ml）") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = abvText,
                onValueChange = {
                    abvText = it
                    abv = it.toFloatOrNull() ?: 0f
                },
                label = { Text("酒精度（%）") },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                String.format(Locale.CHINA, "≈ %.1f 克纯酒精", grams),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "参考：成年男性每日 ≤25g、女性 ≤15g",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("品牌，可不填") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("酒名，可不填") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("备注，可不填") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSave(
                        DrinkRecord(
                            recordedAt = System.currentTimeMillis(),
                            category = category,
                            volumeMl = volumeMl,
                            brand = brand.trim().ifBlank { null },
                            productName = productName.trim().ifBlank { null },
                            abv = abv,
                            note = note.trim().ifBlank { null },
                            recognitionSource = "manual"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("记下了")
            }
        }
    }
}

fun DrinkCategory.label(): String = when (this) {
    DrinkCategory.BAIJIU -> "白酒"
    DrinkCategory.PIJIU -> "啤酒"
    DrinkCategory.HONGJIU -> "红酒"
    DrinkCategory.HUANGJIU -> "黄酒"
    DrinkCategory.YANGJIU -> "洋酒"
    DrinkCategory.QINGJIU -> "清酒"
    DrinkCategory.OTHER -> "其他"
    DrinkCategory.NON_ALCOHOL -> "无酒精"
}

private fun DrinkCategory.defaultAbv(): Float = when (this) {
    DrinkCategory.BAIJIU -> 52f
    DrinkCategory.PIJIU -> 4f
    DrinkCategory.HONGJIU -> 12f
    DrinkCategory.HUANGJIU -> 15f
    DrinkCategory.YANGJIU -> 40f
    DrinkCategory.QINGJIU -> 15f
    DrinkCategory.OTHER -> 10f
    DrinkCategory.NON_ALCOHOL -> 0f
}

private fun DrinkCategory.volumes(): List<Pair<String, Int>> = when (this) {
    DrinkCategory.BAIJIU -> listOf("1两" to 50, "2两" to 100, "半斤" to 250, "1斤" to 500)
    DrinkCategory.PIJIU -> listOf("1瓶" to 500, "1罐" to 330, "1杯" to 400)
    DrinkCategory.HONGJIU -> listOf("1杯" to 150, "半瓶" to 375, "1瓶" to 750)
    DrinkCategory.HUANGJIU -> listOf("1两" to 50, "半斤" to 250, "1斤" to 500)
    DrinkCategory.YANGJIU -> listOf("单份" to 30, "双份" to 60, "1两" to 50)
    DrinkCategory.QINGJIU -> listOf("1合" to 180, "1杯" to 100)
    DrinkCategory.OTHER -> listOf("1杯" to 150, "1瓶" to 500)
    DrinkCategory.NON_ALCOHOL -> listOf("1杯" to 200, "1瓶" to 500)
}
