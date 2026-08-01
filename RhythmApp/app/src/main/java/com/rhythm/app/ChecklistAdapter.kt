package com.rhythm.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChecklistAdapter(
    private var items: List<ChecklistItem>,
    private val onDelete: (ChecklistItem) -> Unit,
    private val onStatus: (ChecklistItem, String?) -> Unit
) : RecyclerView.Adapter<ChecklistAdapter.ItemViewHolder>() {

    class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.time.visibility = View.GONE // no timing for checklist notes
        if (item.description.isNotBlank()) {
            holder.description.visibility = View.VISIBLE
            holder.description.text = item.description
        } else {
            holder.description.visibility = View.GONE
        }

        when (item.status) {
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

        holder.delete.setOnClickListener { onDelete(item) }
        holder.btnDone.setOnClickListener { onStatus(item, "done") }
        holder.btnMissed.setOnClickListener { onStatus(item, "missed") }
        holder.undoLabel.setOnClickListener { onStatus(item, null) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<ChecklistItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
