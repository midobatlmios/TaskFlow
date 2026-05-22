package com.dwfsd.taskflow.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // ── Database info ──────────────────────────────────────────────────────
    private static final String DB_NAME    = "taskflow.db";
    private static final int    DB_VERSION = 1;

    // ── Table: users ───────────────────────────────────────────────────────
    public static final String TABLE_USERS    = "users";
    public static final String COL_USER_ID    = "id";
    public static final String COL_USERNAME   = "username";
    public static final String COL_PASSWORD   = "password";

    // ── Table: tasks ───────────────────────────────────────────────────────
    public static final String TABLE_TASKS    = "tasks";
    public static final String COL_TASK_ID    = "id";
    public static final String COL_TITLE      = "title";
    public static final String COL_DESC       = "description";
    public static final String COL_DUE_DATE   = "due_date";
    public static final String COL_COMPLETED  = "completed";
    public static final String COL_USER_FK    = "user_id";

    // ── Constructor ────────────────────────────────────────────────────────
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ── onCreate ───────────────────────────────────────────────────────────
    @Override
    public void onCreate(SQLiteDatabase db) {

        // Create users table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID  + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL)");

        // Create tasks table
        db.execSQL("CREATE TABLE " + TABLE_TASKS + " (" +
                COL_TASK_ID   + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE     + " TEXT NOT NULL, " +
                COL_DESC      + " TEXT, " +
                COL_DUE_DATE  + " TEXT, " +
                COL_COMPLETED + " INTEGER DEFAULT 0, " +
                COL_USER_FK   + " INTEGER, " +
                "FOREIGN KEY(" + COL_USER_FK + ") REFERENCES " +
                TABLE_USERS + "(" + COL_USER_ID + "))");

        // Insert test accounts
        insertTestUser(db, "admin", "admin123");
        insertTestUser(db, "user",  "user123");
    }

    // ── onUpgrade ──────────────────────────────────────────────────────────
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ── Helper ─────────────────────────────────────────────────────────────
    private void insertTestUser(SQLiteDatabase db, String username, String password) {
        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME, username);
        cv.put(COL_PASSWORD, password);
        db.insert(TABLE_USERS, null, cv);
    }
}