package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.CalculationHistoryDao
import com.example.data.local.CalculationHistoryEntity
import com.example.domain.engine.AngleMode
import com.example.domain.engine.CalculatorMode
import com.example.domain.engine.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.calculatorPrefs: DataStore<Preferences> by
  preferencesDataStore(name = "prism_calc_prefs")

data class MemoryState(
  val value: Double = 0.0,
  val hasMemory: Boolean = false,
)

class CalculatorRepository(
  private val dao: CalculationHistoryDao,
  private val dataStore: DataStore<Preferences>,
) {
  constructor(context: Context, dao: CalculationHistoryDao) : this(dao, context.calculatorPrefs)

  private object PrefKeys {
    val CALCULATOR_MODE = stringPreferencesKey("calculator_mode")
    val ANGLE_MODE = stringPreferencesKey("angle_mode")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val MEMORY_VALUE = doublePreferencesKey("memory_value")
    val HAS_MEMORY = booleanPreferencesKey("has_memory")
  }

  val historyFlow: Flow<List<CalculationHistoryEntity>> = dao.observeAll()

  val calculatorModeFlow: Flow<CalculatorMode> =
    dataStore.data.map { prefs ->
      val stored = prefs[PrefKeys.CALCULATOR_MODE]
      CalculatorMode.entries.firstOrNull { it.name == stored } ?: CalculatorMode.GENERAL
    }

  val angleModeFlow: Flow<AngleMode> =
    dataStore.data.map { prefs ->
      val stored = prefs[PrefKeys.ANGLE_MODE]
      AngleMode.entries.firstOrNull { it.name == stored } ?: AngleMode.DEG
    }

  val themeModeFlow: Flow<ThemeMode> =
    dataStore.data.map { prefs ->
      val stored = prefs[PrefKeys.THEME_MODE]
      ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.DARK
    }

  val memoryFlow: Flow<MemoryState> =
    dataStore.data.map { prefs ->
      MemoryState(
        value = prefs[PrefKeys.MEMORY_VALUE] ?: 0.0,
        hasMemory = prefs[PrefKeys.HAS_MEMORY] ?: false,
      )
    }

  suspend fun logCalculation(
    expression: String,
    result: String,
    numericResult: Double,
    angleMode: AngleMode,
  ) {
    val latest = dao.getLatest()
    if (
      latest != null &&
        latest.expression == expression &&
        latest.result == result &&
        latest.angleMode == angleMode.label
    ) {
      return
    }
    dao.insert(
      CalculationHistoryEntity(
        expression = expression,
        result = result,
        numericResult = numericResult,
        angleMode = angleMode.label,
      )
    )
  }

  suspend fun setPinned(id: Long, isPinned: Boolean) {
    dao.updatePinned(id, isPinned)
  }

  suspend fun deleteEntry(id: Long) {
    dao.deleteById(id)
  }

  suspend fun clearUnpinned() {
    dao.clearUnpinned()
  }

  suspend fun clearAll() {
    dao.clearAll()
  }

  suspend fun setCalculatorMode(mode: CalculatorMode) {
    dataStore.edit { prefs -> prefs[PrefKeys.CALCULATOR_MODE] = mode.name }
  }

  suspend fun setAngleMode(mode: AngleMode) {
    dataStore.edit { prefs -> prefs[PrefKeys.ANGLE_MODE] = mode.name }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    dataStore.edit { prefs -> prefs[PrefKeys.THEME_MODE] = mode.name }
  }

  suspend fun setMemory(value: Double, hasMemory: Boolean) {
    dataStore.edit { prefs ->
      prefs[PrefKeys.MEMORY_VALUE] = value
      prefs[PrefKeys.HAS_MEMORY] = hasMemory
    }
  }
}
