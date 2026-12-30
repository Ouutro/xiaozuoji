package com.example.drinkdiary.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class DrinkConverters {
    @TypeConverter
    fun categoryToString(value: DrinkCategory): String = value.name

    @TypeConverter
    fun stringToCategory(value: String): DrinkCategory = DrinkCategory.valueOf(value)
}

@Database(entities = [DrinkRecord::class], version = 3, exportSchema = false)
@TypeConverters(DrinkConverters::class)
abstract class DrinkDiaryDatabase : RoomDatabase() {
    abstract fun drinkDao(): DrinkDao

    companion object {
        @Volatile
        private var instance: DrinkDiaryDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drink_records ADD COLUMN ice_level TEXT")
                db.execSQL("ALTER TABLE drink_records ADD COLUMN recognition_source TEXT")
                db.execSQL("ALTER TABLE drink_records ADD COLUMN confidence REAL")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drink_records ADD COLUMN abv REAL")
                // 分类改成酒类（旧的水/奶茶/咖啡分类无法解析），清掉旧记录
                db.execSQL("DELETE FROM drink_records")
            }
        }

        fun get(context: Context): DrinkDiaryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DrinkDiaryDatabase::class.java,
                    "drink-diary.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
    }
}
