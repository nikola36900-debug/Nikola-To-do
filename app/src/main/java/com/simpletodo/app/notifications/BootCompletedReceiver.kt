package com.simpletodo.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.simpletodo.app.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TaskRepository.getInstance(appContext).rescheduleAllReminders()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
