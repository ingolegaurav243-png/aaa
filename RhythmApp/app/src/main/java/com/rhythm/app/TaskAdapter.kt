package com.rhythm.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskAdapter(
    private var tasks: List<Task>,
    private val onDelete: (Task) -> Unit,
    private val onStatus: (Task, String?) -> Unit // null = undo/clear
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val root: LinearLayout = view.findViewById(R.id.cardRoot)
        val title: TextView = view.findViewById(R.id.taskTitle)
        val time: TextView = view.findViewById(R.id.taskTime)
        val description: TextView = view.findViewById(R.id.taskDescription)
        val delete: ImageButton = view.findViewById(R.id.taskDelete)
        val buttonsRow: LinearLayout = view.findViewById(R.id.statusButtonsRow)
        val resolvedRow: LinearLayout = view.findViewById(R.id.statusResolvedRow)
        val resolvedLabel: TextView = view.findViewById(R.id.resolvedLabel)
        val undoLabel: TextView = view.findViewById(R.id.undoLabel)
        val btnDone: Button = view.findViewById(R.id.btnDone)
        val btnMissed: Button = view.findViewById(R.id.btnMissed)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.title.text = task.title
        holder.time.text = "${task.startLabel()} \u2013 ${task.endLabel()}"

        if (task.description.isNotBlank()) {
            holder.description.visibility = View.VISIBLE
            holder.description.text = task.description
        } else {
            holder.description.visibility = View.GONE
        }

        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val statusToday = if (task.statusDateKey == todayKey) task.status else null

        bindStatus(holder, statusToday)

        holder.delete.setOnClickListener { onDelete(task) }
        holder.btnDone.setOnClickListener { onStatus(task, "done") }
        holder.btnMissed.setOnClickListener { onStatus(task, "missed") }
        holder.undoLabel.setOnClickListener { onStatus(task, null) }
    }

    private fun bindStatus(holder: TaskViewHolder, status: String?) {
        when (status) {
            "done" -> {
                holder.root.setBackgroundResource(R.drawable.bg_card_done)
                holder.buttonsRow.visibility = View.GONE
                holder.resolvedRow.visibility = View.VISIBLE
                holder.resolvedLabel.text = "✓ Completed"
                holder.resolvedLabel.setTextColor(android.graphics.Color.parseColor("#F2A93B"))
            }
            "missed" -> {
                holder.root.setBackgroundResource(R.drawable.bg_card_missed)
                holder.buttonsRow.visibility = View.GONE
                holder.resolvedRow.visibility = View.VISIBLE
                holder.resolvedLabel.text = "✕ Not done"
                holder.resolvedLabel.setTextColor(android.graphics.Color.parseColor("#FF6B6B"))
            }
            else -> {
                holder.root.setBackgroundResource(R.drawable.bg_card)
                holder.buttonsRow.visibility = View.VISIBLE
                holder.resolvedRow.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun update(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}
