package com.example.taskmanagerapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.taskmanagerapp.databinding.ActivityAddTaskBinding
import kotlinx.coroutines.launch

class AddTaskActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddTaskBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        binding.topAppBar.setNavigationOnClickListener { finish() }

        binding.saveButton.setOnClickListener {
            val title = binding.titleEditText.text.toString().trim()
            val category = binding.categoryEditText.text.toString().trim()
            val description = binding.descriptionEditText.text.toString().trim()

            if (title.isEmpty() || category.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveTask(title, category, description)
        }
    }

    private fun saveTask(title: String, category: String, description: String) {
        val newTask = TaskModel(
            title = title,
            category = category,
            description = description,
            imageUrl = "https://picsum.photos/seed/${System.currentTimeMillis()}/800/500"
        )

        lifecycleScope.launch {
            db.taskDao().insertTask(newTask)
            Toast.makeText(this@AddTaskActivity, "Task saved!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
