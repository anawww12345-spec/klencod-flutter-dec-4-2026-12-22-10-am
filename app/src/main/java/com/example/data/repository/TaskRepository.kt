package com.example.data.repository

import com.example.data.local.BackupManager
import com.example.data.local.PreferencesRepository
import com.example.data.local.TaskDao
import com.example.data.model.DailyTask
import com.example.data.model.DateHelpers
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow

class TaskRepository(
  private val taskDao: TaskDao,
  private val preferencesRepository: PreferencesRepository,
  private val backupManager: BackupManager = BackupManager(),
) {
  val tasksFlow: Flow<List<DailyTask>> = taskDao.observeAllTasks()
  val themeModeFlow: Flow<ThemeMode> = preferencesRepository.themeModeFlow

  suspend fun setThemeMode(mode: ThemeMode) {
    preferencesRepository.setThemeMode(mode)
  }

  suspend fun checkAndPerformDailyRollover(todayDate: String = DateHelpers.todayIso()): Boolean {
    val lastDate = preferencesRepository.getLastActiveDate()
    if (lastDate == null) {
      preferencesRepository.setLastActiveDate(todayDate)
      return false
    }
    if (lastDate >= todayDate) return false

    val allTasks = taskDao.getAllTasksSnapshot()
    val updatedRoutines =
      allTasks
        .filter { it.isDailyRoutine }
        .map { task ->
          val nextStreak = if (task.isCompleted) task.routineStreak + 1 else 0
          task.copy(
            isCompleted = false,
            completedAt = null,
            scheduledDate = todayDate,
            routineStreak = nextStreak,
          )
        }
    if (updatedRoutines.isNotEmpty()) {
      taskDao.updateTasks(updatedRoutines)
    }
    preferencesRepository.setLastActiveDate(todayDate)
    return updatedRoutines.isNotEmpty()
  }

  suspend fun resetRoutinesForNewDay(todayDate: String = DateHelpers.todayIso()): Int {
    val allTasks = taskDao.getAllTasksSnapshot()
    val routines =
      allTasks
        .filter { it.isDailyRoutine }
        .map { task ->
          val nextStreak = if (task.isCompleted) task.routineStreak + 1 else task.routineStreak
          task.copy(
            isCompleted = false,
            completedAt = null,
            scheduledDate = todayDate,
            routineStreak = nextStreak,
          )
        }
    if (routines.isNotEmpty()) {
      taskDao.updateTasks(routines)
    }
    preferencesRepository.setLastActiveDate(todayDate)
    return routines.size
  }

  suspend fun addTask(
    title: String,
    timeSlot: String,
    priority: TaskPriority,
    category: TaskCategory,
    isDailyRoutine: Boolean,
    scheduledDate: String = DateHelpers.todayIso(),
  ) {
    val nextOrder = (taskDao.getMaxSortOrder() ?: -1) + 1
    taskDao.insertTask(
      DailyTask(
        title = title.trim(),
        timeSlot = timeSlot.trim(),
        priority = priority,
        category = category,
        isDailyRoutine = isDailyRoutine,
        sortOrder = nextOrder,
        scheduledDate = scheduledDate,
      )
    )
  }

  suspend fun updateTask(task: DailyTask) {
    taskDao.updateTask(task)
  }

  suspend fun toggleTaskCompletion(task: DailyTask) {
    val nowCompleted = !task.isCompleted
    taskDao.updateTask(
      task.copy(
        isCompleted = nowCompleted,
        completedAt = if (nowCompleted) System.currentTimeMillis() else null,
      )
    )
  }

  suspend fun deleteTask(id: Long) {
    taskDao.deleteTaskById(id)
  }

  suspend fun restoreTask(task: DailyTask) {
    taskDao.insertTask(task)
  }

  suspend fun swapTaskOrder(first: DailyTask, second: DailyTask) {
    val firstOrder = first.sortOrder
    val secondOrder = second.sortOrder
    if (firstOrder == secondOrder) {
      val snapshot = taskDao.getAllTasksSnapshot().toMutableList()
      val i1 = snapshot.indexOfFirst { it.id == first.id }
      val i2 = snapshot.indexOfFirst { it.id == second.id }
      if (i1 >= 0 && i2 >= 0) {
        val temp = snapshot[i1]
        snapshot[i1] = snapshot[i2]
        snapshot[i2] = temp
        taskDao.updateTasks(snapshot.mapIndexed { idx, item -> item.copy(sortOrder = idx) })
      }
    } else {
      taskDao.updateTasks(
        listOf(
          first.copy(sortOrder = secondOrder),
          second.copy(sortOrder = firstOrder),
        )
      )
    }
  }

  suspend fun sortAllByPriority() {
    val snapshot = taskDao.getAllTasksSnapshot()
    val sorted =
      snapshot
        .sortedWith(
          compareBy<DailyTask> { it.isCompleted }
            .thenByDescending { it.priority.weight }
            .thenBy { it.sortOrder }
        )
        .mapIndexed { idx, item -> item.copy(sortOrder = idx) }
    if (sorted.isNotEmpty()) {
      taskDao.updateTasks(sorted)
    }
  }

  suspend fun carryOverRemainingToTomorrow(
    todayDate: String = DateHelpers.todayIso(),
    tomorrowDate: String = DateHelpers.tomorrowIso(),
  ): Int {
    val allTasks = taskDao.getAllTasksSnapshot()
    val toCarryOver =
      allTasks
        .filter { !it.isCompleted && !it.isDailyRoutine && it.scheduledDate <= todayDate }
        .map { it.copy(scheduledDate = tomorrowDate) }
    if (toCarryOver.isNotEmpty()) {
      taskDao.updateTasks(toCarryOver)
    }
    return toCarryOver.size
  }

  suspend fun bringTaskToToday(task: DailyTask, todayDate: String = DateHelpers.todayIso()) {
    taskDao.updateTask(task.copy(scheduledDate = todayDate))
  }

  suspend fun exportBackupJson(): String {
    val tasks = taskDao.getAllTasksSnapshot()
    val themeMode = preferencesRepository.getThemeModeSnapshot()
    return backupManager.serialize(tasks, themeMode)
  }

  suspend fun importBackupJson(json: String, replaceExisting: Boolean): Int {
    val payload = backupManager.deserialize(json)
    val importedTheme =
      runCatching { ThemeMode.valueOf(payload.themeMode) }.getOrNull()
    if (importedTheme != null) {
      preferencesRepository.setThemeMode(importedTheme)
    }

    val startOrder = if (replaceExisting) 0 else ((taskDao.getMaxSortOrder() ?: -1) + 1)
    if (replaceExisting) {
      taskDao.deleteAllTasks()
    }
    val entities =
      payload.tasks.mapIndexed { index, dto ->
        backupManager.toEntity(dto, fallbackOrder = startOrder + index)
      }
    if (entities.isNotEmpty()) {
      taskDao.insertTasks(entities)
    }
    return entities.size
  }
}
