package com.example.taskmanagerapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.taskmanagerapp.databinding.ItemFoodBinding

class FoodAdapter(
    private val onItemClick: (FoodModel) -> Unit,
    private val onQuantityChange: (FoodModel, Int) -> Unit
) : ListAdapter<FoodModel, FoodAdapter.FoodViewHolder>(FoodDiffCallback()) {

    inner class FoodViewHolder(private val binding: ItemFoodBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(food: FoodModel) {
            binding.foodName.text = food.name
            binding.foodPrice.text = food.price
            binding.tvQuantity.text = food.quantity.toString()

            Glide.with(binding.root)
                .load(food.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.foodImage)
            
            binding.root.setOnClickListener { onItemClick(food) }
            
            binding.btnPlus.setOnClickListener {
                onQuantityChange(food, food.quantity + 1)
            }

            binding.btnMinus.setOnClickListener {
                if (food.quantity > 0) {
                    onQuantityChange(food, food.quantity - 1)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FoodDiffCallback : DiffUtil.ItemCallback<FoodModel>() {
        override fun areItemsTheSame(oldItem: FoodModel, newItem: FoodModel): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: FoodModel, newItem: FoodModel): Boolean = 
            oldItem.id == newItem.id && oldItem.quantity == newItem.quantity && oldItem.name == newItem.name
    }
}
