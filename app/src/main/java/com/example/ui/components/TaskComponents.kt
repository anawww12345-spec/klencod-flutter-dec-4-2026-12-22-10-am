package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DailyTask
import com.example.data.model.StatusFilter
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.ui.FilterState
import com.example.ui.theme.LocalYawmiColors

fun categoryIcon(category: TaskCategory): ImageVector =
  when (category) {
    TaskCategory.WORK -> Icons.Filled.WorkOutline
    TaskCategory.STUDY -> Icons.Filled.MenuBook
    TaskCategory.HEALTH -> Icons.Filled.FitnessCenter
    TaskCategory.PERSONAL -> Icons.Filled.Person
  }

@Composable
fun SmartProgressHeroCard(
  completedCount: Int,
  totalCount: Int,
  progressPercent: Int,
  progressFraction: Float,
  motivationalMessage: String,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = progressFraction.coerceIn(0f, 1f),
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "daily_progress",
    )

  Card(
    modifier = modifier.fillMaxWidth().testTag("smart_progress_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_daily_calm_banner_1796336268883),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize().alpha(0.18f),
      )
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.horizontalGradient(
                colors =
                  listOf(
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                  )
              )
            )
      )

      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "التقدم اليومي",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text =
                if (totalCount == 0) {
                  "لا توجد مهام مجدولة بعد"
                } else {
                  "تم إنجاز $completedCount من $totalCount مهام - $progressPercent%"
                },
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
            )
          }

          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ) {
            Text(
              text = "$progressPercent%",
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
          }
        }

        LinearProgressIndicator(
          progress = { animatedProgress },
          modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          strokeCap = StrokeCap.Round,
        )

        Text(
          text = motivationalMessage,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun TaskFilterBar(
  filterState: FilterState,
  onStatusChange: (StatusFilter) -> Unit,
  onCategoryToggle: (TaskCategory) -> Unit,
  onPriorityToggle: (TaskPriority) -> Unit,
  onClearFilters: () -> Unit,
  onSortByPriority: () -> Unit,
  isReorderMode: Boolean,
  onToggleReorderMode: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semanticColors = LocalYawmiColors.current

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      StatusFilter.entries.forEach { status ->
        FilterChip(
          selected = filterState.status == status,
          onClick = { onStatusChange(status) },
          label = { Text(status.arabicLabel) },
          modifier = Modifier.testTag("filter_status_${status.name.lowercase()}"),
        )
      }

      FilterChip(
        selected = isReorderMode,
        onClick = onToggleReorderMode,
        label = { Text(if (isReorderMode) "إنهاء الترتيب" else "إعادة الترتيب") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.SwapVert,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        },
        modifier = Modifier.testTag("toggle_reorder_chip"),
      )

      TextButton(
        onClick = onSortByPriority,
        modifier = Modifier.testTag("sort_by_priority_button"),
      ) {
        Text("ترتيب بالأولوية")
      }

      if (filterState.hasActiveFilter) {
        FilterChip(
          selected = false,
          onClick = onClearFilters,
          label = { Text("مسح الفلاتر") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Clear,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          modifier = Modifier.testTag("clear_filters_chip"),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TaskCategory.entries.forEach { category ->
        val selected = filterState.category == category
        val tone = semanticColors.categoryTone(category)
        FilterChip(
          selected = selected,
          onClick = { onCategoryToggle(category) },
          label = { Text(category.arabicLabel) },
          leadingIcon = {
            Icon(
              imageVector = categoryIcon(category),
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = tone.container,
              selectedLabelColor = tone.content,
              selectedLeadingIconColor = tone.content,
            ),
          modifier = Modifier.testTag("filter_category_${category.name.lowercase()}"),
        )
      }

      TaskPriority.entries.forEach { priority ->
        val selected = filterState.priority == priority
        val tone = semanticColors.priorityTone(priority)
        FilterChip(
          selected = selected,
          onClick = { onPriorityToggle(priority) },
          label = { Text("أولوية ${priority.arabicLabel}") },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = tone.container,
              selectedLabelColor = tone.content,
            ),
          modifier = Modifier.testTag("filter_priority_${priority.name.lowercase()}"),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
  task: DailyTask,
  showReorderControls: Boolean,
  canMoveUp: Boolean,
  canMoveDown: Boolean,
  onToggleComplete: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semanticColors = LocalYawmiColors.current
  val priorityTone = semanticColors.priorityTone(task.priority)
  val categoryTone = semanticColors.categoryTone(task.category)

  val cardContainer by
    animateColorAsState(
      targetValue =
        if (task.isCompleted) {
          MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        } else {
          MaterialTheme.colorScheme.surface
        },
      animationSpec = tween(durationMillis = 220),
      label = "task_card_bg",
    )

  val checkCircleColor by
    animateColorAsState(
      targetValue =
        if (task.isCompleted) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface,
      animationSpec = tween(durationMillis = 200),
      label = "check_circle_bg",
    )

  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("task_card_${task.id}")
        .clickable(onClick = onToggleComplete),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = cardContainer),
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (task.isCompleted) MaterialTheme.colorScheme.outlineVariant
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (task.isCompleted) 0.dp else 1.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(48.dp)
              .clip(CircleShape)
              .clickable(onClick = onToggleComplete)
              .testTag("task_complete_button_${task.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            modifier = Modifier.size(26.dp),
            shape = CircleShape,
            color = checkCircleColor,
            border =
              BorderStroke(
                width = 2.dp,
                color =
                  if (task.isCompleted) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline,
              ),
          ) {
            if (task.isCompleted) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = "مهمة مكتملة",
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = task.title,
            style = MaterialTheme.typography.titleMedium,
            color =
              if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
              else MaterialTheme.colorScheme.onSurface,
            textDecoration =
              if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.alpha(if (task.isCompleted) 0.72f else 1f),
          )

          if (task.timeSlot.isNotBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = task.timeSlot,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        if (showReorderControls) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(
              onClick = onMoveUp,
              enabled = canMoveUp,
              modifier = Modifier.size(48.dp).testTag("task_move_up_${task.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.KeyboardArrowUp,
                contentDescription = "رفع الأولوية",
              )
            }
            IconButton(
              onClick = onMoveDown,
              enabled = canMoveDown,
              modifier = Modifier.size(48.dp).testTag("task_move_down_${task.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "خفض الأولوية",
              )
            }
          }
        } else {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onEdit,
              modifier = Modifier.size(48.dp).testTag("task_edit_${task.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "تعديل المهمة",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = onDelete,
              modifier = Modifier.size(48.dp).testTag("task_delete_${task.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "حذف المهمة",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        TaskBadge(
          label = task.category.arabicLabel,
          containerColor = categoryTone.container,
          contentColor = categoryTone.content,
          icon = categoryIcon(task.category),
        )
        TaskBadge(
          label = "أولوية ${task.priority.arabicLabel}",
          containerColor = priorityTone.container,
          contentColor = priorityTone.content,
        )
        if (task.isDailyRoutine) {
          val streakSuffix = if (task.routineStreak > 0) " • ${task.routineStreak} يوم" else ""
          TaskBadge(
            label = "روتين يومي$streakSuffix",
            containerColor = semanticColors.routineAccent.container,
            contentColor = semanticColors.routineAccent.content,
            icon = Icons.Filled.Repeat,
          )
        }
      }
    }
  }
}

@Composable
fun TaskBadge(
  label: String,
  containerColor: androidx.compose.ui.graphics.Color,
  contentColor: androidx.compose.ui.graphics.Color,
  icon: ImageVector? = null,
) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = containerColor,
    contentColor = contentColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (icon != null) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(14.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
fun EmptyStateCard(
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_daily_calm_banner_1796336268883),
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().height(130.dp).clip(MaterialTheme.shapes.medium),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (actionLabel != null && onAction != null) {
        Button(onClick = onAction, modifier = Modifier.testTag("empty_state_add_button")) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(actionLabel)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTaskBottomSheet(
  editingTask: DailyTask?,
  defaultRoutine: Boolean,
  onDismiss: () -> Unit,
  onSave:
    (
      title: String,
      timeSlot: String,
      priority: TaskPriority,
      category: TaskCategory,
      isDailyRoutine: Boolean,
    ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember(editingTask) { mutableStateOf(editingTask?.title ?: "") }
  var timeSlot by remember(editingTask) { mutableStateOf(editingTask?.timeSlot ?: "") }
  var priority by remember(editingTask) { mutableStateOf(editingTask?.priority ?: TaskPriority.MEDIUM) }
  var category by remember(editingTask) { mutableStateOf(editingTask?.category ?: TaskCategory.PERSONAL) }
  var isDailyRoutine by remember(editingTask, defaultRoutine) {
    mutableStateOf(editingTask?.isDailyRoutine ?: defaultRoutine)
  }
  var showTitleError by remember { mutableStateOf(false) }

  val timePresets = listOf("الصباح", "الظهيرة", "المساء", "قبل النوم")
  val semanticColors = LocalYawmiColors.current

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text =
          if (editingTask == null) stringResource(R.string.add_task)
          else stringResource(R.string.edit_task),
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it
          if (it.isNotBlank()) showTitleError = false
        },
        label = { Text(stringResource(R.string.task_title_label)) },
        placeholder = { Text(stringResource(R.string.task_title_hint)) },
        isError = showTitleError,
        supportingText =
          if (showTitleError) {
            { Text("يرجى كتابة عنوان للمهمة") }
          } else null,
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = timeSlot,
          onValueChange = { timeSlot = it },
          label = { Text(stringResource(R.string.task_time_label)) },
          placeholder = { Text(stringResource(R.string.task_time_hint)) },
          singleLine = true,
          leadingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null) },
          modifier = Modifier.fillMaxWidth().testTag("task_time_input"),
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          timePresets.forEach { preset ->
            FilterChip(
              selected = timeSlot == preset,
              onClick = { timeSlot = if (timeSlot == preset) "" else preset },
              label = { Text(preset) },
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.priority_label),
          style = MaterialTheme.typography.titleSmall,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TaskPriority.entries.forEach { p ->
            val tone = semanticColors.priorityTone(p)
            FilterChip(
              selected = priority == p,
              onClick = { priority = p },
              label = { Text(p.arabicLabel) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = tone.container,
                  selectedLabelColor = tone.content,
                ),
              modifier = Modifier.weight(1f).testTag("sheet_priority_${p.name.lowercase()}"),
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.category_label),
          style = MaterialTheme.typography.titleSmall,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          TaskCategory.entries.forEach { cat ->
            val tone = semanticColors.categoryTone(cat)
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat.arabicLabel) },
              leadingIcon = {
                Icon(
                  imageVector = categoryIcon(cat),
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = tone.container,
                  selectedLabelColor = tone.content,
                  selectedLeadingIconColor = tone.content,
                ),
              modifier = Modifier.testTag("sheet_category_${cat.name.lowercase()}"),
            )
          }
        }
      }

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier =
          Modifier.fillMaxWidth().clickable { isDailyRoutine = !isDailyRoutine },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
              text = stringResource(R.string.daily_routine_toggle),
              style = MaterialTheme.typography.titleSmall,
            )
            Text(
              text = stringResource(R.string.daily_routine_desc),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = isDailyRoutine,
            onCheckedChange = { isDailyRoutine = it },
            modifier = Modifier.testTag("sheet_routine_switch"),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).testTag("sheet_cancel_button"),
        ) {
          Text(stringResource(R.string.cancel))
        }
        Button(
          onClick = {
            if (title.isBlank()) {
              showTitleError = true
            } else {
              onSave(title, timeSlot, priority, category, isDailyRoutine)
            }
          },
          modifier = Modifier.weight(1f).testTag("sheet_save_button"),
        ) {
          Text(stringResource(R.string.save))
        }
      }
    }
  }
}
