package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CalculationHistoryEntity::class], version = 1, exportSchema = false)
abstract class CalculatorDatabase : RoomDatabase() {
  abstract fun calculationHistoryDao(): CalculationHistoryDao

  companion object {
    @Volatile private var instance: CalculatorDatabase? = null

    fun getInstance(context: Context): CalculatorDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                CalculatorDatabase::class.java,
                "prism_calc.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
