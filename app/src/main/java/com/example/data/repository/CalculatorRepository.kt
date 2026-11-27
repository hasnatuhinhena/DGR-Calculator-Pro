package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.CalculationHistoryDao
import com.example.data.local.CalculationHistoryEntity
import com.example.domain.engine.AngleMode
import com.example.domain.engine.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.calculatorPrefs: DataStore<Preferences> by
  preferencesDataStore(name = "prism_calc_prefs")

class CalculatorRepository(
  private val dao: CalculationHistoryDao,
  private val dataStore: DataStore<Preferences>,
) {
  constructor(context: Context, dao: CalculationHistoryDao) : this(dao, context.calculatorPrefs)

  private object PrefKeys {
    val ANGLE_MODE = stringPreferencesKey("angle_mode")
    val THEME_MODE = stringPreferencesKey("theme_mode")
  }

  val historyFlow: Flow<List<CalculationHistoryEntity>> = dao.observeAll()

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

  suspend fun setAngleMode(mode: AngleMode) {
    dataStore.edit { prefs -> prefs[PrefKeys.ANGLE_MODE] = mode.name }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    dataStore.edit { prefs -> prefs[PrefKeys.THEME_MODE] = mode.name }
  }
}
