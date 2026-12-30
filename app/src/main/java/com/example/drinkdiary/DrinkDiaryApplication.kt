package com.example.drinkdiary

import android.app.Application
import com.example.drinkdiary.data.DrinkDiaryDatabase

class DrinkDiaryApplication : Application() {
    val database: DrinkDiaryDatabase by lazy { DrinkDiaryDatabase.get(this) }
}
