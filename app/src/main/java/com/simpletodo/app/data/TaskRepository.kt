package com.simpletodo.app.data

import android.content.Context
import com.simpletodo.app.notifications.NotificationHelper
import com.simpletodo.app.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class TaskRepository private constructor(private val appContext: Context) {

    private val dbHelper = TaskDatabaseHelper(appContext)
    private val _tasks = MutableStateFlow(dbHelper.getAllTasks())
    val tasks: StateFlow<List<TaskItem>> = _tasks.asStateFlow()

    suspend fun reload() = withContext(Dispatchers.IO) {
        _tasks.value = dbHelper.getAllTasks()
    }

    suspend fun getTaskById(taskId: Long): TaskItem? = withContext(Dispatchers.IO) {
        dbHelper.getTaskById(taskId)
    }

    suspend fun addTask(
        title: String,
        notes: String,
        priority: TaskPriority,
        reminderAtMillis: Long?
    ): TaskItem = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val inserted = dbHelper.insertTask(
            TaskItem(
                title = title.trim(),
                notes = notes.trim(),
                isCompleted = false,
                priority = priority,
                createdAtMillis = now,
                completedAtMillis = null,
                reminderAtMillis = reminderAtMillis
            )
        )
        ReminderScheduler.scheduleReminder(appContext, inserted)
        _tasks.value = dbHelper.getAllTasks()
        inserted
    }

    suspend fun updateTask(
        existing: TaskItem,
        title: String,
        notes: String,
        priority: TaskPriority,
        reminderAtMillis: Long?
    ): TaskItem = withContext(Dispatchers.IO) {
        val updated = existing.copy(
            title = title.trim(),
            notes = notes.trim(),
            priority = priority,
            reminderAtMillis = reminderAtMillis
        )
        dbHelper.updateTask(updated)
        if (updated.isCompleted || updated.reminderAtMillis == null) {
            ReminderScheduler.cancelReminder(appContext, updated.id)
            NotificationHelper.cancelNotification(appContext, updated.id)
        } else {
            ReminderScheduler.scheduleReminder(appContext, updated)
        }
        _tasks.value = dbHelper.getAllTasks()
        updated
    }

    suspend fun toggleTaskCompletion(taskId: Long): TaskItem? = withContext(Dispatchers.IO) {
        val existing = dbHelper.getTaskById(taskId) ?: return@withContext null
        val updated = TaskLogic.toggleCompletion(existing, System.currentTimeMillis())
        dbHelper.updateTask(updated)
        if (updated.isCompleted) {
            ReminderScheduler.cancelReminder(appContext, updated.id)
            NotificationHelper.cancelNotification(appContext, updated.id)
        } else {
            ReminderScheduler.scheduleReminder(appContext, updated)
        }
        _tasks.value = dbHelper.getAllTasks()
        updated
    }

    suspend fun deleteTask(taskId: Long) = withContext(Dispatchers.IO) {
        ReminderScheduler.cancelReminder(appContext, taskId)
        NotificationHelper.cancelNotification(appContext, taskId)
        dbHelper.deleteTask(taskId)
        _tasks.value = dbHelper.getAllTasks()
    }

    suspend fun clearCompletedTasks() = withContext(Dispatchers.IO) {
        val removedIds = dbHelper.deleteCompletedTasks()
        removedIds.forEach { taskId ->
            ReminderScheduler.cancelReminder(appContext, taskId)
            NotificationHelper.cancelNotification(appContext, taskId)
        }
        _tasks.value = dbHelper.getAllTasks()
    }

    suspend fun rescheduleAllReminders() = withContext(Dispatchers.IO) {
        val currentTasks = dbHelper.getAllTasks()
        ReminderScheduler.rescheduleAllActiveReminders(appContext, currentTasks)
    }

    companion object {
        @Volatile
        private var instance: TaskRepository? = null

        fun getInstance(context: Context): TaskRepository {
            return instance ?: synchronized(this) {
                instance ?: TaskRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
