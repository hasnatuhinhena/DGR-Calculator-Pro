package com.example.ui.calculator

import com.example.data.local.CalculationHistoryEntity
import com.example.domain.engine.AngleMode
import com.example.domain.engine.CalculatorMode
import com.example.domain.engine.ScientificEvaluator
import com.example.domain.engine.ThemeMode

data class CalculatorUiState(
  val calculatorMode: CalculatorMode = CalculatorMode.GENERAL,
  val expression: String = "",
  val livePreview: String = "",
  val displayResult: String = "0",
  val errorMessage: String? = null,
  val isResultShown: Boolean = false,
  val angleMode: AngleMode = AngleMode.DEG,
  val themeMode: ThemeMode = ThemeMode.DARK,
  val memoryValue: Double = 0.0,
  val hasMemory: Boolean = false,
  val ansValue: Double = 0.0,
  val ansFormatted: String = "0",
  val unclosedParentheses: Int = 0,
  val history: List<CalculationHistoryEntity> = emptyList(),
  val historySearchQuery: String = "",
  val showPinnedOnly: Boolean = false,
) {
  val memoryFormatted: String
    get() = ScientificEvaluator.formatNumber(memoryValue)

  val showClearEntry: Boolean
    get() = expression.isNotEmpty() && !isResultShown

  val latestHistoryEntry: CalculationHistoryEntity?
    get() = history.maxByOrNull { it.timestamp }

  val filteredHistory: List<CalculationHistoryEntity>
    get() {
      val query = historySearchQuery.trim()
      return history.filter { item ->
        val matchesPin = !showPinnedOnly || item.isPinned
        val matchesQuery =
          query.isEmpty() ||
            item.expression.contains(query, ignoreCase = true) ||
            item.result.contains(query, ignoreCase = true)
        matchesPin && matchesQuery
      }
    }
}
