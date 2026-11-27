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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.Color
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
  SCIENTIFIC_ACTIVE,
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
  val onClick: () -> Unit,
)

@Composable
fun ScientificKeypad(
  isSecondMode: Boolean,
  unclosedParentheses: Int,
  onDigit: (String) -> Unit,
  onDecimal: () -> Unit,
  onOperator: (String) -> Unit,
  onFunction: (String) -> Unit,
  onNthRoot: () -> Unit,
  onReciprocal: () -> Unit,
  onConstant: (String) -> Unit,
  onPostfix: (String) -> Unit,
  onOpenParen: () -> Unit,
  onCloseParen: () -> Unit,
  onExponentEE: () -> Unit,
  onToggleSign: () -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onEquals: () -> Unit,
  onToggleSecond: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val backspaceDesc = stringResource(R.string.cd_backspace)
  val clearDesc = stringResource(R.string.cd_clear)

  val rows =
    listOf(
      // Row 1: Mode & Trig / Natural Log
      listOf(
        CalcKeySpec(
          label = stringResource(R.string.second_mode),
          testTag = "key_second",
          style = if (isSecondMode) KeyStyle.SCIENTIFIC_ACTIVE else KeyStyle.SCIENTIFIC,
          onClick = onToggleSecond,
        ),
        CalcKeySpec(
          label = if (isSecondMode) "sin⁻¹" else "sin",
          testTag = "key_sin",
          style = KeyStyle.SCIENTIFIC,
          onClick = { onFunction(if (isSecondMode) "asin(" else "sin(") },
        ),
        CalcKeySpec(
          label = if (isSecondMode) "cos⁻¹" else "cos",
          testTag = "key_cos",
          style = KeyStyle.SCIENTIFIC,
          onClick = { onFunction(if (isSecondMode) "acos(" else "cos(") },
        ),
        CalcKeySpec(
          label = if (isSecondMode) "tan⁻¹" else "tan",
          testTag = "key_tan",
          style = KeyStyle.SCIENTIFIC,
          onClick = { onFunction(if (isSecondMode) "atan(" else "tan(") },
        ),
        CalcKeySpec(
          label = if (isSecondMode) "eˣ" else "ln",
          testTag = "key_ln",
          style = KeyStyle.SCIENTIFIC,
          onClick = { onFunction(if (isSecondMode) "e^(" else "ln(") },
        ),
      ),
      // Row 2: Powers, Logs, Roots, Parens
      listOf(
        CalcKeySpec(
          label = if (isSecondMode) "ʸ√x" else "xʸ",
          testTag = "key_power",
          style = KeyStyle.SCIENTIFIC,
          onClick = { if (isSecondMode) onNthRoot() else onOperator("^") },
        ),
        CalcKeySpec(
          label = if (isSecondMode) "10ˣ" else "log",
          testTag = "key_log",
          style = KeyStyle.SCIENTIFIC,
          onClick = { onFunction(if (isSecondMode) "10^(" else "log(") },
        ),
        CalcKeySpec(
          label = if (isSecondMode) "x²" else "√",
          testTag = "key_sqrt",
          style = KeyStyle.SCIENTIFIC,
          onClick = { if (isSecondMode) onPostfix("²") else onFunction("√(") },
        ),
        CalcKeySpec(
          label = "(",
          testTag = "key_open_paren",
          style = KeyStyle.SCIENTIFIC,
          onClick = onOpenParen,
        ),
        CalcKeySpec(
          label = ")",
          testTag = "key_close_paren",
          style = KeyStyle.SCIENTIFIC,
          badge = if (unclosedParentheses > 0) unclosedParentheses.toString() else null,
          onClick = onCloseParen,
        ),
      ),
      // Row 3: Clear, Backspace, Percent, Factorial/Reciprocal, Divide
      listOf(
        CalcKeySpec(
          label = "AC",
          testTag = "key_clear",
          style = KeyStyle.CLEAR,
          contentDescription = clearDesc,
          onClick = onClear,
        ),
        CalcKeySpec(
          label = "",
          testTag = "key_backspace",
          style = KeyStyle.CLEAR,
          icon = Icons.AutoMirrored.Rounded.Backspace,
          contentDescription = backspaceDesc,
          onClick = onBackspace,
        ),
        CalcKeySpec(
          label = "%",
          testTag = "key_percent",
          style = KeyStyle.SCIENTIFIC,
          onClick = { onPostfix("%") },
        ),
        CalcKeySpec(
          label = if (isSecondMode) "1/x" else "n!",
          testTag = "key_factorial",
          style = KeyStyle.SCIENTIFIC,
          onClick = { if (isSecondMode) onReciprocal() else onPostfix("!") },
        ),
        CalcKeySpec(
          label = "÷",
          testTag = "key_divide",
          style = KeyStyle.OPERATOR,
          onClick = { onOperator("÷") },
        ),
      ),
      // Row 4: Pi/sinh, 7, 8, 9, Multiply
      listOf(
        CalcKeySpec(
          label = if (isSecondMode) "sinh" else "π",
          testTag = "key_pi",
          style = KeyStyle.SCIENTIFIC,
          onClick = { if (isSecondMode) onFunction("sinh(") else onConstant("π") },
        ),
        CalcKeySpec(
          label = "7",
          testTag = "key_7",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("7") },
        ),
        CalcKeySpec(
          label = "8",
          testTag = "key_8",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("8") },
        ),
        CalcKeySpec(
          label = "9",
          testTag = "key_9",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("9") },
        ),
        CalcKeySpec(
          label = "×",
          testTag = "key_multiply",
          style = KeyStyle.OPERATOR,
          onClick = { onOperator("×") },
        ),
      ),
      // Row 5: e/cosh, 4, 5, 6, Minus
      listOf(
        CalcKeySpec(
          label = if (isSecondMode) "cosh" else "e",
          testTag = "key_euler",
          style = KeyStyle.SCIENTIFIC,
          onClick = { if (isSecondMode) onFunction("cosh(") else onConstant("e") },
        ),
        CalcKeySpec(
          label = "4",
          testTag = "key_4",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("4") },
        ),
        CalcKeySpec(
          label = "5",
          testTag = "key_5",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("5") },
        ),
        CalcKeySpec(
          label = "6",
          testTag = "key_6",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("6") },
        ),
        CalcKeySpec(
          label = "−",
          testTag = "key_minus",
          style = KeyStyle.OPERATOR,
          onClick = { onOperator("−") },
        ),
      ),
      // Row 6: Ans/tanh, 1, 2, 3, Plus
      listOf(
        CalcKeySpec(
          label = if (isSecondMode) "tanh" else "Ans",
          testTag = "key_ans",
          style = KeyStyle.SCIENTIFIC,
          onClick = { if (isSecondMode) onFunction("tanh(") else onConstant("Ans") },
        ),
        CalcKeySpec(
          label = "1",
          testTag = "key_1",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("1") },
        ),
        CalcKeySpec(
          label = "2",
          testTag = "key_2",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("2") },
        ),
        CalcKeySpec(
          label = "3",
          testTag = "key_3",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("3") },
        ),
        CalcKeySpec(
          label = "+",
          testTag = "key_plus",
          style = KeyStyle.OPERATOR,
          onClick = { onOperator("+") },
        ),
      ),
      // Row 7: +/-, 0, ., EE, =
      listOf(
        CalcKeySpec(
          label = "±",
          testTag = "key_sign",
          style = KeyStyle.DIGIT,
          onClick = onToggleSign,
        ),
        CalcKeySpec(
          label = "0",
          testTag = "key_0",
          style = KeyStyle.DIGIT,
          onClick = { onDigit("0") },
        ),
        CalcKeySpec(
          label = ".",
          testTag = "key_decimal",
          style = KeyStyle.DIGIT,
          onClick = onDecimal,
        ),
        CalcKeySpec(
          label = "EE",
          testTag = "key_ee",
          style = KeyStyle.SCIENTIFIC,
          onClick = onExponentEE,
        ),
        CalcKeySpec(
          label = "=",
          testTag = "key_equals",
          style = KeyStyle.EQUALS,
          onClick = onEquals,
        ),
      ),
    )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    rows.forEach { rowKeys ->
      Row(
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        rowKeys.forEach { spec ->
          CalculatorKeyButton(
            spec = spec,
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
        }
      }
    }
  }
}

@Composable
private fun CalculatorKeyButton(
  spec: CalcKeySpec,
  modifier: Modifier = Modifier,
) {
  val calcColors = PrismCalcThemeTokens.calculatorColors
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.94f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh),
      label = "keyScale",
    )

  val targetContainerColor =
    when (spec.style) {
      KeyStyle.DIGIT -> calcColors.digitKey
      KeyStyle.SCIENTIFIC -> calcColors.scientificKey
      KeyStyle.SCIENTIFIC_ACTIVE -> calcColors.scientificActiveKey
      KeyStyle.OPERATOR -> calcColors.operatorKey
      KeyStyle.CLEAR -> calcColors.clearKey
      KeyStyle.EQUALS -> calcColors.equalsKey
    }

  val containerColor by
    animateColorAsState(targetValue = targetContainerColor, label = "keyBg")

  val contentColor =
    when (spec.style) {
      KeyStyle.DIGIT -> calcColors.digitKeyContent
      KeyStyle.SCIENTIFIC -> calcColors.scientificKeyContent
      KeyStyle.SCIENTIFIC_ACTIVE -> calcColors.scientificActiveContent
      KeyStyle.OPERATOR -> calcColors.operatorKeyContent
      KeyStyle.CLEAR -> calcColors.clearKeyContent
      KeyStyle.EQUALS -> calcColors.equalsKeyContent
    }

  val border =
    when (spec.style) {
      KeyStyle.EQUALS -> null
      KeyStyle.SCIENTIFIC_ACTIVE -> BorderStroke(1.dp, calcColors.accentCyan.copy(alpha = 0.6f))
      else -> BorderStroke(1.dp, calcColors.keyBorder.copy(alpha = 0.55f))
    }

  val shape = RoundedCornerShape(16.dp)

  Surface(
    onClick = {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      spec.onClick()
    },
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
          modifier = Modifier.size(22.dp),
        )
      } else {
        val isDigitOrOp = spec.style == KeyStyle.DIGIT || spec.style == KeyStyle.OPERATOR || spec.style == KeyStyle.EQUALS
        val fontSize =
          when {
            spec.style == KeyStyle.EQUALS || spec.style == KeyStyle.OPERATOR -> 24.sp
            spec.style == KeyStyle.DIGIT -> 22.sp
            spec.label.length >= 4 -> 13.sp
            else -> 15.sp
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
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = calcColors.accentAmber,
          modifier = Modifier.align(Alignment.TopEnd).padding(top = 5.dp, end = 7.dp),
        )
      }
    }
  }
}
