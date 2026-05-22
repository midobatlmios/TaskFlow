package com.dwfsd.taskflow.view;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dwfsd.taskflow.R;
import com.dwfsd.taskflow.controller.TaskController;
import com.dwfsd.taskflow.model.Task;

import java.util.Calendar;

public class TaskFormActivity extends AppCompatActivity {

    private TextView  tvFormTitle;
    private EditText  etTitle, etDescription, etDueDate;
    private Button    btnSave, btnCancel;

    private TaskController taskController;

    private int  userId = -1;
    private int  taskId = -1;
    private Task existingTask = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_form);

        // Init controller
        taskController = new TaskController(this);

        // Bind views
        tvFormTitle    = findViewById(R.id.tvFormTitle);
        etTitle        = findViewById(R.id.etTitle);
        etDescription  = findViewById(R.id.etDescription);
        etDueDate      = findViewById(R.id.etDueDate);
        btnSave        = findViewById(R.id.btnSave);
        btnCancel      = findViewById(R.id.btnCancel);

        // Retrieve extras from Intent
        userId = getIntent().getIntExtra("userId", -1);
        taskId = getIntent().getIntExtra("taskId", -1);

        // ── Determine mode ─────────────────────────────────────────────────
        if (taskId != -1) {
            // EDIT mode
            tvFormTitle.setText("Modifier la tâche");
            existingTask = taskController.getTaskById(taskId);
            if (existingTask != null) {
                etTitle.setText(existingTask.getTitle());
                etDescription.setText(existingTask.getDescription());
                etDueDate.setText(existingTask.getDueDate());
            }
        } else {
            // CREATE mode
            tvFormTitle.setText("Nouvelle tâche");
        }

        // ── DatePickerDialog on due date click ─────────────────────────────
        etDueDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            int year  = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH);
            int day   = cal.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(TaskFormActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        // Format: YYYY-MM-DD
                        String date = selectedYear + "-"
                                + String.format("%02d", selectedMonth + 1) + "-"
                                + String.format("%02d", selectedDay);
                        etDueDate.setText(date);
                    }, year, month, day).show();
        });

        // ── Save button ────────────────────────────────────────────────────
        // ── Save button ────────────────────────────────────────────────────
        btnSave.setOnClickListener(v -> {
            String title       = etTitle.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String dueDate     = etDueDate.getText().toString().trim();

            // ── Validation 1: title required, min 3 chars ──────────────────
            if (title.isEmpty() || title.length() < 3) {
                etTitle.setError("Le titre est obligatoire et doit faire au moins 3 caractères");
                etTitle.requestFocus();
                return;
            }

            // ── Validation 2: due date must not be in the past ─────────────
            if (!dueDate.isEmpty()) {
                try {
                    java.text.SimpleDateFormat sdf =
                            new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
                    sdf.setLenient(false);

                    java.util.Date selectedDate = sdf.parse(dueDate);
                    java.util.Date today        = sdf.parse(sdf.format(new java.util.Date()));

                    if (selectedDate != null && selectedDate.before(today)) {
                        Toast.makeText(this,
                                "La date d'échéance ne peut pas être dans le passé",
                                Toast.LENGTH_SHORT).show();
                        return; // ── Validation 3: do not close activity
                    }
                } catch (java.text.ParseException e) {
                    Toast.makeText(this, "Format de date invalide (YYYY-MM-DD)",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // ── All validations passed: save ───────────────────────────────
            // ── All validations passed: save ───────────────────────────────
            if (taskId == -1) {
                // CREATE mode
                Task newTask = new Task(title, description, dueDate, false, userId);
                long result  = taskController.createTask(newTask);
                if (result != -1) {
                    Toast.makeText(this, "Tâche créée !", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "Erreur lors de la création",
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                // EDIT mode
                existingTask.setTitle(title);
                existingTask.setDescription(description);
                existingTask.setDueDate(dueDate);
                boolean updated = taskController.updateTask(existingTask);
                if (updated) {
                    Toast.makeText(this, "Tâche mise à jour !", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "Erreur lors de la mise à jour",
                            Toast.LENGTH_SHORT).show();
                }
            }


        });

        // ── Cancel button ──────────────────────────────────────────────────
        btnCancel.setOnClickListener(v -> finish());
    }
}