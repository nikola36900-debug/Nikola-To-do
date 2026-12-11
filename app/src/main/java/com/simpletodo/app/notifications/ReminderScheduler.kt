package com.simpletodo.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.simpletodo.app.data.TaskItem

object ReminderScheduler {

    fun scheduleReminder(context: Context, task: TaskItem) {
        cancelReminder(context, task.id)

        val reminderAt = task.reminderAtMillis ?: return
        if (task.isCompleted || reminderAt <= System.currentTimeMillis()) {
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildAlarmPendingIntent(context, task.id)

        if (NotificationHelper.canScheduleExactAlarms(context)) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    reminderAt,
                    pendingIntent
                )
                return
            } catch (_: SecurityException) {
                // Fall back to inexact idle-allowed alarm if exact alarm permission was revoked.
            }
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            reminderAt,
            pendingIntent
        )
    }

    fun cancelReminder(context: Context, taskId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(NotificationHelper.EXTRA_TASK_ID, taskId)
        }
        val existing = PendingIntent.getBroadcast(
            context,
            alarmRequestCode(taskId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }

    fun rescheduleAllActiveReminders(context: Context, tasks: List<TaskItem>) {
        val now = System.currentTimeMillis()
        tasks.forEach { task ->
            val reminderAt = task.reminderAtMillis
            if (!task.isCompleted && reminderAt != null && reminderAt > now) {
                scheduleReminder(context, task)
            }
        }
    }

    private fun buildAlarmPendingIntent(context: Context, taskId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(NotificationHelper.EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmRequestCode(taskId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun alarmRequestCode(taskId: Long): Int = (taskId and 0x0FFFFFFFL).toInt()
}
