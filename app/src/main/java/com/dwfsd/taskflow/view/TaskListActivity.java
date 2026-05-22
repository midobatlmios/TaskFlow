package com.dwfsd.taskflow.view;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.dwfsd.taskflow.R;
import com.dwfsd.taskflow.controller.AuthController;
import com.dwfsd.taskflow.controller.TaskController;
import com.dwfsd.taskflow.model.Task;
import com.dwfsd.taskflow.model.User;
import com.dwfsd.taskflow.view.adapters.TaskAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class TaskListActivity extends AppCompatActivity
        implements TaskAdapter.OnTaskCheckedListener {
    private ActivityResultLauncher<Intent> taskFormLauncher;

    private TextView             tvWelcome;
    private ListView             listViewTasks;
    private FloatingActionButton fabAddTask;
    private Button               btnLogout;

    private TaskController       taskController;
    private AuthController       authController;
    private TaskAdapter          adapter;
    private List<Task>           taskList;

    private int    userId;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // ── Register ActivityResultLauncher ───────────────────────────────
        taskFormLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        loadTasks(); // refresh list only when something changed
                    }
                }
        );
        setContentView(R.layout.activity_task_list);

        // Retrieve userId passed from LoginActivity
        userId   = getIntent().getIntExtra("userId", -1);
        username = getIntent().getStringExtra("username");

        // Init controllers
        taskController = new TaskController(this);
        authController = new AuthController(this);

        // Bind views
        tvWelcome     = findViewById(R.id.tvWelcome);
        listViewTasks = findViewById(R.id.listViewTasks);
        fabAddTask    = findViewById(R.id.fabAddTask);
        btnLogout     = findViewById(R.id.btnLogout);

        // Welcome message
        tvWelcome.setText(getString(R.string.welcome_message, username));

        // Load tasks
        loadTasks();

        // ── FAB: open TaskFormActivity in CREATE mode ──────────────────────
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(TaskListActivity.this, TaskFormActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
            finish();
        });

        // ── Logout ─────────────────────────────────────────────────────────
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(TaskListActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();

        });

        // ── Short click: open TaskFormActivity in EDIT mode ────────────────
        listViewTasks.setOnItemClickListener((parent, view, position, id) -> {
            Task task = adapter.getItem(position);
            Intent intent = new Intent(TaskListActivity.this, TaskFormActivity.class);
            intent.putExtra("taskId", task.getId());
            intent.putExtra("userId", userId);
            startActivity(intent);
            finish();
        });

        // ── Long click: confirm delete ─────────────────────────────────────
        listViewTasks.setOnItemLongClickListener((parent, view, position, id) -> {
            Task task = adapter.getItem(position);
            new AlertDialog.Builder(TaskListActivity.this)
                    .setTitle(getString(R.string.delete_confirm_title))
                    .setMessage(getString(R.string.delete_confirm_message))
                    .setPositiveButton(getString(R.string.btn_yes), (dialog, which) -> {
                        taskController.deleteTask(task.getId());
                        loadTasks(); // refresh list
                        Toast.makeText(this, getString(R.string.task_deleted), Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(getString(R.string.btn_no), null)
                    .show();
            return true; // consume long click
        });
    }

    // ── Reload tasks from DB and refresh adapter ───────────────────────────
    private void loadTasks() {
        taskList = taskController.getTasksForUser(userId);
        if (adapter == null) {
            adapter = new TaskAdapter(this, taskList, this);
            listViewTasks.setAdapter(adapter);
        } else {
            adapter.updateList(taskList);
        }
    }

    // ── CheckBox callback (OnTaskCheckedListener) ──────────────────────────
    @Override
    public void onTaskChecked(Task task, boolean isChecked) {
        taskController.toggleCompleted(task.getId());
        loadTasks(); // refresh to reflect strike-through
    }

    // ── Refresh list when returning from TaskFormActivity ─────────────────
    

}