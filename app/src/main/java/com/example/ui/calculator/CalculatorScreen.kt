package com.example.ui.calculator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.engine.CalculatorMode
import com.example.domain.engine.ThemeMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrismCalcThemeTokens
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
  viewModel: CalculatorViewModel,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current

  var showHistorySheet by rememberSaveable { mutableStateOf(false) }
  var isHistorySearchFocused by remember { mutableStateOf(false) }
  val keyboardFocusRequester = remember { FocusRequester() }

  LaunchedEffect(showHistorySheet) {
    if (!showHistorySheet) {
      isHistorySearchFocused = false
      runCatching { keyboardFocusRequester.requestFocus() }
    }
  }

  val onCopyResult: (String) -> Unit = { value ->
    clipboardManager.setText(AnnotatedString(value))
    scope.launch {
      snackbarHostState.showSnackbar(context.getString(R.string.copied_to_clipboard, value))
    }
  }

  Scaffold(
    modifier =
      modifier
        .fillMaxSize()
        .focusRequester(keyboardFocusRequester)
        .focusable()
        .onPreviewKeyEvent { event ->
          if (showHistorySheet || isHistorySearchFocused) {
            false
          } else {
            handleCalculatorKeyEvent(event, viewModel)
          }
        },
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier =
        Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
      val isExpandedLayout = maxWidth >= 600.dp

      if (isExpandedLayout) {
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(
            modifier =
              Modifier.weight(0.58f)
                .fillMaxHeight()
                .widthIn(max = 620.dp)
          ) {
            CalculatorTopBar(
              calculatorMode = uiState.calculatorMode,
              themeMode = uiState.themeMode,
              historyCount = uiState.history.size,
              showHistoryButton = false,
              onSelectMode = viewModel::onSelectMode,
              onToggleTheme = viewModel::onToggleTheme,
              onOpenHistory = {},
            )
            Spacer(modifier = Modifier.height(8.dp))
            CalculatorDisplay(
              uiState = uiState,
              onToggleAngleMode = viewModel::onToggleAngleMode,
              onCopyResult = onCopyResult,
              onRecallLatest = viewModel::onRecallExpression,
              onOpenHistory = null,
            )
            Spacer(modifier = Modifier.height(10.dp))
            CalculatorKeypadHost(
              uiState = uiState,
              viewModel = viewModel,
              modifier = Modifier.weight(1f),
            )
          }

          Surface(
            modifier = Modifier.weight(0.42f).fillMaxHeight(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            HistoryPanel(
              entries = uiState.filteredHistory,
              totalCount = uiState.history.size,
              searchQuery = uiState.historySearchQuery,
              showPinnedOnly = uiState.showPinnedOnly,
              onSearchChange = viewModel::onHistorySearchChange,
              onTogglePinnedFilter = viewModel::onTogglePinnedFilter,
              onRecallExpression = viewModel::onRecallExpression,
              onInsertResult = viewModel::onInsertHistoryResult,
              onCopyResult = onCopyResult,
              onTogglePin = viewModel::onTogglePin,
              onDeleteEntry = viewModel::onDeleteHistoryEntry,
              onClearUnpinned = viewModel::onClearUnpinnedHistory,
              onClearAll = viewModel::onClearAllHistory,
              onSearchFocusChanged = { focused -> isHistorySearchFocused = focused },
              onClose = null,
            )
          }
        }
      } else {
        Column(modifier = Modifier.fillMaxSize()) {
          CalculatorTopBar(
            calculatorMode = uiState.calculatorMode,
            themeMode = uiState.themeMode,
            historyCount = uiState.history.size,
            showHistoryButton = true,
            onSelectMode = viewModel::onSelectMode,
            onToggleTheme = viewModel::onToggleTheme,
            onOpenHistory = { showHistorySheet = true },
          )
          Spacer(modifier = Modifier.height(8.dp))
          CalculatorDisplay(
            uiState = uiState,
            onToggleAngleMode = viewModel::onToggleAngleMode,
            onCopyResult = onCopyResult,
            onRecallLatest = viewModel::onRecallExpression,
            onOpenHistory = { showHistorySheet = true },
          )
          Spacer(modifier = Modifier.height(10.dp))
          CalculatorKeypadHost(
            uiState = uiState,
            viewModel = viewModel,
            modifier = Modifier.weight(1f),
          )
        }

        if (showHistorySheet) {
          val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
          ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxHeight(0.88f),
          ) {
            HistoryPanel(
              entries = uiState.filteredHistory,
              totalCount = uiState.history.size,
              searchQuery = uiState.historySearchQuery,
              showPinnedOnly = uiState.showPinnedOnly,
              onSearchChange = viewModel::onHistorySearchChange,
              onTogglePinnedFilter = viewModel::onTogglePinnedFilter,
              onRecallExpression = { entry ->
                viewModel.onRecallExpression(entry)
                showHistorySheet = false
              },
              onInsertResult = { entry ->
                viewModel.onInsertHistoryResult(entry)
                showHistorySheet = false
              },
              onCopyResult = onCopyResult,
              onTogglePin = viewModel::onTogglePin,
              onDeleteEntry = viewModel::onDeleteHistoryEntry,
              onClearUnpinned = viewModel::onClearUnpinnedHistory,
              onClearAll = viewModel::onClearAllHistory,
              onSearchFocusChanged = { focused -> isHistorySearchFocused = focused },
              onClose = { showHistorySheet = false },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CalculatorKeypadHost(
  uiState: CalculatorUiState,
  viewModel: CalculatorViewModel,
  modifier: Modifier = Modifier,
) {
  AnimatedContent(
    targetState = uiState.calculatorMode,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    modifier = modifier.fillMaxWidth(),
    label = "calculatorModeTransition",
  ) { mode ->
    when (mode) {
      CalculatorMode.GENERAL -> {
        GeneralKeypad(
          showClearEntry = uiState.showClearEntry,
          onDigit = viewModel::onDigit,
          onDecimal = viewModel::onDecimal,
          onOperator = viewModel::onOperator,
          onPercent = { viewModel.onPostfix("%") },
          onToggleSign = viewModel::onToggleSign,
          onBackspace = viewModel::onBackspace,
          onClear = viewModel::onClear,
          onEquals = viewModel::onEquals,
          modifier = Modifier.fillMaxSize(),
        )
      }
      CalculatorMode.SCIENTIFIC -> {
        ScientificKeypad(
          showClearEntry = uiState.showClearEntry,
          hasMemory = uiState.hasMemory,
          unclosedParentheses = uiState.unclosedParentheses,
          onDigit = viewModel::onDigit,
          onDecimal = viewModel::onDecimal,
          onOperator = viewModel::onOperator,
          onFunction = viewModel::onFunction,
          onReciprocal = viewModel::onReciprocal,
          onConstant = viewModel::onConstant,
          onPostfix = viewModel::onPostfix,
          onOpenParen = viewModel::onOpenParen,
          onCloseParen = viewModel::onCloseParen,
          onToggleSign = viewModel::onToggleSign,
          onBackspace = viewModel::onBackspace,
          onClear = viewModel::onClear,
          onEquals = viewModel::onEquals,
          onMemoryClear = viewModel::onMemoryClear,
          onMemoryRecall = viewModel::onMemoryRecall,
          onMemoryAdd = viewModel::onMemoryAdd,
          onMemorySubtract = viewModel::onMemorySubtract,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
  }
}

@Composable
private fun CalculatorTopBar(
  calculatorMode: CalculatorMode,
  themeMode: ThemeMode,
  historyCount: Int,
  showHistoryButton: Boolean,
  onSelectMode: (CalculatorMode) -> Unit,
  onToggleTheme: () -> Unit,
  onOpenHistory: () -> Unit,
) {
  val calcColors = PrismCalcThemeTokens.calculatorColors

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(calcColors.accentAmber))
        Text(
          text = stringResource(R.string.app_name),
          fontFamily = SpaceGroteskFontFamily,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.testTag("app_title"),
        )
      }

      // Right utility icons: Dark/Light Theme toggle + History
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        IconButton(
          onClick = onToggleTheme,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("theme_toggle_button"),
        ) {
          val isDark = themeMode == ThemeMode.DARK
          Icon(
            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            contentDescription =
              if (isDark) stringResource(R.string.cd_theme_dark)
              else stringResource(R.string.cd_theme_light),
            tint = calcColors.accentAmber,
          )
        }

        if (showHistoryButton) {
          IconButton(
            onClick = onOpenHistory,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("history_button"),
          ) {
            BadgedBox(
              badge = {
                if (historyCount > 0) {
                  Badge(
                    containerColor = calcColors.accentCyan,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ) {
                    Text(
                      text = if (historyCount > 99) "99+" else historyCount.toString(),
                      fontFamily = JetBrainsMonoFontFamily,
                    )
                  }
                }
              }
            ) {
              Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = stringResource(R.string.cd_history_button),
                tint = MaterialTheme.colorScheme.onBackground,
              )
            }
          }
        }
      }
    }

    // Segmented Mode Switcher: General | Scientific
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth().testTag("mode_switcher"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        ModeSegmentButton(
          label = stringResource(R.string.mode_general),
          selected = calculatorMode == CalculatorMode.GENERAL,
          onClick = { onSelectMode(CalculatorMode.GENERAL) },
          testTag = "mode_general_tab",
          modifier = Modifier.weight(1f),
        )
        ModeSegmentButton(
          label = stringResource(R.string.mode_scientific),
          selected = calculatorMode == CalculatorMode.SCIENTIFIC,
          onClick = { onSelectMode(CalculatorMode.SCIENTIFIC) },
          testTag = "mode_scientific_tab",
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun ModeSegmentButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val calcColors = PrismCalcThemeTokens.calculatorColors
  val bg by
    animateColorAsState(
      targetValue = if (selected) calcColors.operatorKey else MaterialTheme.colorScheme.surface,
      label = "modeSegmentBg",
    )
  val fg by
    animateColorAsState(
      targetValue =
        if (selected) calcColors.operatorKeyContent else MaterialTheme.colorScheme.onSurfaceVariant,
      label = "modeSegmentFg",
    )

  Surface(
    onClick = onClick,
    color = bg,
    shape = RoundedCornerShape(10.dp),
    modifier = modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
      Text(
        text = label,
        fontFamily = SpaceGroteskFontFamily,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        color = fg,
      )
    }
  }
}

private fun handleCalculatorKeyEvent(
  event: KeyEvent,
  viewModel: CalculatorViewModel,
): Boolean {
  if (event.type != KeyEventType.KeyDown) return false

  val shift = event.isShiftPressed
  return when (event.key) {
    Key.Zero,
    Key.NumPad0 -> {
      if (shift) viewModel.onCloseParen() else viewModel.onDigit("0")
      true
    }
    Key.One,
    Key.NumPad1 -> {
      if (shift && event.key == Key.One) viewModel.onPostfix("!") else viewModel.onDigit("1")
      true
    }
    Key.Two,
    Key.NumPad2 -> {
      viewModel.onDigit("2")
      true
    }
    Key.Three,
    Key.NumPad3 -> {
      viewModel.onDigit("3")
      true
    }
    Key.Four,
    Key.NumPad4 -> {
      viewModel.onDigit("4")
      true
    }
    Key.Five,
    Key.NumPad5 -> {
      if (shift && event.key == Key.Five) viewModel.onPostfix("%") else viewModel.onDigit("5")
      true
    }
    Key.Six,
    Key.NumPad6 -> {
      if (shift && event.key == Key.Six) viewModel.onOperator("^") else viewModel.onDigit("6")
      true
    }
    Key.Seven,
    Key.NumPad7 -> {
      viewModel.onDigit("7")
      true
    }
    Key.Eight,
    Key.NumPad8 -> {
      if (shift && event.key == Key.Eight) viewModel.onOperator("×") else viewModel.onDigit("8")
      true
    }
    Key.Nine,
    Key.NumPad9 -> {
      if (shift && event.key == Key.Nine) viewModel.onOpenParen() else viewModel.onDigit("9")
      true
    }
    Key.Period,
    Key.NumPadDot -> {
      viewModel.onDecimal()
      true
    }
    Key.Plus,
    Key.NumPadAdd -> {
      viewModel.onOperator("+")
      true
    }
    Key.Equals -> {
      if (shift) viewModel.onOperator("+") else viewModel.onEquals()
      true
    }
    Key.Minus,
    Key.NumPadSubtract -> {
      viewModel.onOperator("−")
      true
    }
    Key.Multiply,
    Key.NumPadMultiply -> {
      viewModel.onOperator("×")
      true
    }
    Key.Slash,
    Key.NumPadDivide -> {
      viewModel.onOperator("÷")
      true
    }
    Key.Enter,
    Key.NumPadEnter -> {
      viewModel.onEquals()
      true
    }
    Key.Backspace -> {
      viewModel.onBackspace()
      true
    }
    Key.Escape,
    Key.Delete -> {
      viewModel.onClear()
      true
    }
    Key.P -> {
      viewModel.onConstant("π")
      true
    }
    Key.E -> {
      viewModel.onConstant("e")
      true
    }
    Key.S -> {
      viewModel.onFunction("sin(")
      true
    }
    Key.C -> {
      viewModel.onFunction("cos(")
      true
    }
    Key.T -> {
      viewModel.onFunction("tan(")
      true
    }
    Key.L -> {
      viewModel.onFunction("ln(")
      true
    }
    else -> false
  }
}
