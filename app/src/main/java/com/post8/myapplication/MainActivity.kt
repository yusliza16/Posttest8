package com.post8.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.post8.myapplication.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var db: DatabaseReference
    private lateinit var list: ArrayList<Task>
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        list = ArrayList()
        adapter = TaskAdapter(
            list,
            onCheck = { task ->
                // Update status isDone di Firebase
                db.child(task.id!!).setValue(task)
            },
            onDelete = { task ->
                // Hapus task di Firebase
                db.child(task.id!!).removeValue()
            },
            onEdit = { task ->
                // Buka AddTaskActivity untuk edit
                val intent = Intent(this, AddTaskActivity::class.java)
                intent.putExtra("taskId", task.id)
                startActivity(intent)
            }
        )

        b.rvTasks.layoutManager = LinearLayoutManager(this)
        b.rvTasks.adapter = adapter

        db = FirebaseDatabase.getInstance().getReference("tasks")
        loadTasks()

        b.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
    }

    private fun loadTasks() {
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                list.clear()
                for (child in snapshot.children) {
                    val task = child.getValue(Task::class.java)
                    if (task != null) list.add(task)
                }

                // Urutkan: task belum selesai di atas, selesai di bawah
                list.sortBy { it.isDone }

                adapter.notifyDataSetChanged()

                // Tampilkan/hide RecyclerView dan NoTasks
                if (list.isEmpty()) {
                    b.rvTasks.visibility = View.GONE
                    b.ivNoTasks.visibility = View.VISIBLE
                    b.tvNoTasks.visibility = View.VISIBLE
                    b.tvSubText.visibility = View.VISIBLE
                } else {
                    b.rvTasks.visibility = View.VISIBLE
                    b.ivNoTasks.visibility = View.GONE
                    b.tvNoTasks.visibility = View.GONE
                    b.tvSubText.visibility = View.GONE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Optional: tampilkan error log
            }
        })
    }
}
