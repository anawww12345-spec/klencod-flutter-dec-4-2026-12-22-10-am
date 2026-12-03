package com.example.data.local

import com.example.data.model.DailyTask
import com.example.data.model.DateHelpers
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.data.model.ThemeMode
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class BackupTaskDto(
  val title: String,
  val timeSlot: String = "",
  val priority: String = TaskPriority.MEDIUM.name,
  val category: String = TaskCategory.PERSONAL.name,
  val isCompleted: Boolean = false,
  val isDailyRoutine: Boolean = false,
  val sortOrder: Int = 0,
  val scheduledDate: String = DateHelpers.todayIso(),
  val routineStreak: Int = 0,
  val completedAt: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class BackupPayload(
  val version: Int = 1,
  val exportedAt: String,
  val themeMode: String = ThemeMode.SYSTEM.name,
  val tasks: List<BackupTaskDto>,
)

class BackupManager {
  private val moshi: Moshi = Moshi.Builder().build()
  private val adapter = moshi.adapter(BackupPayload::class.java).indent("  ")

  fun serialize(tasks: List<DailyTask>, themeMode: ThemeMode): String {
    val payload =
      BackupPayload(
        version = 1,
        exportedAt = DateHelpers.formattedTimestamp(),
        themeMode = themeMode.name,
        tasks =
          tasks.map { task ->
            BackupTaskDto(
              title = task.title,
              timeSlot = task.timeSlot,
              priority = task.priority.name,
              category = task.category.name,
              isCompleted = task.isCompleted,
              isDailyRoutine = task.isDailyRoutine,
              sortOrder = task.sortOrder,
              scheduledDate = task.scheduledDate,
              routineStreak = task.routineStreak,
              completedAt = task.completedAt,
              createdAt = task.createdAt,
            )
          },
      )
    return adapter.toJson(payload)
  }

  fun deserialize(json: String): BackupPayload {
    val parsed = adapter.fromJson(json) ?: throw IllegalArgumentException("ملف JSON غير صالح")
    return parsed
  }

  fun toEntity(dto: BackupTaskDto, fallbackOrder: Int): DailyTask {
    val priority = runCatching { TaskPriority.valueOf(dto.priority) }.getOrDefault(TaskPriority.MEDIUM)
    val category = runCatching { TaskCategory.valueOf(dto.category) }.getOrDefault(TaskCategory.PERSONAL)
    return DailyTask(
      title = dto.title.trim().ifEmpty { "مهمة مستوردة" },
      timeSlot = dto.timeSlot.trim(),
      priority = priority,
      category = category,
      isCompleted = dto.isCompleted,
      isDailyRoutine = dto.isDailyRoutine,
      sortOrder = if (dto.sortOrder >= 0) dto.sortOrder else fallbackOrder,
      scheduledDate = dto.scheduledDate.ifBlank { DateHelpers.todayIso() },
      routineStreak = dto.routineStreak.coerceAtLeast(0),
      completedAt = dto.completedAt,
      createdAt = dto.createdAt,
    )
  }
}
