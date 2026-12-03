package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DailyTask
import com.example.ui.TasksUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TaskCard

@Composable
fun RoutineScreen(
  uiState: TasksUiState,
  onAddRoutineTask: () -> Unit,
  onEditTask: (DailyTask) -> Unit,
  onToggleComplete: (DailyTask) -> Unit,
  onDeleteTask: (DailyTask) -> Unit,
  onResetRoutinesForNewDay: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val completedRoutines = uiState.routineTasks.count { it.isCompleted }
  val totalRoutines = uiState.routineTasks.size

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item(key = "routine_header_card") {
      Card(
        shape = MaterialTheme.shapes.large,
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
          ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Repeat,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(26.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "الروتين اليومي المتكرر",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                text =
                  if (totalRoutines == 0) "أضف عاداتك اليومية لتتكرر تلقائياً كل يوم"
                  else "منجز اليوم $completedRoutines من $totalRoutines عادة يومية",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onAddRoutineTask,
              modifier = Modifier.weight(1f).testTag("add_routine_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("عادة جديدة")
            }

            if (totalRoutines > 0) {
              OutlinedButton(
                onClick = onResetRoutinesForNewDay,
                modifier = Modifier.weight(1f).testTag("reset_routines_button"),
              ) {
                Icon(
                  Icons.Filled.Refresh,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("بدء يوم جديد")
              }
            }
          }
        }
      }
    }

    if (uiState.routineTasks.isEmpty() && !uiState.isLoading) {
      item(key = "routine_empty") {
        EmptyStateCard(
          title = stringResource(R.string.empty_routine_title),
          subtitle = stringResource(R.string.empty_routine_subtitle),
          actionLabel = "إضافة مهمة متكررة",
          onAction = onAddRoutineTask,
        )
      }
    } else {
      itemsIndexed(
        items = uiState.routineTasks,
        key = { _, task -> task.id },
      ) { _, task ->
        TaskCard(
          task = task,
          showReorderControls = false,
          canMoveUp = false,
          canMoveDown = false,
          onToggleComplete = { onToggleComplete(task) },
          onEdit = { onEditTask(task) },
          onDelete = { onDeleteTask(task) },
          onMoveUp = {},
          onMoveDown = {},
        )
      }
    }
  }
}
