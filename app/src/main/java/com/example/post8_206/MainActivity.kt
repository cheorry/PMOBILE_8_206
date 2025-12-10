package com.example.post8_206

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.post8_206.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tasksRef: DatabaseReference
    private val tasks = mutableListOf<Task>()
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        adapter = TaskAdapter(tasks,
            onEdit = { editTask(it) },
            onDelete = { deleteTask(it) },
            onToggleDone = { toggleTask(it) }
        )

        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        binding.fabAddTask.setOnClickListener {
            AddTaskDialog(this, tasksRef).show(null) {
                // nothing extra needed — realtime listener will update
            }
        }

        fetchTasks()
    }

    private fun fetchTasks() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Task>()
                for (s in snapshot.children) {
                    s.getValue(Task::class.java)?.let { list.add(it) }
                }

                // urutkan: yang done (true) ke bawah
                list.sortWith(compareBy({ it.done }, { it.deadline ?: "" }))

                // tampilkan empty state
                if (list.isEmpty()) {
                    binding.layoutEmpty.visibility = View.VISIBLE
                    binding.rvTasks.visibility = View.GONE
                } else {
                    binding.layoutEmpty.visibility = View.GONE
                    binding.rvTasks.visibility = View.VISIBLE
                }

                adapter.updateList(list)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun toggleTask(task: Task) {
        val id = task.id ?: return
        tasksRef.child(id).child("done").setValue(!task.done)
    }

    private fun deleteTask(task: Task) {
        val id = task.id ?: return
        tasksRef.child(id).removeValue()
    }

    private fun editTask(task: Task) {
        AddTaskDialog(this, tasksRef).show(task)
    }
}
