package com.simpletodo.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.simpletodo.app.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_MARK_DONE) return
        val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
        if (taskId <= 0L) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = TaskRepository.getInstance(appContext)
                repo.toggleTaskCompletion(taskId)
                NotificationHelper.cancelNotification(appContext, taskId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_DONE = "com.psarkar.nikolatodo.ACTION_MARK_DONE"
    }
}
