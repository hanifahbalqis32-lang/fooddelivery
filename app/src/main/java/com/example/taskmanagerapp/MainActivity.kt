package com.example.taskmanagerapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taskmanagerapp.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: FoodAdapter
    private lateinit var db: AppDatabase
    
    private val restaurantAddress = "Flavor Junction, Food Street No. 42, Central Plaza"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        setupToolbar()
        setupRecyclerView()
        setupSearchView()
        setupFilter()
        setupCashier()

        binding.addTaskButton.setOnClickListener {
            startActivity(Intent(this, AddFoodActivity::class.java))
        }

        observeFoods()
        syncWithApiIfNeeded()
    }

    private fun setupToolbar() {
        binding.topAppBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                R.id.action_reset -> {
                    showResetConfirmation()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupFilter() {
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when (checkedIds.firstOrNull()) {
                R.id.chipFood -> "Food"
                R.id.chipDrink -> "Drink"
                R.id.chipSnack -> "Snack"
                else -> "All"
            }
            filterTasks(filter)
        }
    }

    private fun filterTasks(category: String) {
        lifecycleScope.launch {
            db.foodDao().getAllFoods().collectLatest { foods ->
                val filtered = if (category == "All") foods else foods.filter { it.category == category }
                updateUI(filtered)
            }
        }
    }

    private fun showResetConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Reset All Menu")
            .setMessage("This will delete all current menu and reload the default ones. Continue?")
            .setPositiveButton("Reset") { _, _ ->
                lifecycleScope.launch {
                    val currentFoods = db.foodDao().getAllFoods().first()
                    currentFoods.forEach { db.foodDao().deleteFood(it) }
                    syncWithApiIfNeeded()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupRecyclerView() {
        adapter = FoodAdapter(
            onItemClick = { food ->
                val intent = Intent(this, FoodDetailActivity::class.java)
                intent.putExtra("food_id", food.id)
                intent.putExtra("food_name", food.name)
                intent.putExtra("food_description", food.description)
                intent.putExtra("food_price", food.price)
                intent.putExtra("food_image", food.imageUrl)
                intent.putExtra("food_favorite", food.isFavorite)
                startActivity(intent)
            },
            onQuantityChange = { food, newQuantity ->
                lifecycleScope.launch {
                    val updatedFood = food.copy(quantity = newQuantity)
                    db.foodDao().updateFood(updatedFood)
                }
            }
        )
        binding.taskRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.taskRecyclerView.adapter = adapter
    }

    private fun setupCashier() {
        binding.btnCheckout.setOnClickListener {
            val currentFoods = adapter.currentList
            val selectedItems = currentFoods.filter { it.quantity > 0 }
            
            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Please select at least one item", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showCheckoutDetailsDialog(selectedItems)
        }
    }

    private fun showCheckoutDetailsDialog(selectedItems: List<FoodModel>) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_checkout_details, null)
        val etAddress = dialogView.findViewById<EditText>(R.id.etDeliveryAddress)
        val rgPayment = dialogView.findViewById<RadioGroup>(R.id.rgPaymentMethods)

        AlertDialog.Builder(this)
            .setTitle("Checkout Details")
            .setView(dialogView)
            .setPositiveButton("Next") { _, _ ->
                val address = etAddress.text.toString()
                val selectedId = rgPayment.checkedRadioButtonId
                val paymentMethod = dialogView.findViewById<RadioButton>(selectedId).text.toString()
                
                if (address.isBlank()) {
                    Toast.makeText(this, "Address cannot be empty", Toast.LENGTH_SHORT).show()
                } else {
                    showOrderSummary(selectedItems, paymentMethod, address)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showOrderSummary(selectedItems: List<FoodModel>, paymentMethod: String, deliveryAddress: String) {
        val total = calculateTotal(selectedItems)
        val currentTime = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
        
        val message = StringBuilder()
        message.append("Order Time: $currentTime\n")
        message.append("From: $restaurantAddress\n")
        message.append("To: $deliveryAddress\n")
        message.append("---------------------------------\n")
        selectedItems.forEach {
            message.append("${it.name} x${it.quantity} = Rp ${formatPrice(it.price, it.quantity)}\n")
        }
        message.append("---------------------------------\n")
        message.append("Payment: $paymentMethod\n")
        message.append("Total: Rp ${formatNumber(total)}")

        AlertDialog.Builder(this)
            .setTitle("Order Confirmation")
            .setMessage(message.toString())
            .setPositiveButton("Confirm Order") { _, _ ->
                processCheckout(selectedItems, paymentMethod)
            }
            .setNegativeButton("Back", null)
            .show()
    }

    private fun processCheckout(selectedItems: List<FoodModel>, paymentMethod: String) {
        lifecycleScope.launch {
            selectedItems.forEach {
                val resetFood = it.copy(quantity = 0)
                db.foodDao().updateFood(resetFood)
            }
            Toast.makeText(this@MainActivity, "Order Sent! Payment via $paymentMethod.", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                searchFoods(newText ?: "")
                return true
            }
        })
    }

    private fun observeFoods() {
        lifecycleScope.launch {
            db.foodDao().getAllFoods().collectLatest { foods ->
                updateUI(foods)
            }
        }
    }

    private fun searchFoods(query: String) {
        lifecycleScope.launch {
            val searchQuery = "%$query%"
            db.foodDao().searchFoods(searchQuery).collectLatest { foods ->
                updateUI(foods)
            }
        }
    }

    private fun updateUI(foods: List<FoodModel>) {
        adapter.submitList(foods)
        binding.emptyState.visibility = if (foods.isEmpty()) View.VISIBLE else View.GONE
        
        val totalItems = foods.sumOf { it.quantity }
        val totalPrice = calculateTotal(foods)
        
        binding.tvTotalItems.text = "$totalItems Items Selected"
        binding.tvTotalPrice.text = "Rp ${formatNumber(totalPrice)}"
        
        binding.cashierBar.visibility = if (totalItems > 0) View.VISIBLE else View.GONE
    }

    private fun calculateTotal(foods: List<FoodModel>): Long {
        return foods.sumOf { 
            val priceNum = it.price.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 0L
            priceNum * it.quantity
        }
    }

    private fun formatPrice(priceStr: String, qty: Int): String {
        val priceNum = priceStr.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 0L
        return formatNumber(priceNum * qty)
    }

    private fun formatNumber(number: Long): String {
        return NumberFormat.getNumberInstance(Locale("in", "ID")).format(number)
    }

    private fun syncWithApiIfNeeded() {
        lifecycleScope.launch {
            val foods = db.foodDao().getAllFoods().first()
            if (foods.isEmpty()) {
                try {
                    val response = ApiClient.api.getTasks()
                    val foodData = listOf(
                        "Burger Deluxe" to "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800",
                        "Pizza Pepperoni" to "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=800",
                        "Sushi Set" to "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=800",
                        "Pasta Carbonara" to "https://images.unsplash.com/photo-1612450866927-975bad471018?w=800",
                        "Steak Wagyu" to "https://images.unsplash.com/photo-1546241072-48010ad28c2c?w=800",
                        "Ramen Tonkotsu" to "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=800",
                        "Nasi Goreng Special" to "https://images.unsplash.com/photo-1603073163308-9654c3fb70b5?w=800",
                        "Tacos Al Pastor" to "https://images.unsplash.com/photo-1552332386-f8dd00dc2f85?w=800",
                        "Dim Sum Tray" to "https://images.unsplash.com/photo-1563245372-f21724e3856d?w=800",
                        "Salad Caesar" to "https://images.unsplash.com/photo-1550304943-4f24f54ddde9?w=800"
                    )
                    
                    response.take(15).forEachIndexed { index, item ->
                        val (name, imageUrl) = foodData.getOrElse(index) { 
                            "Food Menu ${index + 1}" to "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800" 
                        }
                        val category = when {
                            index < 5 -> "Food"
                            index < 8 -> "Drink"
                            else -> "Snack"
                        }
                        val newFood = FoodModel(
                            name = name,
                            description = item.body,
                            price = "Rp ${(20..150).random()}.000",
                            imageUrl = imageUrl,
                            category = category
                        )
                        db.foodDao().insertFood(newFood)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
