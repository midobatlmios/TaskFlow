package com.dwfsd.taskflow.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;


/**
 * Data Access Object for Task entities.
 * Handles all CRUD operations on the tasks table.
 * No UI or Android View references allowed in this layer.
 */
public class TaskDAO {

    private DatabaseHelper dbHelper;

    // ── Constructor ────────────────────────────────────────────────────────
    public TaskDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }


    /**
     * Inserts a new task into the database.
     * @param task The Task object to insert.
     * @return The row ID of the newly inserted task, or -1 on failure.
     */
    // ── INSERT ─────────────────────────────────────────────────────────────
    public long insert(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put(DatabaseHelper.COL_TITLE,     task.getTitle());
            cv.put(DatabaseHelper.COL_DESC,       task.getDescription());
            cv.put(DatabaseHelper.COL_DUE_DATE,   task.getDueDate());
            cv.put(DatabaseHelper.COL_COMPLETED,  task.isCompleted() ? 1 : 0);
            cv.put(DatabaseHelper.COL_USER_FK,    task.getUserId());
            return db.insert(DatabaseHelper.TABLE_TASKS, null, cv);
        } finally {
            db.close();
        }
    }

    // ── UPDATE ─────────────────────────────────────────────────────────────
    /**
     * Updates an existing task in the database.
     * @param task The Task object with updated values.
     * @return Number of rows affected (1 if successful, 0 otherwise).
     */
    public int update(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put(DatabaseHelper.COL_TITLE,     task.getTitle());
            cv.put(DatabaseHelper.COL_DESC,       task.getDescription());
            cv.put(DatabaseHelper.COL_DUE_DATE,   task.getDueDate());
            cv.put(DatabaseHelper.COL_COMPLETED,  task.isCompleted() ? 1 : 0);
            cv.put(DatabaseHelper.COL_USER_FK,    task.getUserId());
            return db.update(
                    DatabaseHelper.TABLE_TASKS,
                    cv,
                    DatabaseHelper.COL_TASK_ID + "=?",
                    new String[]{String.valueOf(task.getId())}
            );
        } finally {
            db.close();
        }
    }

    // ── DELETE ─────────────────────────────────────────────────────────────
    /**
     * Deletes a task by its ID.
     * @param taskId The ID of the task to delete.
     * @return Number of rows affected (1 if successful, 0 otherwise).
     */
    public int delete(int taskId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            return db.delete(
                    DatabaseHelper.TABLE_TASKS,
                    DatabaseHelper.COL_TASK_ID + "=?",
                    new String[]{String.valueOf(taskId)}
            );
        } finally {
            db.close();
        }
    }

    // ── FIND BY ID ─────────────────────────────────────────────────────────
    /**
     * Finds a task by its ID.
     * @param taskId The ID of the task to retrieve.
     * @return The matching Task object, or null if not found.
     */
    public Task findById(int taskId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_TASKS,
                    null,
                    DatabaseHelper.COL_TASK_ID + "=?",
                    new String[]{String.valueOf(taskId)},
                    null, null, null
            );
            if (cursor.moveToFirst()) {
                return cursorToTask(cursor);
            }
            return null;
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
    }

    // ── FIND ALL BY USER ───────────────────────────────────────────────────
    /**
     * Retrieves all tasks belonging to a specific user.
     * @param userId The ID of the user.
     * @return A list of Task objects ordered by newest first.
     */
    public List<Task> findAllByUser(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        List<Task> tasks = new ArrayList<>();
        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_TASKS,
                    null,
                    DatabaseHelper.COL_USER_FK + "=?",
                    new String[]{String.valueOf(userId)},
                    null, null,
                    DatabaseHelper.COL_TASK_ID + " DESC"
            );
            while (cursor.moveToNext()) {
                tasks.add(cursorToTask(cursor));
            }
            return tasks;
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
    }

    // ── SET COMPLETED ──────────────────────────────────────────────────────
    /**
     * Updates the completed status of a task.
     * @param taskId    The ID of the task to update.
     * @param completed The new completed status.
     * @return Number of rows affected (1 if successful, 0 otherwise).
     */
    public int setCompleted(int taskId, boolean completed) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put(DatabaseHelper.COL_COMPLETED, completed ? 1 : 0);
            return db.update(
                    DatabaseHelper.TABLE_TASKS,
                    cv,
                    DatabaseHelper.COL_TASK_ID + "=?",
                    new String[]{String.valueOf(taskId)}
            );
        } finally {
            db.close();
        }
    }

    // ── HELPER: Cursor → Task ──────────────────────────────────────────────
    private Task cursorToTask(Cursor cursor) {
        Task task = new Task();
        task.setId(cursor.getInt(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ID)));
        task.setTitle(cursor.getString(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE)));
        task.setDescription(cursor.getString(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESC)));
        task.setDueDate(cursor.getString(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DUE_DATE)));
        task.setCompleted(cursor.getInt(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COMPLETED)) == 1);
        task.setUserId(cursor.getInt(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_FK)));
        return task;
    }
}
