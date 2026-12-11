package com.simpletodo.app.data

import java.util.Calendar

data class TaskStats(
    val totalCount: Int,
    val activeCount: Int,
    val completedCount: Int,
    val overdueCount: Int,
    val dueTodayCount: Int,
    val highPriorityActiveCount: Int,
    val completionRatio: Float
)

object TaskLogic {

    fun toggleCompletion(task: TaskItem, nowMillis: Long): TaskItem {
        return if (task.isCompleted) {
            task.copy(
                isCompleted = false,
                completedAtMillis = null
            )
        } else {
            task.copy(
                isCompleted = true,
                completedAtMillis = nowMillis
            )
        }
    }

    fun filterAndSort(
        tasks: List<TaskItem>,
        tab: TaskTab,
        query: String,
        sortOption: TaskSortOption
    ): List<TaskItem> {
        val trimmedQuery = query.trim().lowercase()

        val filtered = tasks.filter { task ->
            val matchesTab = when (tab) {
                TaskTab.ACTIVE -> !task.isCompleted
                TaskTab.COMPLETED -> task.isCompleted
            }
            val matchesQuery = if (trimmedQuery.isEmpty()) {
                true
            } else {
                task.title.lowercase().contains(trimmedQuery) ||
                    task.notes.lowercase().contains(trimmedQuery) ||
                    task.priority.label.lowercase().contains(trimmedQuery)
            }
            matchesTab && matchesQuery
        }

        return when (sortOption) {
            TaskSortOption.DUE_DATE -> filtered.sortedWith(
                compareBy<TaskItem>(
                    { it.reminderAtMillis == null },
                    { it.reminderAtMillis ?: Long.MAX_VALUE },
                    { it.priority.rank },
                    { -it.createdAtMillis },
                    { -it.id }
                )
            )

            TaskSortOption.CREATION_TIME -> filtered.sortedWith(
                compareByDescending<TaskItem> { it.createdAtMillis }
                    .thenByDescending { it.id }
            )
        }
    }

    fun countOverdue(tasks: List<TaskItem>, nowMillis: Long): Int {
        return tasks.count { it.isOverdue(nowMillis) }
    }

    fun computeStats(tasks: List<TaskItem>, nowMillis: Long): TaskStats {
        val total = tasks.size
        val active = tasks.filter { !it.isCompleted }
        val completedCount = total - active.size
        val overdueCount = active.count { it.isOverdue(nowMillis) }
        val highPriorityCount = active.count { it.priority == TaskPriority.HIGH }

        val calNow = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowYear = calNow.get(Calendar.YEAR)
        val nowDay = calNow.get(Calendar.DAY_OF_YEAR)
        val dueTodayCount = active.count { task ->
            val r = task.reminderAtMillis ?: return@count false
            val calR = Calendar.getInstance().apply { timeInMillis = r }
            calR.get(Calendar.YEAR) == nowYear && calR.get(Calendar.DAY_OF_YEAR) == nowDay
        }

        val ratio = if (total == 0) 0f else completedCount.toFloat() / total.toFloat()

        return TaskStats(
            totalCount = total,
            activeCount = active.size,
            completedCount = completedCount,
            overdueCount = overdueCount,
            dueTodayCount = dueTodayCount,
            highPriorityActiveCount = highPriorityCount,
            completionRatio = ratio.coerceIn(0f, 1f)
        )
    }
}
