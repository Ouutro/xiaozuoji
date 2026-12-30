package com.example.drinkdiary.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DrinkDao {
    @Query("SELECT * FROM drink_records WHERE recorded_at BETWEEN :start AND :end ORDER BY recorded_at DESC")
    fun observeBetween(start: Long, end: Long): Flow<List<DrinkRecord>>

    @Query("SELECT * FROM drink_records ORDER BY recorded_at DESC")
    fun observeAll(): Flow<List<DrinkRecord>>

    @Insert
    suspend fun insert(record: DrinkRecord): Long

    @Update
    suspend fun update(record: DrinkRecord)

    @Delete
    suspend fun delete(record: DrinkRecord)
}
