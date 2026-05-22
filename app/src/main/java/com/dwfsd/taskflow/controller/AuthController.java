package com.dwfsd.taskflow.controller;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.dwfsd.taskflow.model.DatabaseHelper;
import com.dwfsd.taskflow.model.User;

public class AuthController {

    private DatabaseHelper dbHelper;

    // ── Constructor ────────────────────────────────────────────────────────
    public AuthController(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // ── LOGIN ──────────────────────────────────────────────────────────────
    /**
     * Checks credentials against the database.
     * Returns the matching User object if valid, null otherwise.
     * No SQL leaks to the View layer.
     */
    public User login(String username, String password) {
        SQLiteDatabase db     = dbHelper.getReadableDatabase();
        Cursor         cursor = null;

        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_USERS,
                    null,
                    DatabaseHelper.COL_USERNAME + "=? AND " +
                            DatabaseHelper.COL_PASSWORD + "=?",
                    new String[]{username, password},
                    null, null, null
            );

            if (cursor.moveToFirst()) {
                User user = new User();
                user.setId(cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)));
                user.setUsername(cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USERNAME)));
                user.setPassword(cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PASSWORD)));
                return user;
            }
            return null;

        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
    }
}