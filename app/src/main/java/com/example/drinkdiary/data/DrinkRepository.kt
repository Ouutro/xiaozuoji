package com.example.drinkdiary.data

class DrinkRepository(private val dao: DrinkDao) {
    val records = dao.observeAll()

    suspend fun add(record: DrinkRecord) = dao.insert(record)
    suspend fun update(record: DrinkRecord) = dao.update(record)
    suspend fun delete(record: DrinkRecord) = dao.delete(record)
}
