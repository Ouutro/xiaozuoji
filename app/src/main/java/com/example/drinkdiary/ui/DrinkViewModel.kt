package com.example.drinkdiary.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkdiary.DrinkDiaryApplication
import com.example.drinkdiary.data.DrinkRecord
import com.example.drinkdiary.data.DrinkRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DrinkViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DrinkRepository(
        (application as DrinkDiaryApplication).database.drinkDao()
    )

    val records = repository.records.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun add(record: DrinkRecord) {
        viewModelScope.launch { repository.add(record) }
    }

    fun update(record: DrinkRecord) {
        viewModelScope.launch { repository.update(record) }
    }

    fun delete(record: DrinkRecord) {
        viewModelScope.launch { repository.delete(record) }
    }
}
