package com.post8.myapplication

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import com.post8.myapplication.databinding.ActivityAddTaskBinding
import java.util.Calendar

class AddTaskActivity : AppCompatActivity() {

    private lateinit var b: ActivityAddTaskBinding
    private val db = FirebaseDatabase.getInstance().getReference("tasks")
    private var taskId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Jika edit
        taskId = intent.getStringExtra("taskId")
        if (taskId != null) loadTask(taskId!!)

        b.etDeadline.setOnClickListener { showDatePicker() }

        b.btnSave.setOnClickListener { saveTask() }
        b.btnCancel.setOnClickListener { finish() }
    }

    private fun loadTask(id: String) {
        db.child(id).get().addOnSuccessListener {
            val task = it.getValue(Task::class.java)
            if (task != null) {
                b.etTitle.setText(task.title)
                b.etDescription.setText(task.description)
                b.etDeadline.setText(task.deadline)
            }
        }
    }

    private fun showDatePicker() {
        val c = Calendar.getInstance()
        val dp = DatePickerDialog(
            this,
            { _, y, m, d ->
                val selected = Calendar.getInstance().apply { set(y, m, d) }
                val today = Calendar.getInstance()
                if (selected.before(today)) {
                    Toast.makeText(this, "Tanggal tidak boleh sebelum hari ini", Toast.LENGTH_SHORT).show()
                } else {
                    b.etDeadline.setText("$d/${m + 1}/$y")
                }
            },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        )
        dp.datePicker.minDate = c.timeInMillis
        dp.show()
    }

    private fun saveTask() {
        val title = b.etTitle.text.toString().trim()
        val desc = b.etDescription.text.toString().trim()
        val deadline = b.etDeadline.text.toString().trim()

        var valid = true

        if (title.isEmpty()) {
            b.tilTitle.error = "Judul wajib diisi"
            valid = false
        } else b.tilTitle.error = null

        if (deadline.isEmpty()) {
            b.tilDeadline.error = "Deadline wajib diisi"
            valid = false
        } else b.tilDeadline.error = null

        if (!valid) return

        val id = taskId ?: db.push().key!!
        val task = Task(id, title, desc, deadline, isDone = false)

        db.child(id).setValue(task).addOnCompleteListener {
            if (it.isSuccessful) finish()
            else Toast.makeText(this, "Gagal menyimpan tugas", Toast.LENGTH_SHORT).show()
        }
    }
}
