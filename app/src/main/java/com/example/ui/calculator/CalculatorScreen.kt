package com.example.ui.calculator

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.engine.AngleMode
import com.example.domain.engine.ThemeMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrismCalcThemeTokens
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

  val onCopyResult: (String) -> Unit = { value ->
    clipboardManager.setText(AnnotatedString(value))
    scope.launch {
      snackbarHostState.showSnackbar(context.getString(R.string.copied_to_clipboard, value))
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
      val isExpandedLayout = maxWidth >= 600.dp

      if (isExpandedLayout) {
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(modifier = Modifier.weight(0.58f).fillMaxHeight()) {
            CalculatorTopBar(
              angleMode = uiState.angleMode,
              themeMode = uiState.themeMode,
              historyCount = uiState.history.size,
              showHistoryButton = false,
              onToggleAngleMode = viewModel::onToggleAngleMode,
              onSelectThemeMode = viewModel::onSelectThemeMode,
              onOpenHistory = {},
            )
            Spacer(modifier = Modifier.height(8.dp))
            CalculatorDisplay(
              uiState = uiState,
              onCopyResult = onCopyResult,
              onRecallLatest = viewModel::onRecallExpression,
              onOpenHistory = null,
            )
            Spacer(modifier = Modifier.height(12.dp))
            ScientificKeypad(
              isSecondMode = uiState.isSecondMode,
              unclosedParentheses = uiState.unclosedParentheses,
              onDigit = viewModel::onDigit,
              onDecimal = viewModel::onDecimal,
              onOperator = viewModel::onOperator,
              onFunction = viewModel::onFunction,
              onNthRoot = viewModel::onNthRoot,
              onReciprocal = viewModel::onReciprocal,
              onConstant = viewModel::onConstant,
              onPostfix = viewModel::onPostfix,
              onOpenParen = viewModel::onOpenParen,
              onCloseParen = viewModel::onCloseParen,
              onExponentEE = viewModel::onExponentEE,
              onToggleSign = viewModel::onToggleSign,
              onBackspace = viewModel::onBackspace,
              onClear = viewModel::onClear,
              onEquals = viewModel::onEquals,
              onToggleSecond = viewModel::onToggleSecondMode,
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
              onClose = null,
            )
          }
        }
      } else {
        Column(modifier = Modifier.fillMaxSize()) {
          CalculatorTopBar(
            angleMode = uiState.angleMode,
            themeMode = uiState.themeMode,
            historyCount = uiState.history.size,
            showHistoryButton = true,
            onToggleAngleMode = viewModel::onToggleAngleMode,
            onSelectThemeMode = viewModel::onSelectThemeMode,
            onOpenHistory = { showHistorySheet = true },
          )
          Spacer(modifier = Modifier.height(8.dp))
          CalculatorDisplay(
            uiState = uiState,
            onCopyResult = onCopyResult,
            onRecallLatest = viewModel::onRecallExpression,
            onOpenHistory = { showHistorySheet = true },
          )
          Spacer(modifier = Modifier.height(12.dp))
          ScientificKeypad(
            isSecondMode = uiState.isSecondMode,
            unclosedParentheses = uiState.unclosedParentheses,
            onDigit = viewModel::onDigit,
            onDecimal = viewModel::onDecimal,
            onOperator = viewModel::onOperator,
            onFunction = viewModel::onFunction,
            onNthRoot = viewModel::onNthRoot,
            onReciprocal = viewModel::onReciprocal,
            onConstant = viewModel::onConstant,
            onPostfix = viewModel::onPostfix,
            onOpenParen = viewModel::onOpenParen,
            onCloseParen = viewModel::onCloseParen,
            onExponentEE = viewModel::onExponentEE,
            onToggleSign = viewModel::onToggleSign,
            onBackspace = viewModel::onBackspace,
            onClear = viewModel::onClear,
            onEquals = viewModel::onEquals,
            onToggleSecond = viewModel::onToggleSecondMode,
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
              onClose = { showHistorySheet = false },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CalculatorTopBar(
  angleMode: AngleMode,
  themeMode: ThemeMode,
  historyCount: Int,
  showHistoryButton: Boolean,
  onToggleAngleMode: () -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onOpenHistory: () -> Unit,
) {
  val calcColors = PrismCalcThemeTokens.calculatorColors
  var themeMenuExpanded by remember { mutableStateOf(false) }

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // App mark + Angle mode pill
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier =
            Modifier.size(10.dp).clip(CircleShape).background(calcColors.accentAmber)
        )
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      // DEG / RAD Segmented Pill
      Surface(
        onClick = onToggleAngleMode,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("angle_mode_toggle"),
      ) {
        Row(
          modifier = Modifier.padding(4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          AngleModePillItem(
            label = stringResource(R.string.angle_deg),
            selected = angleMode == AngleMode.DEG,
          )
          AngleModePillItem(
            label = stringResource(R.string.angle_rad),
            selected = angleMode == AngleMode.RAD,
          )
        }
      }
    }

    // Right utility icons: Theme switcher + History
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Box {
        IconButton(
          onClick = { themeMenuExpanded = true },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("theme_toggle_button"),
        ) {
          val icon =
            when (themeMode) {
              ThemeMode.DARK -> Icons.Rounded.DarkMode
              ThemeMode.LIGHT -> Icons.Rounded.LightMode
              ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
            }
          Icon(
            imageVector = icon,
            contentDescription = stringResource(R.string.cd_theme_button),
            tint = calcColors.accentAmber,
          )
        }

        DropdownMenu(
          expanded = themeMenuExpanded,
          onDismissRequest = { themeMenuExpanded = false },
        ) {
          ThemeMode.entries.forEach { mode ->
            val labelRes =
              when (mode) {
                ThemeMode.DARK -> R.string.theme_dark
                ThemeMode.LIGHT -> R.string.theme_light
                ThemeMode.SYSTEM -> R.string.theme_system
              }
            val modeIcon =
              when (mode) {
                ThemeMode.DARK -> Icons.Rounded.DarkMode
                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
              }
            DropdownMenuItem(
              text = { Text(stringResource(labelRes)) },
              leadingIcon = { Icon(imageVector = modeIcon, contentDescription = null) },
              trailingIcon = {
                if (mode == themeMode) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = calcColors.accentCyan,
                  )
                }
              },
              onClick = {
                onSelectThemeMode(mode)
                themeMenuExpanded = false
              },
              modifier = Modifier.testTag("theme_option_${mode.name.lowercase()}"),
            )
          }
        }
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
}

@Composable
private fun AngleModePillItem(label: String, selected: Boolean) {
  val calcColors = PrismCalcThemeTokens.calculatorColors
  val bg by
    animateColorAsState(
      targetValue = if (selected) calcColors.operatorKey else MaterialTheme.colorScheme.surface,
      label = "angleBg",
    )
  val fg by
    animateColorAsState(
      targetValue =
        if (selected) calcColors.operatorKeyContent else MaterialTheme.colorScheme.onSurfaceVariant,
      label = "angleFg",
    )

  Surface(
    color = bg,
    shape = RoundedCornerShape(8.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.Bold,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}
