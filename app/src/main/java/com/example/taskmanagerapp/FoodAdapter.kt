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
    private val onFavoriteClick: (FoodModel) -> Unit,
    private val onDeleteClick: (FoodModel) -> Unit
) : ListAdapter<FoodModel, FoodAdapter.FoodViewHolder>(FoodDiffCallback()) {

    inner class FoodViewHolder(private val binding: ItemFoodBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(food: FoodModel) {
            binding.foodName.text = food.name
            binding.foodPrice.text = food.price
            binding.foodDescription.text = food.description
            
            val favIcon = if (food.isFavorite) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
            binding.favoriteButton.setImageResource(favIcon)

            Glide.with(binding.root)
                .load(food.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.foodImage)
            
            binding.root.setOnClickListener { onItemClick(food) }
            
            binding.favoriteButton.setOnClickListener {
                onFavoriteClick(food)
            }

            binding.deleteButton.setOnClickListener {
                onDeleteClick(food)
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
        override fun areContentsTheSame(oldItem: FoodModel, newItem: FoodModel): Boolean = oldItem == newItem
    }
}
