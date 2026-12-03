package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DailyTask
import com.example.data.model.ThemeMode
import com.example.ui.TasksUiState
import com.example.ui.theme.LocalYawmiColors

@Composable
fun SummaryScreen(
  uiState: TasksUiState,
  onCarryOverRemaining: () -> Unit,
  onBringTaskToToday: (DailyTask) -> Unit,
  onThemeModeChange: (ThemeMode) -> Unit,
  onExportJson: () -> Unit,
  onImportJson: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semanticColors = LocalYawmiColors.current
  val eligibleForCarryOver =
    uiState.remainingTodayTasks.count { !it.isDailyRoutine }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item(key = "eod_summary_card") {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = "ملخص نهاية اليوم",
            style = MaterialTheme.typography.titleLarge,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            StatTile(
              title = "تم إنجازه اليوم",
              count = uiState.completedTodayTasks.size,
              icon = Icons.Filled.CheckCircle,
              containerColor = semanticColors.successTint.container,
              contentColor = semanticColors.successTint.content,
              modifier = Modifier.weight(1f),
            )
            StatTile(
              title = "المهام المتبقية",
              count = uiState.remainingTodayTasks.size,
              icon = Icons.Filled.PendingActions,
              containerColor = semanticColors.mediumPriority.container,
              contentColor = semanticColors.mediumPriority.content,
              modifier = Modifier.weight(1f),
            )
          }

          if (uiState.completedTodayTasks.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "المهام المنجزة (${uiState.completedTodayTasks.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              uiState.completedTodayTasks.take(5).forEach { task ->
                Text(
                  text = "✓ ${task.title}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (uiState.completedTodayTasks.size > 5) {
                Text(
                  text = "+ ${uiState.completedTodayTasks.size - 5} مهام أخرى",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          if (uiState.remainingTodayTasks.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "المهام المتبقية (${uiState.remainingTodayTasks.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
              )
              uiState.remainingTodayTasks.take(5).forEach { task ->
                val suffix = if (task.isDailyRoutine) " (روتين متكرر)" else ""
                Text(
                  text = "• ${task.title}$suffix",
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }

          Button(
            onClick = onCarryOverRemaining,
            enabled = eligibleForCarryOver > 0,
            modifier = Modifier.fillMaxWidth().testTag("carry_over_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.EventRepeat,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              if (eligibleForCarryOver > 0) {
                "${stringResource(R.string.carry_over_button)} ($eligibleForCarryOver)"
              } else {
                "لا توجد مهام غير متكررة متبقية"
              }
            )
          }
        }
      }
    }

    if (uiState.carriedOverTomorrowTasks.isNotEmpty()) {
      item(key = "carried_over_header") {
        Text(
          text = "المهام المرحّلة للغد (${uiState.carriedOverTomorrowTasks.size})",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      items(
        items = uiState.carriedOverTomorrowTasks,
        key = { "tomorrow_${it.id}" },
      ) { task ->
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(text = task.title, style = MaterialTheme.typography.titleSmall)
              Text(
                text = "مجدولة للغد (${task.category.arabicLabel})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            TextButton(
              onClick = { onBringTaskToToday(task) },
              modifier = Modifier.testTag("bring_to_today_${task.id}"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Undo,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("إرجاع لليوم")
            }
          }
        }
      }
    }

    item(key = "theme_card") {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "مظهر التطبيق",
            style = MaterialTheme.typography.titleMedium,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ThemeMode.entries.forEach { mode ->
              val icon =
                when (mode) {
                  ThemeMode.SYSTEM -> Icons.Filled.PhoneAndroid
                  ThemeMode.LIGHT -> Icons.Filled.LightMode
                  ThemeMode.DARK -> Icons.Filled.DarkMode
                }
              FilterChip(
                selected = uiState.themeMode == mode,
                onClick = { onThemeModeChange(mode) },
                label = { Text(mode.arabicLabel) },
                leadingIcon = {
                  Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.weight(1f).testTag("theme_chip_${mode.name.lowercase()}"),
              )
            }
          }
        }
      }
    }

    item(key = "backup_card") {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "حفظ البيانات والنسخ الاحتياطي",
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text =
              "يتم حفظ جميع مهامك وتفضيلاتك تلقائياً على جهازك. يمكنك تصدير نسخة JSON احتياطية أو استعادتها في أي وقت.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = onExportJson,
            modifier = Modifier.fillMaxWidth().testTag("export_json_button"),
          ) {
            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.export_json))
          }
          OutlinedButton(
            onClick = onImportJson,
            modifier = Modifier.fillMaxWidth().testTag("import_json_button"),
          ) {
            Icon(
              Icons.Filled.UploadFile,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.import_json))
          }
        }
      }
    }
  }
}

@Composable
private fun StatTile(
  title: String,
  count: Int,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  containerColor: androidx.compose.ui.graphics.Color,
  contentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = containerColor,
    contentColor = contentColor,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(text = title, style = MaterialTheme.typography.labelLarge)
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = "$count",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
