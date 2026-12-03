package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Update
import com.example.data.model.DailyTask
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import kotlinx.coroutines.flow.Flow

class TaskConverters {
  @TypeConverter
  fun fromPriority(priority: TaskPriority): String = priority.name

  @TypeConverter
  fun toPriority(value: String): TaskPriority =
    runCatching { TaskPriority.valueOf(value) }.getOrDefault(TaskPriority.MEDIUM)

  @TypeConverter
  fun fromCategory(category: TaskCategory): String = category.name

  @TypeConverter
  fun toCategory(value: String): TaskCategory =
    runCatching { TaskCategory.valueOf(value) }.getOrDefault(TaskCategory.PERSONAL)
}

@Dao
interface TaskDao {
  @Query("SELECT * FROM daily_tasks ORDER BY sortOrder ASC, createdAt ASC")
  fun observeAllTasks(): Flow<List<DailyTask>>

  @Query("SELECT * FROM daily_tasks ORDER BY sortOrder ASC, createdAt ASC")
  suspend fun getAllTasksSnapshot(): List<DailyTask>

  @Query("SELECT MAX(sortOrder) FROM daily_tasks")
  suspend fun getMaxSortOrder(): Int?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTask(task: DailyTask): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTasks(tasks: List<DailyTask>)

  @Update
  suspend fun updateTask(task: DailyTask)

  @Update
  suspend fun updateTasks(tasks: List<DailyTask>)

  @Query("DELETE FROM daily_tasks WHERE id = :id")
  suspend fun deleteTaskById(id: Long)

  @Query("DELETE FROM daily_tasks")
  suspend fun deleteAllTasks()
}

@Database(entities = [DailyTask::class], version = 1, exportSchema = false)
@TypeConverters(TaskConverters::class)
abstract class AppDatabase : RoomDatabase() {
  abstract fun taskDao(): TaskDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase =
      INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "yawmi_tasks.db",
              )
              .build()
              .also { INSTANCE = it }
        }
  }
}
