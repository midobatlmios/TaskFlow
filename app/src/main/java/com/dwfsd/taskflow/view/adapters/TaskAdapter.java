package com.dwfsd.taskflow.view.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import com.dwfsd.taskflow.R;
import com.dwfsd.taskflow.model.Task;

import java.util.List;

public class TaskAdapter extends BaseAdapter {

    // ── Callback interface ─────────────────────────────────────────────────
    public interface OnTaskCheckedListener {
        void onTaskChecked(Task task, boolean isChecked);
    }

    private Context               context;
    private List<Task>            tasks;
    private OnTaskCheckedListener checkedListener;

    // ── Constructor ────────────────────────────────────────────────────────
    public TaskAdapter(Context context, List<Task> tasks,
                       OnTaskCheckedListener listener) {
        this.context         = context;
        this.tasks           = tasks;
        this.checkedListener = listener;
    }

    // ── BaseAdapter required methods ───────────────────────────────────────
    @Override
    public int getCount() {
        return tasks == null ? 0 : tasks.size();
    }

    @Override
    public Task getItem(int position) {
        return tasks.get(position);
    }

    @Override
    public long getItemId(int position) {
        return tasks.get(position).getId();
    }

    // ── ViewHolder pattern ─────────────────────────────────────────────────
    static class ViewHolder {
        TextView tvTitle;
        TextView tvDescription;
        TextView tvDueDate;
        CheckBox cbCompleted;
    }

    // ── getView ────────────────────────────────────────────────────────────
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_task, parent, false);

            holder              = new ViewHolder();
            holder.tvTitle      = convertView.findViewById(R.id.tvTaskTitle);
            holder.tvDescription= convertView.findViewById(R.id.tvTaskDescription);
            holder.tvDueDate    = convertView.findViewById(R.id.tvDueDate);
            holder.cbCompleted  = convertView.findViewById(R.id.cbCompleted);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Task task = tasks.get(position);

        // Description & due date
        holder.tvDescription.setText(
                task.getDescription() != null ? task.getDescription() : "");
        holder.tvDueDate.setText(
                task.getDueDate() != null ? task.getDueDate() : "—");

        // Title — strike-through + grey if completed
        holder.tvTitle.setText(task.getTitle());
        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(
                    holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setTextColor(0xFF9E9E9E); // grey
        } else {
            holder.tvTitle.setPaintFlags(
                    holder.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setTextColor(0xFF212121); // dark
        }

        // CheckBox — detach listener before setting state to avoid false triggers
        holder.cbCompleted.setOnCheckedChangeListener(null);
        holder.cbCompleted.setChecked(task.isCompleted());
        holder.cbCompleted.setOnCheckedChangeListener((btn, isChecked) -> {
            if (checkedListener != null) {
                checkedListener.onTaskChecked(task, isChecked);
            }
        });

        return convertView;
    }

    // ── Public helpers ─────────────────────────────────────────────────────

    /** Replace the entire list and refresh the UI. */
    public void updateList(List<Task> newTasks) {
        tasks.clear();
        tasks.addAll(newTasks);
        notifyDataSetChanged();
    }

    /** Remove a single task and refresh. */
    public void removeTask(Task task) {
        tasks.remove(task);
        notifyDataSetChanged();
    }
}