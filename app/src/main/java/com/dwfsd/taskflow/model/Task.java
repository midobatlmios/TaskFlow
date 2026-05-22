package com.dwfsd.taskflow.model;

public class Task {

    private int     id;
    private String  title;
    private String  description;
    private String  dueDate;      // format "yyyy-MM-dd"
    private boolean completed;
    private int     userId;       // foreign key → User

    // ── Constructors ───────────────────────────────────────────────────────
    public Task() {}

    public Task(String title, String description, String dueDate,
                boolean completed, int userId) {
        this.title       = title;
        this.description = description;
        this.dueDate     = dueDate;
        this.completed   = completed;
        this.userId      = userId;
    }

    public Task(int id, String title, String description, String dueDate,
                boolean completed, int userId) {
        this.id          = id;
        this.title       = title;
        this.description = description;
        this.dueDate     = dueDate;
        this.completed   = completed;
        this.userId      = userId;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────
    public int getId()              { return id; }
    public void setId(int id)       { this.id = id; }

    public String getTitle()                 { return title; }
    public void setTitle(String title)       { this.title = title; }

    public String getDescription()                    { return description; }
    public void setDescription(String description)    { this.description = description; }

    public String getDueDate()                { return dueDate; }
    public void setDueDate(String dueDate)    { this.dueDate = dueDate; }

    public boolean isCompleted()                   { return completed; }
    public void setCompleted(boolean completed)    { this.completed = completed; }

    public int getUserId()                { return userId; }
    public void setUserId(int userId)     { this.userId = userId; }
}