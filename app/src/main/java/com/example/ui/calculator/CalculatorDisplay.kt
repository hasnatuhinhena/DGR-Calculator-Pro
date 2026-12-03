package com.example.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CalculationHistoryEntity
import com.example.domain.engine.AngleMode
import com.example.domain.engine.CalculatorMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrismCalcThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculatorDisplay(
  uiState: CalculatorUiState,
  onToggleAngleMode: () -> Unit,
  onCopyResult: (String) -> Unit,
  onRecallLatest: (CalculationHistoryEntity) -> Unit,
  onOpenHistory: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  val calcColors = PrismCalcThemeTokens.calculatorColors
  val exprScrollState = rememberScrollState()
  val resultScrollState = rememberScrollState()

  LaunchedEffect(uiState.expression) { exprScrollState.animateScrollTo(exprScrollState.maxValue) }
  LaunchedEffect(uiState.displayResult) { resultScrollState.scrollTo(0) }

  val shape = RoundedCornerShape(24.dp)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .background(
          brush =
            Brush.verticalGradient(
              colors = listOf(calcColors.displayGradientTop, calcColors.displayGradientBottom)
            )
        )
        .border(width = 1.dp, color = calcColors.displayBorder, shape = shape)
        .padding(horizontal = 16.dp, vertical = 12.dp)
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top telemetry strip: DEG/RAD toggle (in Scientific), Memory badge, and recent tape
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (uiState.calculatorMode == CalculatorMode.SCIENTIFIC) {
          AngleModeSwitchPill(
            angleMode = uiState.angleMode,
            onToggle = onToggleAngleMode,
          )
        }

        if (uiState.hasMemory) {
          Surface(
            color = calcColors.accentAmber.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, calcColors.accentAmber.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(8.dp),
            modifier =
              Modifier.semantics(mergeDescendants = true) {}.testTag("memory_indicator"),
          ) {
            Text(
              text = stringResource(R.string.memory_indicator, uiState.memoryFormatted),
              style = MaterialTheme.typography.labelSmall,
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.SemiBold,
              color = calcColors.accentAmber,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }

        val latest = uiState.latestHistoryEntry
        if (latest != null) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(8.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(8.dp))
                .clickable {
                  if (onOpenHistory != null) {
                    onOpenHistory()
                  } else {
                    onRecallLatest(latest)
                  }
                }
                .testTag("display_recent_tape"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = calcColors.accentCyan,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${latest.expression} = ${latest.result}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        if (uiState.unclosedParentheses > 0) {
          Surface(
            color = calcColors.accentAmber.copy(alpha = 0.16f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = "(×${uiState.unclosedParentheses}",
              style = MaterialTheme.typography.labelSmall,
              fontFamily = JetBrainsMonoFontFamily,
              color = calcColors.accentAmber,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Primary Expression Row
      val expressionFontSize =
        when {
          uiState.isResultShown -> 19.sp
          uiState.expression.length > 22 -> 24.sp
          uiState.expression.length > 14 -> 30.sp
          else -> 36.sp
        }

      Box(
        modifier = Modifier.fillMaxWidth().horizontalScroll(exprScrollState),
        contentAlignment = Alignment.CenterEnd,
      ) {
        Text(
          text = uiState.expression.ifEmpty { if (uiState.isResultShown) "" else "0" },
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = expressionFontSize,
          lineHeight = expressionFontSize * 1.2f,
          fontWeight = if (uiState.isResultShown) FontWeight.Normal else FontWeight.Medium,
          color =
            if (uiState.isResultShown) {
              MaterialTheme.colorScheme.onSurfaceVariant
            } else if (uiState.expression.isEmpty()) {
              MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            } else {
              MaterialTheme.colorScheme.onSurface
            },
          maxLines = 1,
          textAlign = TextAlign.End,
          modifier = Modifier.testTag("display_expression"),
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Result / Live Preview Row
      Row(
        modifier = Modifier.fillMaxWidth().height(50.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
      ) {
        if (uiState.isResultShown) {
          if (uiState.errorMessage == null) {
            IconButton(
              onClick = { onCopyResult(uiState.displayResult) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("copy_result_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_result),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }

          val resultFontSize =
            when {
              uiState.displayResult.length > 16 -> 26.sp
              uiState.displayResult.length > 11 -> 34.sp
              else -> 40.sp
            }

          Box(
            modifier = Modifier.weight(1f).horizontalScroll(resultScrollState),
            contentAlignment = Alignment.CenterEnd,
          ) {
            Text(
              text = uiState.displayResult,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = resultFontSize,
              fontWeight = FontWeight.SemiBold,
              color =
                if (uiState.errorMessage != null) {
                  MaterialTheme.colorScheme.error
                } else {
                  calcColors.accentAmber
                },
              maxLines = 1,
              textAlign = TextAlign.End,
              modifier = Modifier.testTag("display_result"),
            )
          }
        } else {
          AnimatedVisibility(
            visible = uiState.livePreview.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { onCopyResult(uiState.livePreview) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("copy_preview_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = stringResource(R.string.cd_copy_result),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                  modifier = Modifier.size(16.dp),
                )
              }
              Text(
                text = "= ${uiState.livePreview}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal,
                color = calcColors.accentCyan.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.testTag("display_live_preview"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AngleModeSwitchPill(
  angleMode: AngleMode,
  onToggle: () -> Unit,
) {
  Surface(
    onClick = onToggle,
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.testTag("angle_mode_toggle"),
  ) {
    Row(
      modifier = Modifier.padding(3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      AngleSegment(label = stringResource(R.string.angle_deg), selected = angleMode == AngleMode.DEG)
      AngleSegment(label = stringResource(R.string.angle_rad), selected = angleMode == AngleMode.RAD)
    }
  }
}

@Composable
private fun AngleSegment(label: String, selected: Boolean) {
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

  Surface(color = bg, shape = RoundedCornerShape(7.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.Bold,
      color = fg,
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
    )
  }
}
