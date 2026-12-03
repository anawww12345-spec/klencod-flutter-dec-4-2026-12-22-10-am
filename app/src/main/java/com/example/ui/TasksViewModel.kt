package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.model.DailyTask
import com.example.data.model.DateHelpers
import com.example.data.model.StatusFilter
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.data.model.ThemeMode
import com.example.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val title: String) {
  TODAY("اليوم"),
  ROUTINE("الروتين"),
  SUMMARY("الملخص"),
}

sealed interface UiEvent {
  data class Message(val text: String) : UiEvent
  data class TaskDeleted(val task: DailyTask) : UiEvent
}

data class FilterState(
  val status: StatusFilter = StatusFilter.ALL,
  val category: TaskCategory? = null,
  val priority: TaskPriority? = null,
) {
  val hasActiveFilter: Boolean
    get() = status != StatusFilter.ALL || category != null || priority != null
}

data class TasksUiState(
  val isLoading: Boolean = true,
  val todayDate: String = DateHelpers.todayIso(),
  val todayArabicLabel: String = DateHelpers.formattedArabicToday(),
  val todayTasks: List<DailyTask> = emptyList(),
  val filteredTodayTasks: List<DailyTask> = emptyList(),
  val routineTasks: List<DailyTask> = emptyList(),
  val completedTodayTasks: List<DailyTask> = emptyList(),
  val remainingTodayTasks: List<DailyTask> = emptyList(),
  val carriedOverTomorrowTasks: List<DailyTask> = emptyList(),
  val completedCount: Int = 0,
  val totalCount: Int = 0,
  val progressPercent: Int = 0,
  val progressFraction: Float = 0f,
  val motivationalMessage: String = "بداية يوم جديد! خطوة واحدة صغيرة تصنع الفارق ✨",
  val filterState: FilterState = FilterState(),
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

class TasksViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: TaskRepository

  private val filterState = MutableStateFlow(FilterState())
  private val _events = MutableSharedFlow<UiEvent>()
  val events: SharedFlow<UiEvent> = _events.asSharedFlow()

  init {
    val db = AppDatabase.getInstance(application)
    val prefs = PreferencesRepository(application)
    repository = TaskRepository(db.taskDao(), prefs)

    viewModelScope.launch {
      val rolledOver = repository.checkAndPerformDailyRollover()
      if (rolledOver) {
        _events.emit(UiEvent.Message("تم تحديث مهام الروتين اليومي لبداية يوم جديد 🌅"))
      }
    }
  }

  val uiState: StateFlow<TasksUiState> =
    combine(repository.tasksFlow, filterState, repository.themeModeFlow) {
        allTasks,
        filters,
        themeMode ->
        val todayIso = DateHelpers.todayIso()
        val todayTasks =
          allTasks.filter { it.isDailyRoutine || it.scheduledDate <= todayIso }
        val routineTasks = allTasks.filter { it.isDailyRoutine }
        val carriedOverTomorrow =
          allTasks.filter { !it.isDailyRoutine && it.scheduledDate > todayIso }

        val filteredToday =
          todayTasks.filter { task ->
            val statusMatch =
              when (filters.status) {
                StatusFilter.ALL -> true
                StatusFilter.ACTIVE -> !task.isCompleted
                StatusFilter.COMPLETED -> task.isCompleted
              }
            val categoryMatch = filters.category == null || task.category == filters.category
            val priorityMatch = filters.priority == null || task.priority == filters.priority
            statusMatch && categoryMatch && priorityMatch
          }

        val completedToday = todayTasks.filter { it.isCompleted }
        val remainingToday = todayTasks.filter { !it.isCompleted }
        val total = todayTasks.size
        val completed = completedToday.size
        val fraction = if (total == 0) 0f else completed.toFloat() / total.toFloat()
        val percent = if (total == 0) 0 else ((completed * 100f) / total).toInt()

        TasksUiState(
          isLoading = false,
          todayDate = todayIso,
          todayArabicLabel = DateHelpers.formattedArabicToday(),
          todayTasks = todayTasks,
          filteredTodayTasks = filteredToday,
          routineTasks = routineTasks,
          completedTodayTasks = completedToday,
          remainingTodayTasks = remainingToday,
          carriedOverTomorrowTasks = carriedOverTomorrow,
          completedCount = completed,
          totalCount = total,
          progressPercent = percent,
          progressFraction = fraction,
          motivationalMessage = motivationalCopyFor(total, completed, percent),
          filterState = filters,
          themeMode = themeMode,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TasksUiState(),
      )

  fun setStatusFilter(status: StatusFilter) {
    filterState.value = filterState.value.copy(status = status)
  }

  fun setCategoryFilter(category: TaskCategory?) {
    val next = if (filterState.value.category == category) null else category
    filterState.value = filterState.value.copy(category = next)
  }

  fun setPriorityFilter(priority: TaskPriority?) {
    val next = if (filterState.value.priority == priority) null else priority
    filterState.value = filterState.value.copy(priority = next)
  }

  fun clearFilters() {
    filterState.value = FilterState()
  }

  fun cycleThemeMode() {
    val current = uiState.value.themeMode
    val next =
      when (current) {
        ThemeMode.SYSTEM -> ThemeMode.LIGHT
        ThemeMode.LIGHT -> ThemeMode.DARK
        ThemeMode.DARK -> ThemeMode.SYSTEM
      }
    setThemeMode(next)
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun saveTask(
    editingTask: DailyTask?,
    title: String,
    timeSlot: String,
    priority: TaskPriority,
    category: TaskCategory,
    isDailyRoutine: Boolean,
  ) {
    if (title.isBlank()) return
    viewModelScope.launch {
      if (editingTask == null) {
        repository.addTask(
          title = title,
          timeSlot = timeSlot,
          priority = priority,
          category = category,
          isDailyRoutine = isDailyRoutine,
        )
        _events.emit(UiEvent.Message("تمت إضافة المهمة بنجاح"))
      } else {
        repository.updateTask(
          editingTask.copy(
            title = title.trim(),
            timeSlot = timeSlot.trim(),
            priority = priority,
            category = category,
            isDailyRoutine = isDailyRoutine,
          )
        )
        _events.emit(UiEvent.Message("تم حفظ التعديلات"))
      }
    }
  }

  fun toggleCompletion(task: DailyTask) {
    viewModelScope.launch { repository.toggleTaskCompletion(task) }
  }

  fun deleteTask(task: DailyTask) {
    viewModelScope.launch {
      repository.deleteTask(task.id)
      _events.emit(UiEvent.TaskDeleted(task))
    }
  }

  fun restoreDeletedTask(task: DailyTask) {
    viewModelScope.launch { repository.restoreTask(task) }
  }

  fun moveTaskUp(list: List<DailyTask>, index: Int) {
    if (index <= 0 || index >= list.size) return
    viewModelScope.launch { repository.swapTaskOrder(list[index], list[index - 1]) }
  }

  fun moveTaskDown(list: List<DailyTask>, index: Int) {
    if (index < 0 || index >= list.size - 1) return
    viewModelScope.launch { repository.swapTaskOrder(list[index], list[index + 1]) }
  }

  fun sortByPriority() {
    viewModelScope.launch {
      repository.sortAllByPriority()
      _events.emit(UiEvent.Message("تم ترتيب المهام حسب الأولوية"))
    }
  }

  fun carryOverRemainingToTomorrow() {
    viewModelScope.launch {
      val count = repository.carryOverRemainingToTomorrow()
      if (count > 0) {
        _events.emit(UiEvent.Message("تم ترحيل $count مهام متبقية إلى قائمة الغد"))
      } else {
        _events.emit(UiEvent.Message("لا توجد مهام غير متكررة متبقية للترحيل"))
      }
    }
  }

  fun bringTaskToToday(task: DailyTask) {
    viewModelScope.launch {
      repository.bringTaskToToday(task)
      _events.emit(UiEvent.Message("تمت إعادة المهمة إلى قائمة اليوم"))
    }
  }

  fun resetRoutinesForNewDay() {
    viewModelScope.launch {
      val count = repository.resetRoutinesForNewDay()
      if (count > 0) {
        _events.emit(UiEvent.Message("تم تجهيز $count مهام روتين ليوم جديد"))
      } else {
        _events.emit(UiEvent.Message("لا توجد مهام متكررة لإعادة تفعيلها"))
      }
    }
  }

  suspend fun exportJson(): String = repository.exportBackupJson()

  fun importJson(json: String, replaceExisting: Boolean) {
    viewModelScope.launch {
      runCatching { repository.importBackupJson(json, replaceExisting) }
        .onSuccess { count ->
          _events.emit(UiEvent.Message("تم استيراد $count مهمة بنجاح"))
        }
        .onFailure {
          _events.emit(UiEvent.Message("تعذر قراءة ملف النسخة الاحتياطية (JSON غير صالح)"))
        }
    }
  }

  fun emitMessage(text: String) {
    viewModelScope.launch { _events.emit(UiEvent.Message(text)) }
  }

  private fun motivationalCopyFor(total: Int, completed: Int, percent: Int): String =
    when {
      total == 0 -> "يومك صفحة بيضاء! أضف مهامك الأولى لتبدأ يومك بتركيز ✨"
      completed == 0 -> "انطلاقة هادئة! ابدأ بأهم مهمة لتحرك عجلة الإنجاز 🌱"
      percent in 1..39 -> "بداية موفقة! كل مهمة تنجزها تقربك من يوم مثمر 💪"
      percent in 40..79 -> "أداء رائع! تجاوزت منتصف الطريق، استمر بهذا الزخم 🌟"
      percent in 80..99 -> "على بُعد خطوات من الإنجاز الكامل! واصل التركيز 🔥"
      else -> "أحسنت! أتممت جميع مهام اليوم بنجاح وتوازن 🎉"
    }
}
