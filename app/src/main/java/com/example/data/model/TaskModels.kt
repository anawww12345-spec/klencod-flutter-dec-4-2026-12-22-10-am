package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class TaskPriority(val arabicLabel: String, val weight: Int) {
  HIGH("عالية", 3),
  MEDIUM("متوسطة", 2),
  LOW("منخفضة", 1),
}

enum class TaskCategory(val arabicLabel: String) {
  WORK("عمل"),
  STUDY("دراسة"),
  HEALTH("صحة"),
  PERSONAL("شخصي"),
}

enum class StatusFilter(val arabicLabel: String) {
  ALL("الكل"),
  ACTIVE("قيد التنفيذ"),
  COMPLETED("مكتملة"),
}

enum class ThemeMode(val arabicLabel: String) {
  SYSTEM("تلقائي"),
  LIGHT("نهاري"),
  DARK("ليلي"),
}

@Entity(tableName = "daily_tasks")
data class DailyTask(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val timeSlot: String = "",
  val priority: TaskPriority = TaskPriority.MEDIUM,
  val category: TaskCategory = TaskCategory.PERSONAL,
  val isCompleted: Boolean = false,
  val isDailyRoutine: Boolean = false,
  val sortOrder: Int = 0,
  val scheduledDate: String = DateHelpers.todayIso(),
  val routineStreak: Int = 0,
  val completedAt: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

object DateHelpers {
  private val isoFormatter
    get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

  fun todayIso(): String = isoFormatter.format(Calendar.getInstance().time)

  fun tomorrowIso(): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, 1)
    return isoFormatter.format(cal.time)
  }

  fun formattedArabicToday(): String {
    val formatter = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar"))
    return formatter.format(Calendar.getInstance().time)
  }

  fun formattedTimestamp(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    return formatter.format(Calendar.getInstance().time)
  }
}
