package com.simpletodo.app

import android.app.Application
import com.simpletodo.app.data.AppearanceRepository
import com.simpletodo.app.data.TaskRepository
import com.simpletodo.app.notifications.NotificationHelper

class TodoApplication : Application() {

    lateinit var taskRepository: TaskRepository
        private set

    lateinit var appearanceRepository: AppearanceRepository
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
        taskRepository = TaskRepository.getInstance(this)
        appearanceRepository = AppearanceRepository.getInstance(this)
    }
}
