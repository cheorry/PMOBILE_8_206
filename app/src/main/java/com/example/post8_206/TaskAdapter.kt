package com.example.post8_206


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.post8_206.databinding.ItemTaskBinding

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onToggleDone: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskVH>() {

    inner class TaskVH(val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(task: Task) {
            b.tvTaskTitle.text = task.title
            b.tvTaskDeadline.text = task.deadline ?: ""
            b.checkDone.setOnCheckedChangeListener(null)
            b.checkDone.isChecked = task.done

            // pudar jika selesai
            b.root.alpha = if (task.done) 0.35f else 1f

            b.checkDone.setOnCheckedChangeListener { _, _ ->
                onToggleDone(task)
            }

            b.btnEdit.setOnClickListener { onEdit(task) }
            b.btnDelete.setOnClickListener { onDelete(task) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskVH {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskVH(binding)
    }

    override fun onBindViewHolder(holder: TaskVH, position: Int) = holder.bind(tasks[position])

    override fun getItemCount() = tasks.size

    fun updateList(newList: List<Task>) {
        tasks.clear()
        tasks.addAll(newList)
        notifyDataSetChanged()
    }
}
