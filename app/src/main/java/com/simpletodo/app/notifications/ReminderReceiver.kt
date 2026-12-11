package com.simpletodo.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.simpletodo.app.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
        if (taskId <= 0L) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = TaskRepository.getInstance(appContext)
                val task = repo.getTaskById(taskId)
                if (task != null && !task.isCompleted && task.reminderAtMillis != null) {
                    NotificationHelper.showTaskReminderNotification(appContext, task)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
