package com.example.ui.calculator

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrismCalcThemeTokens
import com.example.ui.theme.SpaceGroteskFontFamily

private enum class KeyStyle {
  DIGIT,
  SCIENTIFIC,
  MEMORY_ACTIVE,
  MEMORY_INACTIVE,
  OPERATOR,
  CLEAR,
  EQUALS,
}

private data class CalcKeySpec(
  val label: String,
  val testTag: String,
  val style: KeyStyle,
  val icon: ImageVector? = null,
  val contentDescription: String? = null,
  val badge: String? = null,
  val enabled: Boolean = true,
  val onClick: () -> Unit,
)

@Composable
fun GeneralKeypad(
  showClearEntry: Boolean,
  onDigit: (String) -> Unit,
  onDecimal: () -> Unit,
  onOperator: (String) -> Unit,
  onPercent: () -> Unit,
  onToggleSign: () -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onEquals: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val backspaceDesc = stringResource(R.string.cd_backspace)
  val clearDesc =
    if (showClearEntry) stringResource(R.string.cd_clear) else stringResource(R.string.cd_all_clear)
  val clearLabel = if (showClearEntry) "C" else "AC"

  val rows =
    listOf(
      listOf(
        CalcKeySpec(clearLabel, "key_clear", KeyStyle.CLEAR, contentDescription = clearDesc, onClick = onClear),
        CalcKeySpec("", "key_backspace", KeyStyle.CLEAR, icon = Icons.AutoMirrored.Rounded.Backspace, contentDescription = backspaceDesc, onClick = onBackspace),
        CalcKeySpec("%", "key_percent", KeyStyle.OPERATOR, onClick = onPercent),
        CalcKeySpec("÷", "key_divide", KeyStyle.OPERATOR, onClick = { onOperator("÷") }),
      ),
      listOf(
        CalcKeySpec("7", "key_7", KeyStyle.DIGIT, onClick = { onDigit("7") }),
        CalcKeySpec("8", "key_8", KeyStyle.DIGIT, onClick = { onDigit("8") }),
        CalcKeySpec("9", "key_9", KeyStyle.DIGIT, onClick = { onDigit("9") }),
        CalcKeySpec("×", "key_multiply", KeyStyle.OPERATOR, onClick = { onOperator("×") }),
      ),
      listOf(
        CalcKeySpec("4", "key_4", KeyStyle.DIGIT, onClick = { onDigit("4") }),
        CalcKeySpec("5", "key_5", KeyStyle.DIGIT, onClick = { onDigit("5") }),
        CalcKeySpec("6", "key_6", KeyStyle.DIGIT, onClick = { onDigit("6") }),
        CalcKeySpec("−", "key_minus", KeyStyle.OPERATOR, onClick = { onOperator("−") }),
      ),
      listOf(
        CalcKeySpec("1", "key_1", KeyStyle.DIGIT, onClick = { onDigit("1") }),
        CalcKeySpec("2", "key_2", KeyStyle.DIGIT, onClick = { onDigit("2") }),
        CalcKeySpec("3", "key_3", KeyStyle.DIGIT, onClick = { onDigit("3") }),
        CalcKeySpec("+", "key_plus", KeyStyle.OPERATOR, onClick = { onOperator("+") }),
      ),
      listOf(
        CalcKeySpec("+/-", "key_sign", KeyStyle.DIGIT, onClick = onToggleSign),
        CalcKeySpec("0", "key_0", KeyStyle.DIGIT, onClick = { onDigit("0") }),
        CalcKeySpec(".", "key_decimal", KeyStyle.DIGIT, onClick = onDecimal),
        CalcKeySpec("=", "key_equals", KeyStyle.EQUALS, onClick = onEquals),
      ),
    )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    rows.forEach { rowKeys ->
      Row(
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowKeys.forEach { spec ->
          CalculatorKeyButton(
            spec = spec,
            isCompactGrid = false,
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
        }
      }
    }
  }
}

@Composable
fun ScientificKeypad(
  showClearEntry: Boolean,
  hasMemory: Boolean,
  unclosedParentheses: Int,
  onDigit: (String) -> Unit,
  onDecimal: () -> Unit,
  onOperator: (String) -> Unit,
  onFunction: (String) -> Unit,
  onReciprocal: () -> Unit,
  onConstant: (String) -> Unit,
  onPostfix: (String) -> Unit,
  onOpenParen: () -> Unit,
  onCloseParen: () -> Unit,
  onToggleSign: () -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onEquals: () -> Unit,
  onMemoryClear: () -> Unit,
  onMemoryRecall: () -> Unit,
  onMemoryAdd: () -> Unit,
  onMemorySubtract: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val backspaceDesc = stringResource(R.string.cd_backspace)
  val clearDesc =
    if (showClearEntry) stringResource(R.string.cd_clear) else stringResource(R.string.cd_all_clear)
  val clearLabel = if (showClearEntry) "C" else "AC"

  val memoryRow =
    listOf(
      CalcKeySpec(
        label = "MC",
        testTag = "key_mc",
        style = if (hasMemory) KeyStyle.MEMORY_ACTIVE else KeyStyle.MEMORY_INACTIVE,
        enabled = hasMemory,
        onClick = onMemoryClear,
      ),
      CalcKeySpec(
        label = "MR",
        testTag = "key_mr",
        style = if (hasMemory) KeyStyle.MEMORY_ACTIVE else KeyStyle.MEMORY_INACTIVE,
        enabled = hasMemory,
        onClick = onMemoryRecall,
      ),
      CalcKeySpec("M+", "key_m_plus", KeyStyle.MEMORY_ACTIVE, onClick = onMemoryAdd),
      CalcKeySpec("M-", "key_m_minus", KeyStyle.MEMORY_ACTIVE, onClick = onMemorySubtract),
    )

  val rows =
    listOf(
      // Row 1: All 6 trigonometric & inverse trigonometric functions
      listOf(
        CalcKeySpec("sin", "key_sin", KeyStyle.SCIENTIFIC, onClick = { onFunction("sin(") }),
        CalcKeySpec("cos", "key_cos", KeyStyle.SCIENTIFIC, onClick = { onFunction("cos(") }),
        CalcKeySpec("tan", "key_tan", KeyStyle.SCIENTIFIC, onClick = { onFunction("tan(") }),
        CalcKeySpec("sin⁻¹", "key_asin", KeyStyle.SCIENTIFIC, onClick = { onFunction("asin(") }),
        CalcKeySpec("cos⁻¹", "key_acos", KeyStyle.SCIENTIFIC, onClick = { onFunction("acos(") }),
        CalcKeySpec("tan⁻¹", "key_atan", KeyStyle.SCIENTIFIC, onClick = { onFunction("atan(") }),
      ),
      // Row 2: Powers & base-10/natural exponential & log10
      listOf(
        CalcKeySpec("x²", "key_square", KeyStyle.SCIENTIFIC, onClick = { onPostfix("²") }),
        CalcKeySpec("x³", "key_cube", KeyStyle.SCIENTIFIC, onClick = { onPostfix("³") }),
        CalcKeySpec("xʸ", "key_power", KeyStyle.SCIENTIFIC, onClick = { onOperator("^") }),
        CalcKeySpec("eˣ", "key_exp", KeyStyle.SCIENTIFIC, onClick = { onFunction("e^(") }),
        CalcKeySpec("10ˣ", "key_ten_power", KeyStyle.SCIENTIFIC, onClick = { onFunction("10^(") }),
        CalcKeySpec("log₁₀", "key_log", KeyStyle.SCIENTIFIC, onClick = { onFunction("log(") }),
      ),
      // Row 3: Roots + Top General row
      listOf(
        CalcKeySpec("√x", "key_sqrt", KeyStyle.SCIENTIFIC, onClick = { onFunction("√(") }),
        CalcKeySpec("∛x", "key_cbrt", KeyStyle.SCIENTIFIC, onClick = { onFunction("∛(") }),
        CalcKeySpec(clearLabel, "key_clear", KeyStyle.CLEAR, contentDescription = clearDesc, onClick = onClear),
        CalcKeySpec("", "key_backspace", KeyStyle.CLEAR, icon = Icons.AutoMirrored.Rounded.Backspace, contentDescription = backspaceDesc, onClick = onBackspace),
        CalcKeySpec("%", "key_percent", KeyStyle.OPERATOR, onClick = { onPostfix("%") }),
        CalcKeySpec("÷", "key_divide", KeyStyle.OPERATOR, onClick = { onOperator("÷") }),
      ),
      // Row 4: ln, 1/x + 7 8 9 ×
      listOf(
        CalcKeySpec("ln", "key_ln", KeyStyle.SCIENTIFIC, onClick = { onFunction("ln(") }),
        CalcKeySpec("1/x", "key_reciprocal", KeyStyle.SCIENTIFIC, onClick = onReciprocal),
        CalcKeySpec("7", "key_7", KeyStyle.DIGIT, onClick = { onDigit("7") }),
        CalcKeySpec("8", "key_8", KeyStyle.DIGIT, onClick = { onDigit("8") }),
        CalcKeySpec("9", "key_9", KeyStyle.DIGIT, onClick = { onDigit("9") }),
        CalcKeySpec("×", "key_multiply", KeyStyle.OPERATOR, onClick = { onOperator("×") }),
      ),
      // Row 5: x!, π + 4 5 6 −
      listOf(
        CalcKeySpec("x!", "key_factorial", KeyStyle.SCIENTIFIC, onClick = { onPostfix("!") }),
        CalcKeySpec("π", "key_pi", KeyStyle.SCIENTIFIC, onClick = { onConstant("π") }),
        CalcKeySpec("4", "key_4", KeyStyle.DIGIT, onClick = { onDigit("4") }),
        CalcKeySpec("5", "key_5", KeyStyle.DIGIT, onClick = { onDigit("5") }),
        CalcKeySpec("6", "key_6", KeyStyle.DIGIT, onClick = { onDigit("6") }),
        CalcKeySpec("−", "key_minus", KeyStyle.OPERATOR, onClick = { onOperator("−") }),
      ),
      // Row 6: (, ) + 1 2 3 +
      listOf(
        CalcKeySpec("(", "key_open_paren", KeyStyle.SCIENTIFIC, onClick = onOpenParen),
        CalcKeySpec(
          label = ")",
          testTag = "key_close_paren",
          style = KeyStyle.SCIENTIFIC,
          badge = if (unclosedParentheses > 0) unclosedParentheses.toString() else null,
          onClick = onCloseParen,
        ),
        CalcKeySpec("1", "key_1", KeyStyle.DIGIT, onClick = { onDigit("1") }),
        CalcKeySpec("2", "key_2", KeyStyle.DIGIT, onClick = { onDigit("2") }),
        CalcKeySpec("3", "key_3", KeyStyle.DIGIT, onClick = { onDigit("3") }),
        CalcKeySpec("+", "key_plus", KeyStyle.OPERATOR, onClick = { onOperator("+") }),
      ),
      // Row 7: e, Ans + +/- 0 . =
      listOf(
        CalcKeySpec("e", "key_euler", KeyStyle.SCIENTIFIC, onClick = { onConstant("e") }),
        CalcKeySpec("Ans", "key_ans", KeyStyle.SCIENTIFIC, onClick = { onConstant("Ans") }),
        CalcKeySpec("+/-", "key_sign", KeyStyle.DIGIT, onClick = onToggleSign),
        CalcKeySpec("0", "key_0", KeyStyle.DIGIT, onClick = { onDigit("0") }),
        CalcKeySpec(".", "key_decimal", KeyStyle.DIGIT, onClick = onDecimal),
        CalcKeySpec("=", "key_equals", KeyStyle.EQUALS, onClick = onEquals),
      ),
    )

  Column(modifier = modifier.fillMaxWidth()) {
    // Dedicated Memory Bar (48dp height)
    Row(
      modifier = Modifier.fillMaxWidth().height(48.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      memoryRow.forEach { spec ->
        CalculatorKeyButton(
          spec = spec,
          isCompactGrid = true,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Column(
      modifier = Modifier.fillMaxWidth().weight(1f),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      rows.forEach { rowKeys ->
        Row(
          modifier = Modifier.fillMaxWidth().weight(1f),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          rowKeys.forEach { spec ->
            CalculatorKeyButton(
              spec = spec,
              isCompactGrid = true,
              modifier = Modifier.weight(1f).fillMaxHeight(),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CalculatorKeyButton(
  spec: CalcKeySpec,
  isCompactGrid: Boolean,
  modifier: Modifier = Modifier,
) {
  val calcColors = PrismCalcThemeTokens.calculatorColors
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && spec.enabled) 0.94f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh),
      label = "keyScale",
    )

  val targetContainerColor =
    when (spec.style) {
      KeyStyle.DIGIT -> calcColors.digitKey
      KeyStyle.SCIENTIFIC -> calcColors.scientificKey
      KeyStyle.MEMORY_ACTIVE -> calcColors.scientificKey
      KeyStyle.MEMORY_INACTIVE -> calcColors.scientificKey.copy(alpha = 0.45f)
      KeyStyle.OPERATOR -> calcColors.operatorKey
      KeyStyle.CLEAR -> calcColors.clearKey
      KeyStyle.EQUALS -> calcColors.equalsKey
    }

  val containerColor by animateColorAsState(targetValue = targetContainerColor, label = "keyBg")

  val contentColor =
    when (spec.style) {
      KeyStyle.DIGIT -> calcColors.digitKeyContent
      KeyStyle.SCIENTIFIC -> calcColors.scientificKeyContent
      KeyStyle.MEMORY_ACTIVE -> calcColors.accentAmber
      KeyStyle.MEMORY_INACTIVE -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
      KeyStyle.OPERATOR -> calcColors.operatorKeyContent
      KeyStyle.CLEAR -> calcColors.clearKeyContent
      KeyStyle.EQUALS -> calcColors.equalsKeyContent
    }

  val border =
    when (spec.style) {
      KeyStyle.EQUALS -> null
      KeyStyle.MEMORY_ACTIVE -> BorderStroke(1.dp, calcColors.accentAmber.copy(alpha = 0.3f))
      else -> BorderStroke(1.dp, calcColors.keyBorder.copy(alpha = 0.55f))
    }

  val shape = RoundedCornerShape(if (isCompactGrid) 14.dp else 18.dp)

  Surface(
    onClick = {
      if (spec.enabled) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        spec.onClick()
      }
    },
    enabled = spec.enabled,
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .minimumInteractiveComponentSize()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .testTag(spec.testTag),
    shape = shape,
    color = containerColor,
    contentColor = contentColor,
    border = border,
    interactionSource = interactionSource,
  ) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      if (spec.icon != null) {
        Icon(
          imageVector = spec.icon,
          contentDescription = spec.contentDescription ?: spec.label,
          modifier = Modifier.size(if (isCompactGrid) 20.dp else 24.dp),
        )
      } else {
        val isDigitOrOp =
          spec.style == KeyStyle.DIGIT ||
            spec.style == KeyStyle.OPERATOR ||
            spec.style == KeyStyle.EQUALS
        val fontSize =
          when {
            spec.style == KeyStyle.EQUALS || spec.style == KeyStyle.OPERATOR ->
              if (isCompactGrid) 21.sp else 26.sp
            spec.style == KeyStyle.DIGIT && spec.label == "+/-" ->
              if (isCompactGrid) 14.sp else 18.sp
            spec.style == KeyStyle.DIGIT -> if (isCompactGrid) 19.sp else 24.sp
            spec.label.length >= 4 -> 12.sp
            else -> 14.sp
          }
        Text(
          text = spec.label,
          fontFamily = if (isDigitOrOp) JetBrainsMonoFontFamily else SpaceGroteskFontFamily,
          fontSize = fontSize,
          fontWeight =
            when (spec.style) {
              KeyStyle.EQUALS,
              KeyStyle.OPERATOR -> FontWeight.SemiBold
              KeyStyle.DIGIT -> FontWeight.Medium
              else -> FontWeight.SemiBold
            },
          maxLines = 1,
        )
      }

      if (spec.badge != null) {
        Text(
          text = spec.badge,
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold,
          color = calcColors.accentAmber,
          modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 6.dp),
        )
      }
    }
  }
}
