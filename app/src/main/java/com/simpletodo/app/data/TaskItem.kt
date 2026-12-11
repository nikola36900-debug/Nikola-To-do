package com.simpletodo.app.data

enum class TaskPriority(val label: String, val rank: Int) {
    HIGH("High", 0),
    NORMAL("Normal", 1),
    LOW("Low", 2)
}

data class TaskItem(
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val priority: TaskPriority = TaskPriority.NORMAL,
    val createdAtMillis: Long,
    val completedAtMillis: Long? = null,
    val reminderAtMillis: Long? = null
) {
    fun isOverdue(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val reminder = reminderAtMillis ?: return false
        return !isCompleted && reminder < nowMillis
    }
}

enum class TaskTab {
    ACTIVE,
    COMPLETED
}

enum class TaskSortOption(val label: String) {
    DUE_DATE("Due date"),
    CREATION_TIME("Creation time")
}
