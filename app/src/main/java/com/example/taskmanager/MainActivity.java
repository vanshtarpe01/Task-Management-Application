package com.example.taskmanager;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

/**
 * MainActivity is Screen 1 ("My Tasks").
 * It displays the "Add Task" button and the list of all saved tasks using RecyclerView.
 *
 * What is RecyclerView?
 * RecyclerView is an Android UI container for displaying a scrollable list of items.
 * It efficiently reuses (recycles) row views as the user scrolls, rather than
 * creating a brand-new view for every single task in the database.
 */
public class MainActivity extends AppCompatActivity {

    private Button btnAddTask;
    private TextView tvEmptyMessage;
    private RecyclerView recyclerViewTasks;

    private DatabaseHelper databaseHelper;
    private TaskAdapter taskAdapter;

    // Lists that hold task data loaded from SQLite
    private ArrayList<Integer> taskIds;
    private ArrayList<String> taskTitles;
    private ArrayList<String> taskDescriptions;
    private ArrayList<Integer> taskStatuses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect Java variables to the XML views
        btnAddTask = findViewById(R.id.btnAddTask);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);

        // Initialize the SQLite helper and task data lists
        databaseHelper = new DatabaseHelper(this);
        taskIds = new ArrayList<>();
        taskTitles = new ArrayList<>();
        taskDescriptions = new ArrayList<>();
        taskStatuses = new ArrayList<>();

        // Set up RecyclerView with a vertical LinearLayoutManager and our TaskAdapter
        taskAdapter = new TaskAdapter(
                this,
                databaseHelper,
                taskIds,
                taskTitles,
                taskDescriptions,
                taskStatuses,
                tvEmptyMessage,
                recyclerViewTasks
        );
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTasks.setAdapter(taskAdapter);

        // Open AddTaskActivity when the user clicks "Add Task"
        btnAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent starts AddTaskActivity with no extras (Add mode)
                Intent intent = new Intent(MainActivity.this, AddTaskActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * onResume() runs every time MainActivity becomes visible (both when the app
     * starts and when returning from AddTaskActivity after adding/editing a task).
     * Reloading tasks here ensures the RecyclerView always shows the latest SQLite data.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadTasksFromDatabase();
    }

    /**
     * Reads all tasks from SQLite using a Cursor and updates the RecyclerView.
     */
    private void loadTasksFromDatabase() {
        // Clear old items before loading fresh rows from SQLite
        taskIds.clear();
        taskTitles.clear();
        taskDescriptions.clear();
        taskStatuses.clear();

        Cursor cursor = null;
        try {
            cursor = databaseHelper.getAllTasks();

            if (cursor != null) {
                // How moveToNext() works:
                // Initially, a Cursor points BEFORE the first row.
                // Each call to cursor.moveToNext() moves the Cursor to the next row
                // and returns true if a row exists, or false when there are no more rows.
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION));
                    int status = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STATUS));

                    taskIds.add(id);
                    taskTitles.add(title);
                    taskDescriptions.add(description);
                    taskStatuses.add(status);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading tasks", Toast.LENGTH_SHORT).show();
        } finally {
            // Always close the Cursor after reading data to free system resources
            if (cursor != null) {
                cursor.close();
            }
        }

        // Handle an empty task list by showing the empty message
        if (taskIds.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            recyclerViewTasks.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            recyclerViewTasks.setVisibility(View.VISIBLE);
        }

        // Refresh the RecyclerView with the updated lists
        taskAdapter.notifyDataSetChanged();
    }
}
