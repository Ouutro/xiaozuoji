package com.example.drinkdiary.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DrinkCategory { BAIJIU, PIJIU, HONGJIU, HUANGJIU, YANGJIU, QINGJIU, OTHER, NON_ALCOHOL }

@Entity(tableName = "drink_records")
data class DrinkRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "recorded_at") val recordedAt: Long,
    val category: DrinkCategory,
    @ColumnInfo(name = "volume_ml") val volumeMl: Int? = null,
    val brand: String? = null,
    @ColumnInfo(name = "product_name") val productName: String? = null,
    val abv: Float? = null,
    val sweetness: String? = null,
    @ColumnInfo(name = "ice_level") val iceLevel: String? = null,
    val note: String? = null,
    @ColumnInfo(name = "recognition_source") val recognitionSource: String? = null,
    val confidence: Float? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
) {
    /** 纯酒精克数 = 毫升 × 酒精度(%) × 0.8 */
    val alcoholGrams: Float
        get() = (abv ?: 0f) / 100f * (volumeMl ?: 0) * 0.8f
}
