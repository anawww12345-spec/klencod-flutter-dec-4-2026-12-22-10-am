package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.DailyTask
import com.example.data.model.DateHelpers
import com.example.data.model.ThemeMode
import com.example.ui.AppDestination
import com.example.ui.TasksViewModel
import com.example.ui.UiEvent
import com.example.ui.components.AddEditTaskBottomSheet
import com.example.ui.screens.RoutineScreen
import com.example.ui.screens.SummaryScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.YawmiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { YawmiApp() }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YawmiApp(viewModel: TasksViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  var currentDestination by remember { mutableStateOf(AppDestination.TODAY) }
  var showTaskSheet by remember { mutableStateOf(false) }
  var editingTask by remember { mutableStateOf<DailyTask?>(null) }
  var defaultRoutineInSheet by remember { mutableStateOf(false) }
  var pendingImportJson by remember { mutableStateOf<String?>(null) }

  if (currentDestination != AppDestination.TODAY) {
    BackHandler { currentDestination = AppDestination.TODAY }
  }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is UiEvent.Message -> {
          snackbarHostState.showSnackbar(
            message = event.text,
            duration = SnackbarDuration.Short,
          )
        }
        is UiEvent.TaskDeleted -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "تم حذف «${event.task.title}»",
              actionLabel = "تراجع",
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.restoreDeletedTask(event.task)
          }
        }
      }
    }
  }

  val exportLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
      if (uri != null) {
        scope.launch {
          runCatching {
            val json = viewModel.exportJson()
            withContext(Dispatchers.IO) {
              context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
              } ?: error("تعذر فتح الملف للحفظ")
            }
          }.onSuccess {
            viewModel.emitMessage("تم تصدير النسخة الاحتياطية بنجاح")
          }.onFailure {
            viewModel.emitMessage("تعذر حفظ ملف النسخة الاحتياطية")
          }
        }
      }
    }

  val importLauncher =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      if (uri != null) {
        scope.launch {
          runCatching {
            withContext(Dispatchers.IO) {
              context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
              } ?: error("تعذر قراءة الملف")
            }
          }.onSuccess { rawJson ->
            pendingImportJson = rawJson
          }.onFailure {
            viewModel.emitMessage("تعذر قراءة ملف JSON المحدد")
          }
        }
      }
    }

  YawmiTheme(themeMode = uiState.themeMode) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useRail = maxWidth >= 700.dp

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          TopAppBar(
            title = {
              Column {
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                  text = uiState.todayArabicLabel,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            },
            actions = {
              IconButton(
                onClick = viewModel::cycleThemeMode,
                modifier = Modifier.testTag("top_theme_toggle"),
              ) {
                val themeIcon =
                  when (uiState.themeMode) {
                    ThemeMode.LIGHT -> Icons.Filled.LightMode
                    ThemeMode.DARK -> Icons.Filled.DarkMode
                    ThemeMode.SYSTEM -> Icons.Filled.PhoneAndroid
                  }
                Icon(
                  imageVector = themeIcon,
                  contentDescription = "تبديل المظهر (${uiState.themeMode.arabicLabel})",
                )
              }
            },
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                scrolledContainerColor = MaterialTheme.colorScheme.surface,
              ),
          )
        },
        floatingActionButton = {
          if (currentDestination != AppDestination.SUMMARY) {
            ExtendedFloatingActionButton(
              onClick = {
                editingTask = null
                defaultRoutineInSheet = currentDestination == AppDestination.ROUTINE
                showTaskSheet = true
              },
              icon = { Icon(Icons.Filled.Add, contentDescription = null) },
              text = {
                Text(
                  if (currentDestination == AppDestination.ROUTINE) "عادة جديدة"
                  else stringResource(R.string.add_task)
                )
              },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("add_task_fab"),
            )
          }
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar {
              AppDestination.entries.forEach { dest ->
                val selected = currentDestination == dest
                NavigationBarItem(
                  selected = selected,
                  onClick = { currentDestination = dest },
                  icon = {
                    Icon(
                      imageVector = destinationIcon(dest, selected),
                      contentDescription = dest.title,
                    )
                  },
                  label = { Text(dest.title) },
                  modifier = Modifier.testTag("nav_bar_${dest.name.lowercase()}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          horizontalArrangement = Arrangement.Center,
        ) {
          if (useRail) {
            NavigationRail(modifier = Modifier.fillMaxHeight()) {
              AppDestination.entries.forEach { dest ->
                val selected = currentDestination == dest
                NavigationRailItem(
                  selected = selected,
                  onClick = { currentDestination = dest },
                  icon = {
                    Icon(
                      imageVector = destinationIcon(dest, selected),
                      contentDescription = dest.title,
                    )
                  },
                  label = { Text(dest.title) },
                  modifier = Modifier.testTag("nav_rail_${dest.name.lowercase()}"),
                )
              }
            }
          }

          Box(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentAlignment = Alignment.TopCenter,
          ) {
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
              when (currentDestination) {
                AppDestination.TODAY -> {
                  TodayScreen(
                    uiState = uiState,
                    onQuickAddTitle = { title ->
                      viewModel.saveTask(
                        editingTask = null,
                        title = title,
                        timeSlot = "",
                        priority = com.example.data.model.TaskPriority.MEDIUM,
                        category = com.example.data.model.TaskCategory.PERSONAL,
                        isDailyRoutine = false,
                      )
                    },
                    onOpenFullAddSheet = {
                      editingTask = null
                      defaultRoutineInSheet = false
                      showTaskSheet = true
                    },
                    onEditTask = { task ->
                      editingTask = task
                      defaultRoutineInSheet = task.isDailyRoutine
                      showTaskSheet = true
                    },
                    onToggleComplete = viewModel::toggleCompletion,
                    onDeleteTask = { task -> viewModel.deleteTask(task) },
                    onMoveTaskUp = viewModel::moveTaskUp,
                    onMoveTaskDown = viewModel::moveTaskDown,
                    onStatusFilterChange = viewModel::setStatusFilter,
                    onCategoryFilterToggle = viewModel::setCategoryFilter,
                    onPriorityFilterToggle = viewModel::setPriorityFilter,
                    onClearFilters = viewModel::clearFilters,
                    onSortByPriority = viewModel::sortByPriority,
                    onNavigateToSummary = { currentDestination = AppDestination.SUMMARY },
                  )
                }

                AppDestination.ROUTINE -> {
                  RoutineScreen(
                    uiState = uiState,
                    onAddRoutineTask = {
                      editingTask = null
                      defaultRoutineInSheet = true
                      showTaskSheet = true
                    },
                    onEditTask = { task ->
                      editingTask = task
                      defaultRoutineInSheet = task.isDailyRoutine
                      showTaskSheet = true
                    },
                    onToggleComplete = viewModel::toggleCompletion,
                    onDeleteTask = { task -> viewModel.deleteTask(task) },
                    onResetRoutinesForNewDay = viewModel::resetRoutinesForNewDay,
                  )
                }

                AppDestination.SUMMARY -> {
                  SummaryScreen(
                    uiState = uiState,
                    onCarryOverRemaining = viewModel::carryOverRemainingToTomorrow,
                    onBringTaskToToday = viewModel::bringTaskToToday,
                    onThemeModeChange = viewModel::setThemeMode,
                    onExportJson = {
                      exportLauncher.launch("yawmi_backup_${DateHelpers.todayIso()}.json")
                    },
                    onImportJson = {
                      importLauncher.launch(arrayOf("application/json", "text/plain"))
                    },
                  )
                }
              }
            }
          }
        }
      }

      if (showTaskSheet) {
        AddEditTaskBottomSheet(
          editingTask = editingTask,
          defaultRoutine = defaultRoutineInSheet,
          onDismiss = { showTaskSheet = false },
          onSave = { title, timeSlot, priority, category, isDailyRoutine ->
            viewModel.saveTask(
              editingTask = editingTask,
              title = title,
              timeSlot = timeSlot,
              priority = priority,
              category = category,
              isDailyRoutine = isDailyRoutine,
            )
            showTaskSheet = false
          },
        )
      }

      val importJson = pendingImportJson
      if (importJson != null) {
        AlertDialog(
          onDismissRequest = { pendingImportJson = null },
          title = { Text("استيراد نسخة احتياطية") },
          text = {
            Text("هل ترغب في دمج المهام المستوردة مع مهامك الحالية أم استبدال القائمة الحالية؟")
          },
          confirmButton = {
            TextButton(
              onClick = {
                viewModel.importJson(importJson, replaceExisting = false)
                pendingImportJson = null
              }
            ) {
              Text("دمج مع الحالية")
            }
          },
          dismissButton = {
            Row {
              TextButton(onClick = { pendingImportJson = null }) { Text("إلغاء") }
              TextButton(
                onClick = {
                  viewModel.importJson(importJson, replaceExisting = true)
                  pendingImportJson = null
                }
              ) {
                Text("استبدال الكل")
              }
            }
          },
        )
      }
    }
  }
}

private fun destinationIcon(dest: AppDestination, selected: Boolean) =
  when (dest) {
    AppDestination.TODAY -> if (selected) Icons.Filled.Today else Icons.Outlined.Today
    AppDestination.ROUTINE -> if (selected) Icons.Filled.Repeat else Icons.Outlined.Repeat
    AppDestination.SUMMARY -> if (selected) Icons.Filled.Assessment else Icons.Outlined.Assessment
  }
