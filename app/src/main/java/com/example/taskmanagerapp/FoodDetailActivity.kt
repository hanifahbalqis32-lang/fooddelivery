package com.example.taskmanagerapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.taskmanagerapp.databinding.ActivityDetailBinding
import kotlinx.coroutines.launch

class FoodDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var db: AppDatabase
    private var foodId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)
        foodId = intent.getIntExtra("food_id", -1)

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        val name = intent.getStringExtra("food_name") ?: ""
        val description = intent.getStringExtra("food_description") ?: ""
        val price = intent.getStringExtra("food_price") ?: ""
        val imageUrl = intent.getStringExtra("food_image") ?: ""
        val isFavorite = intent.getBooleanExtra("food_favorite", false)

        binding.topAppBar.title = "Menu Detail"
        binding.taskTitle.text = name
        binding.taskCategory.text = price
        binding.taskDescription.text = description
        Glide.with(this).load(imageUrl).into(binding.taskImage)

        binding.completeButton.text = if (isFavorite) "Remove from Favorite" else "Add to Favorite"
    }

    private fun setupListeners() {
        binding.topAppBar.setNavigationOnClickListener { finish() }

        binding.completeButton.setOnClickListener {
            toggleFavorite()
        }

        binding.deleteButton.setOnClickListener {
            showDeleteConfirmation()
        }

        binding.editFab.setOnClickListener {
            val intent = Intent(this, AddFoodActivity::class.java).apply {
                putExtra("is_edit", true)
                putExtra("food_id", foodId)
                putExtra("food_name", binding.taskTitle.text.toString())
                putExtra("food_price", binding.taskCategory.text.toString())
                putExtra("food_description", binding.taskDescription.text.toString())
                putExtra("food_image", intent.getStringExtra("food_image"))
                putExtra("food_favorite", intent.getBooleanExtra("food_favorite", false))
            }
            startActivity(intent)
            finish()
        }
    }

    private fun toggleFavorite() {
        lifecycleScope.launch {
            val isCurrentlyFavorite = intent.getBooleanExtra("food_favorite", false)
            val updatedFood = FoodModel(
                id = foodId,
                name = binding.taskTitle.text.toString(),
                price = binding.taskCategory.text.toString(),
                description = binding.taskDescription.text.toString(),
                imageUrl = intent.getStringExtra("food_image") ?: "",
                isFavorite = !isCurrentlyFavorite
            )
            db.foodDao().updateFood(updatedFood)
            finish()
            Toast.makeText(this@FoodDetailActivity, "Favorite updated", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Menu")
            .setMessage("Are you sure you want to delete this menu?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    val food = FoodModel(
                        id = foodId,
                        name = binding.taskTitle.text.toString(),
                        price = binding.taskCategory.text.toString(),
                        description = binding.taskDescription.text.toString(),
                        imageUrl = intent.getStringExtra("food_image") ?: ""
                    )
                    db.foodDao().deleteFood(food)
                    finish()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
