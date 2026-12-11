package com.simpletodo.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskLogicTest {

    @Test
    fun toggleCompletion_setsTimestamp_clearsOnIncomplete_andSavesNewTimestampOnRecomplete() {
        val initial = TaskItem(
            id = 1L,
            title = "Pay rent",
            createdAtMillis = 1_000L
        )

        val completedFirst = TaskLogic.toggleCompletion(initial, nowMillis = 5_000L)
        assertTrue(completedFirst.isCompleted)
        assertEquals(5_000L, completedFirst.completedAtMillis)

        val markedIncomplete = TaskLogic.toggleCompletion(completedFirst, nowMillis = 7_000L)
        assertFalse(markedIncomplete.isCompleted)
        assertNull(markedIncomplete.completedAtMillis)

        val completedSecond = TaskLogic.toggleCompletion(markedIncomplete, nowMillis = 9_500L)
        assertTrue(completedSecond.isCompleted)
        assertNotNull(completedSecond.completedAtMillis)
        assertEquals(9_500L, completedSecond.completedAtMillis)
    }

    @Test
    fun isOverdue_trueOnlyForIncompleteTasksWithPastReminder() {
        val now = 10_000L
        val overdueActive = TaskItem(id = 1, title = "Late", createdAtMillis = 1_000L, reminderAtMillis = 9_000L)
        val upcomingActive = TaskItem(id = 2, title = "Soon", createdAtMillis = 1_000L, reminderAtMillis = 12_000L)
        val noReminder = TaskItem(id = 3, title = "Anytime", createdAtMillis = 1_000L, reminderAtMillis = null)
        val completedPast = TaskItem(
            id = 4,
            title = "Done",
            isCompleted = true,
            createdAtMillis = 1_000L,
            completedAtMillis = 9_500L,
            reminderAtMillis = 9_000L
        )

        assertTrue(overdueActive.isOverdue(now))
        assertFalse(upcomingActive.isOverdue(now))
        assertFalse(noReminder.isOverdue(now))
        assertFalse(completedPast.isOverdue(now))
        assertEquals(1, TaskLogic.countOverdue(listOf(overdueActive, upcomingActive, noReminder, completedPast), now))
    }

    @Test
    fun filterAndSort_separatesTabs_filtersSearch_andSortsByDueDateAndCreationTime() {
        val tasks = listOf(
            TaskItem(id = 1, title = "No due date", notes = "buy milk", createdAtMillis = 300L, reminderAtMillis = null),
            TaskItem(id = 2, title = "Later task", notes = "", createdAtMillis = 200L, reminderAtMillis = 5_000L),
            TaskItem(id = 3, title = "Overdue task", notes = "urgent", priority = TaskPriority.HIGH, createdAtMillis = 100L, reminderAtMillis = 1_000L),
            TaskItem(id = 4, title = "Finished", notes = "milk", isCompleted = true, createdAtMillis = 400L, completedAtMillis = 800L)
        )

        val activeByDueDate = TaskLogic.filterAndSort(tasks, TaskTab.ACTIVE, "", TaskSortOption.DUE_DATE)
        assertEquals(listOf(3L, 2L, 1L), activeByDueDate.map { it.id })

        val activeByCreated = TaskLogic.filterAndSort(tasks, TaskTab.ACTIVE, "", TaskSortOption.CREATION_TIME)
        assertEquals(listOf(1L, 2L, 3L), activeByCreated.map { it.id })

        val completedOnly = TaskLogic.filterAndSort(tasks, TaskTab.COMPLETED, "", TaskSortOption.CREATION_TIME)
        assertEquals(listOf(4L), completedOnly.map { it.id })

        val searchMilkActive = TaskLogic.filterAndSort(tasks, TaskTab.ACTIVE, "MILK", TaskSortOption.DUE_DATE)
        assertEquals(listOf(1L), searchMilkActive.map { it.id })

        val stats = TaskLogic.computeStats(tasks, nowMillis = 2_000L)
        assertEquals(4, stats.totalCount)
        assertEquals(3, stats.activeCount)
        assertEquals(1, stats.completedCount)
        assertEquals(1, stats.overdueCount)
        assertEquals(1, stats.highPriorityActiveCount)
        assertEquals(0.25f, stats.completionRatio, 0.001f)
    }
}
