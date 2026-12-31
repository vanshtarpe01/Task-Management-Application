package com.example.taskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * AddTaskActivity is Screen 2.
 * The same Activity is used for BOTH:
 * 1. Adding a new task (when no "task_id" extra is passed in the Intent).
 * 2. Editing an existing task (when "task_id", "task_title", and "task_description"
 *    are passed from TaskAdapter via Intent).
 */
public class AddTaskActivity extends AppCompatActivity {

    private TextView tvScreenTitle;
    private EditText etTaskTitle;
    private EditText etTaskDescription;
    private Button btnSaveTask;

    private DatabaseHelper databaseHelper;

    // -1 means we are adding a new task; >= 0 means we are editing an existing task
    private int taskId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        // Connect Java variables to the XML views
        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDescription = findViewById(R.id.etTaskDescription);
        btnSaveTask = findViewById(R.id.btnSaveTask);

        databaseHelper = new DatabaseHelper(this);

        // Check if MainActivity/TaskAdapter passed existing task details through Intent
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("task_id")) {
            taskId = intent.getIntExtra("task_id", -1);
            String existingTitle = intent.getStringExtra("task_title");
            String existingDescription = intent.getStringExtra("task_description");

            // Switch the screen to Edit mode and pre-fill the existing task details
            tvScreenTitle.setText("Edit Task");
            etTaskTitle.setText(existingTitle != null ? existingTitle : "");
            etTaskDescription.setText(existingDescription != null ? existingDescription : "");
        } else {
            tvScreenTitle.setText("Add Task");
        }

        // Save button listener for both Add and Edit modes
        btnSaveTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
            }
        });
    }

    /**
     * Validates input and either inserts a new task or updates an existing task in SQLite.
     */
    private void saveTask() {
        String title = etTaskTitle.getText().toString().trim();
        String description = etTaskDescription.getText().toString().trim();

        // Validation: do not allow saving an empty or missing task title
        if (title.isEmpty()) {
            etTaskTitle.setError("Task title is required");
            Toast.makeText(this, "Please enter a task title", Toast.LENGTH_SHORT).show();
            return;
        }

        if (taskId == -1) {
            // ADD MODE: Insert a new task into SQLite
            long insertedRowId = databaseHelper.insertTask(title, description);
            if (insertedRowId != -1) {
                Toast.makeText(this, "Task added successfully", Toast.LENGTH_SHORT).show();
                finish(); // Close AddTaskActivity and return to MainActivity
            } else {
                Toast.makeText(this, "Failed to add task", Toast.LENGTH_SHORT).show();
            }
        } else {
            // EDIT MODE: Update the existing task's title and description in SQLite
            int rowsUpdated = databaseHelper.updateTask(taskId, title, description);
            if (rowsUpdated > 0) {
                Toast.makeText(this, "Task updated successfully", Toast.LENGTH_SHORT).show();
                finish(); // Close AddTaskActivity and return to MainActivity
            } else {
                Toast.makeText(this, "Failed to update task", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
