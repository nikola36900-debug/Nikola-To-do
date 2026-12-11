package com.simpletodo.app.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class TaskDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_TASKS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_NOTES TEXT NOT NULL DEFAULT '',
                $COL_IS_COMPLETED INTEGER NOT NULL DEFAULT 0,
                $COL_PRIORITY TEXT NOT NULL DEFAULT 'NORMAL',
                $COL_CREATED_AT INTEGER NOT NULL,
                $COL_COMPLETED_AT INTEGER,
                $COL_REMINDER_AT INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL(
                "ALTER TABLE $TABLE_TASKS ADD COLUMN $COL_PRIORITY TEXT NOT NULL DEFAULT 'NORMAL'"
            )
        }
    }

    @Synchronized
    fun getAllTasks(): List<TaskItem> {
        val db = readableDatabase
        val tasks = mutableListOf<TaskItem>()
        db.query(
            TABLE_TASKS,
            null,
            null,
            null,
            null,
            null,
            "$COL_CREATED_AT DESC, $COL_ID DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                tasks.add(cursor.toTaskItem())
            }
        }
        return tasks
    }

    @Synchronized
    fun getTaskById(taskId: Long): TaskItem? {
        val db = readableDatabase
        db.query(
            TABLE_TASKS,
            null,
            "$COL_ID = ?",
            arrayOf(taskId.toString()),
            null,
            null,
            null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.toTaskItem() else null
        }
    }

    @Synchronized
    fun insertTask(task: TaskItem): TaskItem {
        val db = writableDatabase
        val values = task.toContentValues(includeId = false)
        val newId = db.insertOrThrow(TABLE_TASKS, null, values)
        return task.copy(id = newId)
    }

    @Synchronized
    fun updateTask(task: TaskItem) {
        val db = writableDatabase
        val values = task.toContentValues(includeId = false)
        db.update(
            TABLE_TASKS,
            values,
            "$COL_ID = ?",
            arrayOf(task.id.toString())
        )
    }

    @Synchronized
    fun deleteTask(taskId: Long) {
        val db = writableDatabase
        db.delete(
            TABLE_TASKS,
            "$COL_ID = ?",
            arrayOf(taskId.toString())
        )
    }

    @Synchronized
    fun deleteCompletedTasks(): List<Long> {
        val db = writableDatabase
        val ids = mutableListOf<Long>()
        db.query(
            TABLE_TASKS,
            arrayOf(COL_ID),
            "$COL_IS_COMPLETED = 1",
            null,
            null,
            null,
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                ids.add(cursor.getLong(0))
            }
        }
        db.delete(TABLE_TASKS, "$COL_IS_COMPLETED = 1", null)
        return ids
    }

    private fun TaskItem.toContentValues(includeId: Boolean): ContentValues {
        return ContentValues().apply {
            if (includeId) put(COL_ID, id)
            put(COL_TITLE, title)
            put(COL_NOTES, notes)
            put(COL_IS_COMPLETED, if (isCompleted) 1 else 0)
            put(COL_PRIORITY, priority.name)
            put(COL_CREATED_AT, createdAtMillis)
            if (completedAtMillis != null) {
                put(COL_COMPLETED_AT, completedAtMillis)
            } else {
                putNull(COL_COMPLETED_AT)
            }
            if (reminderAtMillis != null) {
                put(COL_REMINDER_AT, reminderAtMillis)
            } else {
                putNull(COL_REMINDER_AT)
            }
        }
    }

    private fun Cursor.toTaskItem(): TaskItem {
        val completedAtIdx = getColumnIndexOrThrow(COL_COMPLETED_AT)
        val reminderAtIdx = getColumnIndexOrThrow(COL_REMINDER_AT)
        val priorityIdx = getColumnIndex(COL_PRIORITY)
        val priorityName = if (priorityIdx >= 0 && !isNull(priorityIdx)) {
            getString(priorityIdx)
        } else {
            TaskPriority.NORMAL.name
        }
        val parsedPriority = runCatching {
            TaskPriority.valueOf(priorityName)
        }.getOrDefault(TaskPriority.NORMAL)

        return TaskItem(
            id = getLong(getColumnIndexOrThrow(COL_ID)),
            title = getString(getColumnIndexOrThrow(COL_TITLE)),
            notes = getString(getColumnIndexOrThrow(COL_NOTES)),
            isCompleted = getInt(getColumnIndexOrThrow(COL_IS_COMPLETED)) == 1,
            priority = parsedPriority,
            createdAtMillis = getLong(getColumnIndexOrThrow(COL_CREATED_AT)),
            completedAtMillis = if (isNull(completedAtIdx)) null else getLong(completedAtIdx),
            reminderAtMillis = if (isNull(reminderAtIdx)) null else getLong(reminderAtIdx)
        )
    }

    companion object {
        private const val DATABASE_NAME = "simple_todo.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_TASKS = "tasks"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_NOTES = "notes"
        private const val COL_IS_COMPLETED = "is_completed"
        private const val COL_PRIORITY = "priority"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_COMPLETED_AT = "completed_at"
        private const val COL_REMINDER_AT = "reminder_at"
    }
}
