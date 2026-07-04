package com.example.taskmanagerapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.taskmanagerapp.databinding.ActivityAddTaskBinding
import kotlinx.coroutines.launch

class AddFoodActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddTaskBinding
    private lateinit var db: AppDatabase
    private var isEditMode = false
    private var foodId = 0
    private var currentImageUrl = ""
    private var isFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)
        
        isEditMode = intent.getBooleanExtra("is_edit", false)
        if (isEditMode) {
            setupEditMode()
        } else {
            binding.topAppBar.title = "Add Food Menu"
            binding.titleEditText.hint = "Food Name"
            binding.categoryEditText.hint = "Price (e.g. Rp 50.000)"
        }

        binding.topAppBar.setNavigationOnClickListener { finish() }

        binding.saveButton.setOnClickListener {
            val name = binding.titleEditText.text.toString().trim()
            val price = binding.categoryEditText.text.toString().trim()
            val description = binding.descriptionEditText.text.toString().trim()

            if (name.isEmpty() || price.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveFood(name, price, description)
        }
    }

    private fun setupEditMode() {
        binding.topAppBar.title = "Edit Menu"
        binding.saveButton.text = "Update Menu"
        
        foodId = intent.getIntExtra("food_id", 0)
        binding.titleEditText.setText(intent.getStringExtra("food_name"))
        binding.categoryEditText.setText(intent.getStringExtra("food_price"))
        binding.descriptionEditText.setText(intent.getStringExtra("food_description"))
        currentImageUrl = intent.getStringExtra("food_image") ?: ""
        isFavorite = intent.getBooleanExtra("food_favorite", false)
    }

    private fun saveFood(name: String, price: String, description: String) {
        val imageUrl = if (isEditMode) currentImageUrl else "https://picsum.photos/seed/food${System.currentTimeMillis()}/800/500"
        
        val food = FoodModel(
            id = if (isEditMode) foodId else 0,
            name = name,
            price = price,
            description = description,
            imageUrl = imageUrl,
            isFavorite = isFavorite
        )

        lifecycleScope.launch {
            if (isEditMode) {
                db.foodDao().updateFood(food)
                Toast.makeText(this@AddFoodActivity, "Menu updated!", Toast.LENGTH_SHORT).show()
            } else {
                db.foodDao().insertFood(food)
                Toast.makeText(this@AddFoodActivity, "Menu saved!", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }
}
