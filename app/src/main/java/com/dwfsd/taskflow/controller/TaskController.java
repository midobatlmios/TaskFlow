package com.dwfsd.taskflow.controller;

import android.content.Context;

import com.dwfsd.taskflow.model.Task;
import com.dwfsd.taskflow.model.TaskDAO;

import java.util.List;

public class TaskController {

    private TaskDAO taskDAO;

    // ── Constructor ────────────────────────────────────────────────────────
    public TaskController(Context context) {
        taskDAO = new TaskDAO(context);
    }

    // ── Get all tasks for a user ───────────────────────────────────────────
    public List<Task> getTasksForUser(int userId) {
        return taskDAO.findAllByUser(userId);
    }

    // ── Create a new task ──────────────────────────────────────────────────
    public long createTask(Task task) {
        return taskDAO.insert(task);
    }

    // ── Update an existing task ────────────────────────────────────────────
    public boolean updateTask(Task task) {
        return taskDAO.update(task) > 0;
    }

    // ── Delete a task by id ────────────────────────────────────────────────
    public boolean deleteTask(int taskId) {
        return taskDAO.delete(taskId) > 0;
    }

    // ── Toggle completed status ────────────────────────────────────────────
    public boolean toggleCompleted(int taskId) {
        Task task = taskDAO.findById(taskId);
        if (task == null) return false;
        boolean newStatus = !task.isCompleted();
        return taskDAO.setCompleted(taskId, newStatus) > 0;
    }
    public Task getTaskById(int taskId) {
        return taskDAO.findById(taskId);
    }
}