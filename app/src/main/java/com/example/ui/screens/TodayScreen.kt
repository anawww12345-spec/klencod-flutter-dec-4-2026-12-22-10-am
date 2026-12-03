package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DailyTask
import com.example.data.model.StatusFilter
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.ui.TasksUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SmartProgressHeroCard
import com.example.ui.components.TaskCard
import com.example.ui.components.TaskFilterBar

@Composable
fun TodayScreen(
  uiState: TasksUiState,
  onQuickAddTitle: (String) -> Unit,
  onOpenFullAddSheet: () -> Unit,
  onEditTask: (DailyTask) -> Unit,
  onToggleComplete: (DailyTask) -> Unit,
  onDeleteTask: (DailyTask) -> Unit,
  onMoveTaskUp: (List<DailyTask>, Int) -> Unit,
  onMoveTaskDown: (List<DailyTask>, Int) -> Unit,
  onStatusFilterChange: (StatusFilter) -> Unit,
  onCategoryFilterToggle: (TaskCategory) -> Unit,
  onPriorityFilterToggle: (TaskPriority) -> Unit,
  onClearFilters: () -> Unit,
  onSortByPriority: () -> Unit,
  onNavigateToSummary: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var quickTitle by remember { mutableStateOf("") }
  var isReorderMode by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item(key = "progress_hero") {
      SmartProgressHeroCard(
        completedCount = uiState.completedCount,
        totalCount = uiState.totalCount,
        progressPercent = uiState.progressPercent,
        progressFraction = uiState.progressFraction,
        motivationalMessage = uiState.motivationalMessage,
      )
    }

    item(key = "quick_add_bar") {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = quickTitle,
            onValueChange = { quickTitle = it },
            placeholder = { Text("أضف مهمة سريعة لليوم...") },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("quick_add_input"),
          )
          Button(
            onClick = {
              if (quickTitle.isNotBlank()) {
                onQuickAddTitle(quickTitle)
                quickTitle = ""
              } else {
                onOpenFullAddSheet()
              }
            },
            modifier = Modifier.testTag("quick_add_submit"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("إضافة")
          }
        }
      }
    }

    item(key = "filter_bar") {
      TaskFilterBar(
        filterState = uiState.filterState,
        onStatusChange = onStatusFilterChange,
        onCategoryToggle = onCategoryFilterToggle,
        onPriorityToggle = onPriorityFilterToggle,
        onClearFilters = onClearFilters,
        onSortByPriority = onSortByPriority,
        isReorderMode = isReorderMode,
        onToggleReorderMode = { isReorderMode = !isReorderMode },
      )
    }

    item(key = "reorder_hint") {
      AnimatedVisibility(visible = isReorderMode && uiState.filteredTodayTasks.size > 1) {
        Text(
          text = "استخدم الأسهم لرفع أو خفض أولوية المهام حسب رغبتك",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
      }
    }

    if (uiState.filteredTodayTasks.isEmpty() && !uiState.isLoading) {
      item(key = "empty_state") {
        if (uiState.todayTasks.isEmpty()) {
          EmptyStateCard(
            title = stringResource(R.string.empty_today_title),
            subtitle = stringResource(R.string.empty_today_subtitle),
            actionLabel = stringResource(R.string.add_task),
            onAction = onOpenFullAddSheet,
          )
        } else {
          EmptyStateCard(
            title = stringResource(R.string.empty_filtered_title),
            subtitle = stringResource(R.string.empty_filtered_subtitle),
            actionLabel = "عرض كل المهام",
            onAction = onClearFilters,
          )
        }
      }
    } else {
      itemsIndexed(
        items = uiState.filteredTodayTasks,
        key = { _, task -> task.id },
      ) { index, task ->
        TaskCard(
          task = task,
          showReorderControls = isReorderMode,
          canMoveUp = index > 0,
          canMoveDown = index < uiState.filteredTodayTasks.lastIndex,
          onToggleComplete = { onToggleComplete(task) },
          onEdit = { onEditTask(task) },
          onDelete = { onDeleteTask(task) },
          onMoveUp = { onMoveTaskUp(uiState.filteredTodayTasks, index) },
          onMoveDown = { onMoveTaskDown(uiState.filteredTodayTasks, index) },
        )
      }
    }

    if (uiState.todayTasks.isNotEmpty()) {
      item(key = "end_of_day_teaser") {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            ),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.NightlightRound,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Column {
                Text(
                  text = "ملخص نهاية اليوم",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text =
                    "منجز: ${uiState.completedTodayTasks.size} • متبقي: ${uiState.remainingTodayTasks.size}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
              }
            }
            TextButton(
              onClick = onNavigateToSummary,
              modifier = Modifier.testTag("go_to_summary_button"),
            ) {
              Text("عرض الملخص")
            }
          }
        }
      }
    }
  }
}
