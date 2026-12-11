package com.simpletodo.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.simpletodo.app.TodoApplication
import com.simpletodo.app.data.AppThemeMode
import com.simpletodo.app.data.AppearanceSettings
import com.simpletodo.app.data.TaskItem
import com.simpletodo.app.data.TaskLogic
import com.simpletodo.app.data.TaskPriority
import com.simpletodo.app.data.TaskSortOption
import com.simpletodo.app.data.TaskStats
import com.simpletodo.app.data.TaskTab
import com.simpletodo.app.notifications.NotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodoUiState(
    val visibleTasks: List<TaskItem> = emptyList(),
    val selectedTab: TaskTab = TaskTab.ACTIVE,
    val sortOption: TaskSortOption = TaskSortOption.DUE_DATE,
    val searchQuery: String = "",
    val activeCount: Int = 0,
    val completedCount: Int = 0,
    val overdueCount: Int = 0,
    val hasActiveReminders: Boolean = false,
    val nowMillis: Long = System.currentTimeMillis(),
    val areNotificationsEnabled: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val notificationPermissionDeniedByUser: Boolean = false,
    val appearance: AppearanceSettings = AppearanceSettings(),
    val stats: TaskStats = TaskStats(0, 0, 0, 0, 0, 0, 0f),
    val statusMessage: String? = null
)

private data class FilterState(
    val selectedTab: TaskTab = TaskTab.ACTIVE,
    val sortOption: TaskSortOption = TaskSortOption.DUE_DATE,
    val searchQuery: String = "",
    val nowMillis: Long = System.currentTimeMillis()
)

private data class PermissionState(
    val areNotificationsEnabled: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val deniedByUser: Boolean = false
)

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as TodoApplication
    private val repository = app.taskRepository
    private val appearanceRepository = app.appearanceRepository

    private val filterState = MutableStateFlow(FilterState())
    private val permissionState = MutableStateFlow(readCurrentPermissions())
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TodoUiState> = combine(
        repository.tasks,
        filterState,
        permissionState,
        appearanceRepository.settings,
        statusMessage
    ) { allTasks, filter, perms, appearance, message ->
        val visible = TaskLogic.filterAndSort(
            tasks = allTasks,
            tab = filter.selectedTab,
            query = filter.searchQuery,
            sortOption = filter.sortOption
        )
        val stats = TaskLogic.computeStats(allTasks, filter.nowMillis)
        val hasActiveReminders = allTasks.any { !it.isCompleted && it.reminderAtMillis != null }

        TodoUiState(
            visibleTasks = visible,
            selectedTab = filter.selectedTab,
            sortOption = filter.sortOption,
            searchQuery = filter.searchQuery,
            activeCount = stats.activeCount,
            completedCount = stats.completedCount,
            overdueCount = stats.overdueCount,
            hasActiveReminders = hasActiveReminders,
            nowMillis = filter.nowMillis,
            areNotificationsEnabled = perms.areNotificationsEnabled,
            canScheduleExactAlarms = perms.canScheduleExactAlarms,
            notificationPermissionDeniedByUser = perms.deniedByUser,
            appearance = appearance,
            stats = stats,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodoUiState(
            areNotificationsEnabled = permissionState.value.areNotificationsEnabled,
            canScheduleExactAlarms = permissionState.value.canScheduleExactAlarms,
            appearance = appearanceRepository.settings.value
        )
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                filterState.value = filterState.value.copy(nowMillis = System.currentTimeMillis())
            }
        }
    }

    fun selectTab(tab: TaskTab) {
        filterState.value = filterState.value.copy(selectedTab = tab)
    }

    fun setSortOption(option: TaskSortOption) {
        filterState.value = filterState.value.copy(sortOption = option)
    }

    fun setSearchQuery(query: String) {
        filterState.value = filterState.value.copy(searchQuery = query)
    }

    fun addTask(title: String, notes: String, priority: TaskPriority, reminderAtMillis: Long?) {
        viewModelScope.launch {
            repository.addTask(
                title = title,
                notes = notes,
                priority = priority,
                reminderAtMillis = reminderAtMillis
            )
            filterState.value = filterState.value.copy(nowMillis = System.currentTimeMillis())
        }
    }

    fun updateTask(
        existing: TaskItem,
        title: String,
        notes: String,
        priority: TaskPriority,
        reminderAtMillis: Long?
    ) {
        viewModelScope.launch {
            repository.updateTask(
                existing = existing,
                title = title,
                notes = notes,
                priority = priority,
                reminderAtMillis = reminderAtMillis
            )
            filterState.value = filterState.value.copy(nowMillis = System.currentTimeMillis())
        }
    }

    fun toggleTaskCompletion(taskId: Long) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(taskId)
            filterState.value = filterState.value.copy(nowMillis = System.currentTimeMillis())
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            repository.clearCompletedTasks()
            statusMessage.value = "Completed tasks cleared"
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        appearanceRepository.setThemeMode(mode)
    }

    fun setBackgroundDim(dim: Float) {
        appearanceRepository.setBackgroundDim(dim)
    }

    fun setBackgroundFromUri(uri: Uri) {
        viewModelScope.launch {
            val saved = appearanceRepository.saveBackgroundFromUri(uri)
            statusMessage.value = if (saved) {
                "Background photo updated"
            } else {
                "Could not load the selected photo. Please try another image."
            }
        }
    }

    fun clearBackground() {
        viewModelScope.launch {
            appearanceRepository.clearBackground()
            statusMessage.value = "Background reset to default"
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    fun refreshPermissions() {
        viewModelScope.launch {
            repository.reload()
            val refreshed = readCurrentPermissions()
            permissionState.value = refreshed.copy(
                deniedByUser = if (refreshed.areNotificationsEnabled) {
                    false
                } else {
                    permissionState.value.deniedByUser
                }
            )
            filterState.value = filterState.value.copy(nowMillis = System.currentTimeMillis())
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        val current = readCurrentPermissions()
        permissionState.value = current.copy(
            deniedByUser = !granted || !current.areNotificationsEnabled
        )
    }

    private fun readCurrentPermissions(): PermissionState {
        return PermissionState(
            areNotificationsEnabled = NotificationHelper.areNotificationsEnabled(app),
            canScheduleExactAlarms = NotificationHelper.canScheduleExactAlarms(app),
            deniedByUser = false
        )
    }
}
