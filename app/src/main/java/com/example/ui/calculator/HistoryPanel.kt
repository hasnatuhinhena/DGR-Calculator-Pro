package com.example.ui.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CalculationHistoryEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrismCalcThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryPanel(
  entries: List<CalculationHistoryEntity>,
  totalCount: Int,
  searchQuery: String,
  showPinnedOnly: Boolean,
  onSearchChange: (String) -> Unit,
  onTogglePinnedFilter: () -> Unit,
  onRecallExpression: (CalculationHistoryEntity) -> Unit,
  onInsertResult: (CalculationHistoryEntity) -> Unit,
  onCopyResult: (String) -> Unit,
  onTogglePin: (CalculationHistoryEntity) -> Unit,
  onDeleteEntry: (Long) -> Unit,
  onClearUnpinned: () -> Unit,
  onClearAll: () -> Unit,
  onSearchFocusChanged: (Boolean) -> Unit = {},
  onClose: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val calcColors = PrismCalcThemeTokens.calculatorColors
  var showClearDialog by remember { mutableStateOf(false) }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      title = { Text(stringResource(R.string.history_clear_dialog_title)) },
      text = { Text(stringResource(R.string.history_clear_dialog_message)) },
      confirmButton = {
        TextButton(
          onClick = {
            onClearAll()
            showClearDialog = false
          },
          modifier = Modifier.testTag("confirm_clear_all_history"),
        ) {
          Text(
            text = stringResource(R.string.history_clear_all),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        Row {
          TextButton(
            onClick = { showClearDialog = false },
            modifier = Modifier.testTag("cancel_clear_history"),
          ) {
            Text(stringResource(R.string.cancel))
          }
          TextButton(
            onClick = {
              onClearUnpinned()
              showClearDialog = false
            },
            modifier = Modifier.testTag("confirm_clear_unpinned_history"),
          ) {
            Text(stringResource(R.string.history_clear_unpinned))
          }
        }
      },
    )
  }

  Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.History,
          contentDescription = null,
          tint = calcColors.accentCyan,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = stringResource(R.string.history_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (totalCount > 0) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = totalCount.toString(),
              style = MaterialTheme.typography.labelSmall,
              fontFamily = JetBrainsMonoFontFamily,
              color = calcColors.accentCyan,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (totalCount > 0) {
          IconButton(
            onClick = { showClearDialog = true },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_history_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = stringResource(R.string.cd_clear_history),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
        if (onClose != null) {
          IconButton(
            onClick = onClose,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("close_history_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_close_history),
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Search & Pinned filter
    if (totalCount > 0) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        placeholder = {
          Text(
            text = stringResource(R.string.history_search_hint),
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = calcColors.accentCyan,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .onFocusChanged { onSearchFocusChanged(it.isFocused) }
            .testTag("history_search_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = !showPinnedOnly,
          onClick = { if (showPinnedOnly) onTogglePinnedFilter() },
          label = { Text(stringResource(R.string.history_filter_all)) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = calcColors.operatorKey,
              selectedLabelColor = calcColors.operatorKeyContent,
            ),
          modifier = Modifier.testTag("history_filter_all"),
        )
        FilterChip(
          selected = showPinnedOnly,
          onClick = { if (!showPinnedOnly) onTogglePinnedFilter() },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.PushPin,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
          },
          label = { Text(stringResource(R.string.history_filter_pinned)) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = calcColors.accentAmber.copy(alpha = 0.2f),
              selectedLabelColor = calcColors.accentAmber,
              selectedLeadingIconColor = calcColors.accentAmber,
            ),
          modifier = Modifier.testTag("history_filter_pinned"),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
    }

    if (entries.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxWidth().weight(1f),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(24.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(48.dp),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text =
              if (totalCount == 0) {
                stringResource(R.string.history_empty_title)
              } else {
                stringResource(R.string.history_empty_search)
              },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (totalCount == 0) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.history_empty_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f).testTag("history_list"),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(entries, key = { it.id }) { entry ->
          HistoryItemCard(
            entry = entry,
            onRecallExpression = { onRecallExpression(entry) },
            onInsertResult = { onInsertResult(entry) },
            onCopyResult = { onCopyResult(entry.result) },
            onTogglePin = { onTogglePin(entry) },
            onDelete = { onDeleteEntry(entry.id) },
            modifier = Modifier.animateItem(),
          )
        }
      }
    }
  }
}

@Composable
private fun HistoryItemCard(
  entry: CalculationHistoryEntity,
  onRecallExpression: () -> Unit,
  onInsertResult: () -> Unit,
  onCopyResult: () -> Unit,
  onTogglePin: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val calcColors = PrismCalcThemeTokens.calculatorColors
  val formattedTime = remember(entry.timestamp) { formatHistoryTimestamp(entry.timestamp) }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (entry.isPinned) {
            calcColors.accentAmber.copy(alpha = 0.45f)
          } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
          },
      ),
    modifier = modifier.fillMaxWidth().testTag("history_card_${entry.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      // Metadata row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color = calcColors.scientificKey,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = entry.angleMode,
              style = MaterialTheme.typography.labelSmall,
              fontFamily = JetBrainsMonoFontFamily,
              color = calcColors.accentCyan,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          Text(
            text = formattedTime,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onCopyResult,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("history_copy_${entry.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = stringResource(R.string.cd_copy_result),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = onTogglePin,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("history_pin_${entry.id}"),
          ) {
            Icon(
              imageVector = if (entry.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
              contentDescription =
                if (entry.isPinned) {
                  stringResource(R.string.cd_unpin_entry)
                } else {
                  stringResource(R.string.cd_pin_entry)
                },
              tint =
                if (entry.isPinned) {
                  calcColors.accentAmber
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("history_delete_${entry.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(R.string.cd_delete_entry),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      // Expression (tap to recall expression)
      Text(
        text = entry.expression,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onRecallExpression)
            .padding(vertical = 4.dp),
      )

      // Result (tap to insert result)
      Text(
        text = "= ${entry.result}",
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = calcColors.accentAmber,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onInsertResult)
            .padding(vertical = 2.dp),
      )

      Spacer(modifier = Modifier.height(6.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
          color = calcColors.scientificKey,
          shape = RoundedCornerShape(8.dp),
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onRecallExpression)
              .testTag("history_use_expr_${entry.id}"),
        ) {
          Text(
            text = stringResource(R.string.tap_to_use_expr),
            style = MaterialTheme.typography.labelSmall,
            color = calcColors.accentCyan,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
        Surface(
          color = calcColors.accentAmber.copy(alpha = 0.14f),
          shape = RoundedCornerShape(8.dp),
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onInsertResult)
              .testTag("history_use_ans_${entry.id}"),
        ) {
          Text(
            text = stringResource(R.string.tap_to_use_ans),
            style = MaterialTheme.typography.labelSmall,
            color = calcColors.accentAmber,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
    }
  }
}

private fun formatHistoryTimestamp(timestamp: Long): String {
  val diff = System.currentTimeMillis() - timestamp
  return when {
    diff < 60_000L -> "Just now"
    diff < 3_600_000L -> "${diff / 60_000L}m ago"
    else -> SimpleDateFormat("HH:mm · MMM d", Locale.getDefault()).format(Date(timestamp))
  }
}
