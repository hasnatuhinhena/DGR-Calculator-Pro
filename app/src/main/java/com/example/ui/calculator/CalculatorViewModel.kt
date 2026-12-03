package com.example.ui.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CalculationHistoryEntity
import com.example.data.repository.CalculatorRepository
import com.example.domain.engine.AngleMode
import com.example.domain.engine.CalculatorMode
import com.example.domain.engine.EvaluationResult
import com.example.domain.engine.ScientificEvaluator
import com.example.domain.engine.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalculatorViewModel(private val repository: CalculatorRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  private val binaryOperators = setOf('+', '−', '×', '÷', '^')
  private val smartDeleteTokens =
    listOf(
      "^(1÷",
      "asin(",
      "acos(",
      "atan(",
      "sinh(",
      "cosh(",
      "tanh(",
      "10^(",
      "log₁₀(",
      "sin(",
      "cos(",
      "tan(",
      "log(",
      "e^(",
      "ln(",
      "Ans",
      "√(",
      "∛(",
    )

  init {
    viewModelScope.launch {
      combine(
          repository.historyFlow,
          repository.calculatorModeFlow,
          repository.angleModeFlow,
          repository.themeModeFlow,
          repository.memoryFlow,
        ) { history, calculatorMode, angleMode, themeMode, memory ->
          CombinedPrefs(history, calculatorMode, angleMode, themeMode, memory.value, memory.hasMemory)
        }
        .collect { prefs ->
          val latest = prefs.history.maxByOrNull { it.timestamp }
          _uiState.update { current ->
            val updated =
              current.copy(
                history = prefs.history,
                calculatorMode = prefs.calculatorMode,
                angleMode = prefs.angleMode,
                themeMode = prefs.themeMode,
                memoryValue = prefs.memoryValue,
                hasMemory = prefs.hasMemory,
                ansValue =
                  if (current.ansFormatted == "0" && latest != null && current.expression.isEmpty()) {
                    latest.numericResult
                  } else {
                    current.ansValue
                  },
                ansFormatted =
                  if (current.ansFormatted == "0" && latest != null && current.expression.isEmpty()) {
                    latest.result
                  } else {
                    current.ansFormatted
                  },
              )
            recomputePreview(updated)
          }
        }
    }
  }

  private data class CombinedPrefs(
    val history: List<CalculationHistoryEntity>,
    val calculatorMode: CalculatorMode,
    val angleMode: AngleMode,
    val themeMode: ThemeMode,
    val memoryValue: Double,
    val hasMemory: Boolean,
  )

  fun onSelectMode(mode: CalculatorMode) {
    if (_uiState.value.calculatorMode == mode) return
    _uiState.update { state -> state.copy(calculatorMode = mode) }
    viewModelScope.launch { repository.setCalculatorMode(mode) }
  }

  fun onDigit(digit: String) {
    _uiState.update { state ->
      val base = if (state.isResultShown) "" else state.expression
      val newExpr = appendDigit(base, digit)
      recomputePreview(
        state.copy(
          expression = newExpr,
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onDecimal() {
    _uiState.update { state ->
      val base = if (state.isResultShown) "" else state.expression
      val segment = trailingNumberSegment(base)
      if (segment.contains('.') || segment.contains('E')) {
        return@update state
      }
      val newExpr =
        if (base.isEmpty() || !base.last().isDigit()) {
          "${base}0."
        } else {
          "$base."
        }
      recomputePreview(
        state.copy(
          expression = newExpr,
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onOperator(op: String) {
    _uiState.update { state ->
      val base =
        if (state.isResultShown) {
          if (state.errorMessage != null) "" else state.displayResult
        } else {
          state.expression
        }

      if (base.isEmpty()) {
        return@update if (op == "−") {
          recomputePreview(
            state.copy(expression = "−", isResultShown = false, errorMessage = null)
          )
        } else {
          state
        }
      }

      val last = base.last()
      val newExpr =
        when {
          last == '(' || last == 'E' -> {
            if (op == "−") "$base−" else base
          }
          last in binaryOperators -> {
            if (op == "−" && (last == '×' || last == '÷' || last == '^')) {
              "$base−"
            } else if (
              base.length >= 2 && last == '−' && base[base.length - 2] in setOf('×', '÷', '^', '(')
            ) {
              if (op == "−") base else base.dropLast(2) + op
            } else if (base == "−" && op != "−") {
              base
            } else {
              base.dropLast(1) + op
            }
          }
          else -> "$base$op"
        }

      recomputePreview(
        state.copy(
          expression = newExpr,
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onFunction(token: String) {
    _uiState.update { state ->
      val base = if (state.isResultShown) "" else state.expression
      val newExpr = "$base$token"
      recomputePreview(
        state.copy(
          expression = newExpr,
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onReciprocal() {
    _uiState.update { state ->
      val newExpr =
        if (state.isResultShown && state.errorMessage == null) {
          "1÷(${state.displayResult})"
        } else if (state.isResultShown) {
          "1÷("
        } else {
          "${state.expression}1÷("
        }
      recomputePreview(
        state.copy(
          expression = newExpr,
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onConstant(symbol: String) {
    _uiState.update { state ->
      val base = if (state.isResultShown) "" else state.expression
      recomputePreview(
        state.copy(
          expression = "$base$symbol",
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onPostfix(postfix: String) {
    _uiState.update { state ->
      val base =
        if (state.isResultShown) {
          if (state.errorMessage != null) "" else state.displayResult
        } else {
          state.expression
        }
      if (base.isEmpty()) return@update state
      val last = base.last()
      val validPredecessor =
        last.isDigit() ||
          last == ')' ||
          last == 'π' ||
          last == 'e' ||
          last == '%' ||
          last == '!' ||
          last == '²' ||
          last == '³' ||
          base.endsWith("Ans")
      if (!validPredecessor) return@update state

      recomputePreview(
        state.copy(
          expression = "$base$postfix",
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onOpenParen() {
    _uiState.update { state ->
      val base = if (state.isResultShown) "" else state.expression
      recomputePreview(
        state.copy(
          expression = "$base(",
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onCloseParen() {
    _uiState.update { state ->
      if (state.isResultShown) return@update state
      val expr = state.expression
      if (state.unclosedParentheses <= 0 || expr.isEmpty()) return@update state
      val last = expr.last()
      if (last == '(' || last in binaryOperators || last == 'E') return@update state

      recomputePreview(
        state.copy(
          expression = "$expr)",
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onToggleSign() {
    _uiState.update { state ->
      if (state.isResultShown && state.errorMessage == null) {
        val current = state.displayResult
        val toggled =
          if (current == "0") {
            "0"
          } else if (current.startsWith("-") || current.startsWith("−")) {
            current.drop(1)
          } else {
            "−$current"
          }
        return@update recomputePreview(
          state.copy(
            expression = toggled,
            isResultShown = false,
            errorMessage = null,
          )
        )
      }

      val expr = state.expression
      if (expr.isEmpty()) {
        return@update recomputePreview(state.copy(expression = "−"))
      }

      val newExpr =
        when {
          expr == "−" -> ""
          expr.endsWith("(−") -> expr.dropLast(2)
          expr.endsWith("−") &&
            expr.length >= 2 &&
            expr[expr.length - 2] in setOf('×', '÷', '^', '(') -> expr.dropLast(1)
          else -> {
            val idx = findTrailingOperandStart(expr)
            if (
              idx > 0 &&
                expr[idx - 1] == '−' &&
                (idx == 1 || expr[idx - 2] in setOf('(', '×', '÷', '^'))
            ) {
              expr.removeRange(idx - 1, idx)
            } else if (idx == 0 && expr.startsWith("−")) {
              expr.drop(1)
            } else if (idx > 0 && expr[idx - 1] == '(') {
              expr.substring(0, idx) + "−" + expr.substring(idx)
            } else if (idx == 0) {
              "−$expr"
            } else {
              expr.substring(0, idx) + "(−" + expr.substring(idx)
            }
          }
        }

      recomputePreview(
        state.copy(
          expression = newExpr,
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onBackspace() {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty()) {
        return@update state.copy(
          displayResult = "0",
          livePreview = "",
          errorMessage = null,
          isResultShown = false,
        )
      }
      val matchedToken = smartDeleteTokens.firstOrNull { expr.endsWith(it) }
      val newExpr =
        if (matchedToken != null) {
          expr.dropLast(matchedToken.length)
        } else {
          expr.dropLast(1)
        }

      recomputePreview(
        state.copy(
          expression = newExpr,
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onClear() {
    _uiState.update { state ->
      state.copy(
        expression = "",
        livePreview = "",
        displayResult = "0",
        errorMessage = null,
        isResultShown = false,
        unclosedParentheses = 0,
      )
    }
  }

  fun onEquals() {
    val currentState = _uiState.value
    val expr = currentState.expression.trim()
    if (expr.isEmpty()) return

    val balancedExpr = ScientificEvaluator.autoBalanceParentheses(expr)
    when (
      val eval =
        ScientificEvaluator.evaluate(
          rawExpression = balancedExpr,
          angleMode = currentState.angleMode,
          ansValue = currentState.ansValue,
          autoCloseParens = false,
        )
    ) {
      is EvaluationResult.Success -> {
        _uiState.update { state ->
          state.copy(
            expression = balancedExpr,
            displayResult = eval.formatted,
            livePreview = "",
            errorMessage = null,
            isResultShown = true,
            ansValue = eval.value,
            ansFormatted = eval.formatted,
            unclosedParentheses = 0,
          )
        }
        viewModelScope.launch {
          repository.logCalculation(
            expression = balancedExpr,
            result = eval.formatted,
            numericResult = eval.value,
            angleMode = currentState.angleMode,
          )
        }
      }
      is EvaluationResult.Error -> {
        _uiState.update { state ->
          state.copy(
            displayResult = eval.message,
            livePreview = "",
            errorMessage = eval.message,
            isResultShown = true,
          )
        }
      }
    }
  }

  fun onMemoryClear() {
    _uiState.update { it.copy(memoryValue = 0.0, hasMemory = false) }
    viewModelScope.launch { repository.setMemory(0.0, false) }
  }

  fun onMemoryRecall() {
    val state = _uiState.value
    if (!state.hasMemory) return
    val formattedMem = state.memoryFormatted
    _uiState.update { current ->
      val base = if (current.isResultShown) "" else current.expression
      val toAppend =
        if (formattedMem.startsWith("-") && base.isNotEmpty()) {
          "(−${formattedMem.drop(1)})"
        } else {
          formattedMem.replace('-', '−')
        }
      recomputePreview(
        current.copy(
          expression = "$base$toAppend",
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onMemoryAdd() {
    val currentValue = resolveActiveNumericValue() ?: return
    val nextMemory = _uiState.value.memoryValue + currentValue
    _uiState.update { it.copy(memoryValue = nextMemory, hasMemory = true) }
    viewModelScope.launch { repository.setMemory(nextMemory, true) }
  }

  fun onMemorySubtract() {
    val currentValue = resolveActiveNumericValue() ?: return
    val nextMemory = _uiState.value.memoryValue - currentValue
    _uiState.update { it.copy(memoryValue = nextMemory, hasMemory = true) }
    viewModelScope.launch { repository.setMemory(nextMemory, true) }
  }

  private fun resolveActiveNumericValue(): Double? {
    val state = _uiState.value
    if (state.isResultShown) {
      if (state.errorMessage != null) return null
      return state.displayResult.replace('−', '-').toDoubleOrNull() ?: state.ansValue
    }
    if (state.expression.isEmpty()) {
      return state.displayResult.replace('−', '-').toDoubleOrNull()
    }
    return when (
      val eval =
        ScientificEvaluator.evaluate(
          rawExpression = state.expression,
          angleMode = state.angleMode,
          ansValue = state.ansValue,
          autoCloseParens = true,
        )
    ) {
      is EvaluationResult.Success -> eval.value
      is EvaluationResult.Error -> null
    }
  }

  fun onToggleAngleMode() {
    val nextMode = if (_uiState.value.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
    _uiState.update { state -> recomputePreview(state.copy(angleMode = nextMode)) }
    viewModelScope.launch { repository.setAngleMode(nextMode) }
  }

  fun onToggleTheme() {
    val nextTheme =
      if (_uiState.value.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
    _uiState.update { state -> state.copy(themeMode = nextTheme) }
    viewModelScope.launch { repository.setThemeMode(nextTheme) }
  }

  fun onRecallExpression(entry: CalculationHistoryEntity) {
    _uiState.update { state ->
      recomputePreview(
        state.copy(
          expression = entry.expression,
          displayResult = entry.result,
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onInsertHistoryResult(entry: CalculationHistoryEntity) {
    _uiState.update { state ->
      val base = if (state.isResultShown) "" else state.expression
      val formatted = entry.result.replace('-', '−')
      recomputePreview(
        state.copy(
          expression = "$base$formatted",
          isResultShown = false,
          errorMessage = null,
        )
      )
    }
  }

  fun onTogglePin(entry: CalculationHistoryEntity) {
    viewModelScope.launch { repository.setPinned(entry.id, !entry.isPinned) }
  }

  fun onDeleteHistoryEntry(id: Long) {
    viewModelScope.launch { repository.deleteEntry(id) }
  }

  fun onClearUnpinnedHistory() {
    viewModelScope.launch { repository.clearUnpinned() }
  }

  fun onClearAllHistory() {
    viewModelScope.launch { repository.clearAll() }
  }

  fun onHistorySearchChange(query: String) {
    _uiState.update { state -> state.copy(historySearchQuery = query) }
  }

  fun onTogglePinnedFilter() {
    _uiState.update { state -> state.copy(showPinnedOnly = !state.showPinnedOnly) }
  }

  private fun recomputePreview(state: CalculatorUiState): CalculatorUiState {
    val expr = state.expression
    val unclosed = ScientificEvaluator.countUnclosedParentheses(expr)
    if (expr.isEmpty() || state.isResultShown) {
      return state.copy(unclosedParentheses = unclosed, livePreview = "")
    }

    val preview =
      when (
        val eval =
          ScientificEvaluator.evaluate(
            rawExpression = expr,
            angleMode = state.angleMode,
            ansValue = state.ansValue,
            autoCloseParens = true,
          )
      ) {
        is EvaluationResult.Success -> {
          if (eval.formatted == expr || eval.formatted == expr.replace('−', '-')) {
            ""
          } else {
            eval.formatted
          }
        }
        is EvaluationResult.Error -> ""
      }

    return state.copy(unclosedParentheses = unclosed, livePreview = preview)
  }

  private fun appendDigit(expr: String, digit: String): String {
    if (expr.isEmpty()) return digit
    val segment = trailingNumberSegment(expr)
    if (segment == "0") {
      return expr.dropLast(1) + digit
    }
    return expr + digit
  }

  private fun trailingNumberSegment(expr: String): String {
    if (expr.isEmpty()) return ""
    var idx = expr.length - 1
    while (idx >= 0) {
      val ch = expr[idx]
      if (ch.isDigit() || ch == '.' || ch == 'E') {
        idx--
      } else if ((ch == '+' || ch == '-' || ch == '−') && idx > 0 && expr[idx - 1] == 'E') {
        idx--
      } else {
        break
      }
    }
    return expr.substring(idx + 1)
  }

  private fun findTrailingOperandStart(expr: String): Int {
    if (expr.endsWith("Ans")) return expr.length - 3
    if (expr.endsWith("π") || expr.endsWith("e")) return expr.length - 1
    var idx = expr.length - 1
    while (idx >= 0) {
      val ch = expr[idx]
      if (ch.isDigit() || ch == '.' || ch == 'E') {
        idx--
      } else if ((ch == '+' || ch == '-' || ch == '−') && idx > 0 && expr[idx - 1] == 'E') {
        idx--
      } else {
        break
      }
    }
    return idx + 1
  }

  class Factory(private val repository: CalculatorRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
        return CalculatorViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
