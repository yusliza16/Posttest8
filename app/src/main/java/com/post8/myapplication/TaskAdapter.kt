package com.post8.myapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.post8.myapplication.databinding.ItemTaskBinding

class TaskAdapter(
    private val list: ArrayList<Task>,
    private val onCheck: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onEdit: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.ViewHolder>() {

    inner class ViewHolder(val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val task = list[position]

        holder.b.tvTitle.text = task.title
        holder.b.tvDescription.text = task.description
        holder.b.tvDeadline.text = "Deadline: ${task.deadline}"
        holder.b.cbDone.isChecked = task.isDone

        // Checklist / Done
        holder.b.cbDone.setOnClickListener {
            task.isDone = holder.b.cbDone.isChecked
            onCheck(task)
        }

        // Hapus task
        holder.b.btnDelete.setOnClickListener {
            onDelete(task)
        }

        // Edit task
        holder.b.root.setOnClickListener {
            onEdit(task)
        }
    }

    override fun getItemCount(): Int = list.size
}
