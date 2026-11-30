package com.example.kitchenfractions

import android.app.Application
import androidx.room.Room
import com.example.kitchenfractions.data.*

class KitchenApplication : Application() {
    val repository by lazy {
        val db = Room.databaseBuilder(this, KitchenDb::class.java, "kitchen.db").build()
        KitchenRepository(db, MealDbService())
    }
}
