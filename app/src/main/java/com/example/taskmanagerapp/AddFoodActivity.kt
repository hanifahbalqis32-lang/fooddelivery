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
        val imageUrl = if (isEditMode) {
            currentImageUrl
        } else {
            // Simple keyword-based image matching for new entries
            val lowerName = name.lowercase()
            when {
                lowerName.contains("burger") -> "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800"
                lowerName.contains("pizza") -> "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=800"
                lowerName.contains("sushi") -> "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=800"
                lowerName.contains("pasta") || lowerName.contains("mie") -> "https://images.unsplash.com/photo-1612450866927-975bad471018?w=800"
                lowerName.contains("steak") || lowerName.contains("daging") -> "https://images.unsplash.com/photo-1546241072-48010ad28c2c?w=800"
                lowerName.contains("ramen") -> "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=800"
                lowerName.contains("nasi") -> "https://images.unsplash.com/photo-1603073163308-9654c3fb70b5?w=800"
                lowerName.contains("tacos") -> "https://images.unsplash.com/photo-1552332386-f8dd00dc2f85?w=800"
                lowerName.contains("salad") -> "https://images.unsplash.com/photo-1550304943-4f24f54ddde9?w=800"
                else -> "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800" // Default healthy food
            }
        }
        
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
