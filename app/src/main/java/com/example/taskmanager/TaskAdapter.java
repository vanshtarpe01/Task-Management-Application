package com.example.taskmanager;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

/**
 * TaskAdapter connects the task data lists to the RecyclerView UI.
 *
 * What does an Adapter do?
 * An Adapter acts as a bridge between your data (the task lists read from SQLite)
 * and the RecyclerView. It creates the row layouts and binds each task's data
 * into the views on screen.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final Context context;
    private final DatabaseHelper databaseHelper;

    // Parallel lists storing each column of the tasks loaded from SQLite
    private final ArrayList<Integer> taskIds;
    private final ArrayList<String> taskTitles;
    private final ArrayList<String> taskDescriptions;
    private final ArrayList<Integer> taskStatuses;

    // Views from MainActivity so the adapter can show the empty message when all tasks are deleted
    private final TextView tvEmptyMessage;
    private final RecyclerView recyclerViewTasks;

    public TaskAdapter(
            Context context,
            DatabaseHelper databaseHelper,
            ArrayList<Integer> taskIds,
            ArrayList<String> taskTitles,
            ArrayList<String> taskDescriptions,
            ArrayList<Integer> taskStatuses,
            TextView tvEmptyMessage,
            RecyclerView recyclerViewTasks
    ) {
        this.context = context;
        this.databaseHelper = databaseHelper;
        this.taskIds = taskIds;
        this.taskTitles = taskTitles;
        this.taskDescriptions = taskDescriptions;
        this.taskStatuses = taskStatuses;
        this.tvEmptyMessage = tvEmptyMessage;
        this.recyclerViewTasks = recyclerViewTasks;
    }

    /**
     * Called when RecyclerView needs a new row view (item_task.xml).
     * LayoutInflater converts the XML layout file into an actual View object.
     */
    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    /**
     * How onBindViewHolder() displays data:
     * RecyclerView calls onBindViewHolder() for each visible row on screen.
     * It reads the task data at the given "position" and puts the title,
     * description, and status text into the TextViews inside TaskViewHolder.
     * It also sets click listeners for Edit, Delete, and Mark Completed buttons.
     */
    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        String title = taskTitles.get(position);
        String description = taskDescriptions.get(position);
        int status = taskStatuses.get(position);

        holder.tvTaskTitle.setText(title);
        holder.tvTaskDescription.setText(description);

        // Display status as readable text: 1 = Completed, 0 = Pending
        if (status == 1) {
            holder.tvTaskStatus.setText("Status: Completed");
            holder.btnComplete.setText("Mark Pending");
        } else {
            holder.tvTaskStatus.setText("Status: Pending");
            holder.btnComplete.setText("Mark Completed");
        }

        // EDIT BUTTON: Opens AddTaskActivity with the selected task's data
        holder.btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getBindingAdapterPosition();
                if (currentPosition == RecyclerView.NO_POSITION) {
                    return;
                }

                // How Intent passes task information:
                // We create an Intent from MainActivity to AddTaskActivity and attach
                // the task's id, title, and description using putExtra().
                // AddTaskActivity reads these extras to pre-fill the input fields.
                Intent intent = new Intent(context, AddTaskActivity.class);
                intent.putExtra("task_id", taskIds.get(currentPosition));
                intent.putExtra("task_title", taskTitles.get(currentPosition));
                intent.putExtra("task_description", taskDescriptions.get(currentPosition));
                context.startActivity(intent);
            }
        });

        // DELETE BUTTON: Deletes the task from SQLite and refreshes RecyclerView
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getBindingAdapterPosition();
                if (currentPosition == RecyclerView.NO_POSITION) {
                    return;
                }

                int taskId = taskIds.get(currentPosition);
                int rowsDeleted = databaseHelper.deleteTask(taskId);

                if (rowsDeleted > 0) {
                    // Remove the deleted item from our in-memory lists
                    taskIds.remove(currentPosition);
                    taskTitles.remove(currentPosition);
                    taskDescriptions.remove(currentPosition);
                    taskStatuses.remove(currentPosition);

                    // Tell RecyclerView to refresh the list on screen
                    notifyDataSetChanged();

                    // If no tasks remain, show the empty message
                    if (taskIds.isEmpty()) {
                        tvEmptyMessage.setVisibility(View.VISIBLE);
                        recyclerViewTasks.setVisibility(View.GONE);
                    }

                    Toast.makeText(context, "Task deleted successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to delete task", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // MARK COMPLETED / PENDING BUTTON: Updates status in SQLite and refreshes row
        holder.btnComplete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getBindingAdapterPosition();
                if (currentPosition == RecyclerView.NO_POSITION) {
                    return;
                }

                int taskId = taskIds.get(currentPosition);
                int currentStatus = taskStatuses.get(currentPosition);

                // Toggle between Pending (0) and Completed (1)
                int newStatus = (currentStatus == 0) ? 1 : 0;

                int rowsUpdated = databaseHelper.updateTaskStatus(taskId, newStatus);
                if (rowsUpdated > 0) {
                    taskStatuses.set(currentPosition, newStatus);
                    notifyDataSetChanged();

                    if (newStatus == 1) {
                        Toast.makeText(context, "Task marked as completed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Task marked as pending", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "Failed to update task status", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Tells RecyclerView how many total tasks are in the list.
     */
    @Override
    public int getItemCount() {
        return taskIds.size();
    }

    /**
     * What does ViewHolder do?
     * A ViewHolder holds references to the UI components inside a single row
     * (item_task.xml). Keeping these references avoids calling findViewById()
     * repeatedly while scrolling, making RecyclerView fast and smooth.
     */
    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskTitle;
        TextView tvTaskDescription;
        TextView tvTaskStatus;
        Button btnEdit;
        Button btnDelete;
        Button btnComplete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvTaskDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvTaskStatus = itemView.findViewById(R.id.tvTaskStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnComplete = itemView.findViewById(R.id.btnComplete);
        }
    }
}
