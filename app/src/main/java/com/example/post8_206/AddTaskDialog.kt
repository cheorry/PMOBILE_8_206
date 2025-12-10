package com.example.post8_206

import android.app.DatePickerDialog
import android.content.Context
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.post8_206.databinding.DialogAddTaskBinding
import java.text.SimpleDateFormat
import java.util.*

class AddTaskDialog(
    private val context: Context,
    private val tasksRef: com.google.firebase.database.DatabaseReference
) {

    fun show(existing: Task? = null, onSaved: (() -> Unit)? = null) {
        val binding = DialogAddTaskBinding.inflate(android.view.LayoutInflater.from(context))

        if (existing != null) {
            binding.editTitle.setText(existing.title)
            binding.editDescription.setText(existing.description)
            binding.editDeadline.setText(existing.deadline)
        }

        binding.editDeadline.setOnClickListener {
            val c = Calendar.getInstance()
            val dp = DatePickerDialog(context, { _, y, m, d ->
                val chosen = Calendar.getInstance()
                chosen.set(y, m, d, 0, 0, 0)
                // tidak boleh lewat hari ini
                val today = Calendar.getInstance()
                today.set(Calendar.HOUR_OF_DAY, 0)
                today.set(Calendar.MINUTE, 0)
                today.set(Calendar.SECOND, 0)
                if (chosen.before(today)) {
                    Toast.makeText(context, "Tanggal tidak boleh lewat!", Toast.LENGTH_SHORT).show()
                } else {
                    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    binding.editDeadline.setText(fmt.format(chosen.time))
                }
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            dp.datePicker.minDate = System.currentTimeMillis()
            dp.show()
        }

        MaterialAlertDialogBuilder(context)
            .setView(binding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val title = binding.editTitle.text.toString().trim()
                val desc = binding.editDescription.text.toString().trim()
                val deadline = binding.editDeadline.text.toString().trim()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Judul & deadline wajib!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val id = existing?.id ?: tasksRef.push().key
                val task = Task(id, title, desc, deadline, existing?.done ?: false)
                id?.let {
                    tasksRef.child(it).setValue(task)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Tugas tersimpan", Toast.LENGTH_SHORT).show()
                            onSaved?.invoke()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(context, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
