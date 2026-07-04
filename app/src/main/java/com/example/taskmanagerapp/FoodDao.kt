package com.example.taskmanagerapp

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods ORDER BY id DESC")
    fun getAllFoods(): Flow<List<FoodModel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodModel)

    @Update
    suspend fun updateFood(food: FoodModel)

    @Delete
    suspend fun deleteFood(food: FoodModel)

    @Query("SELECT * FROM foods WHERE name LIKE :searchQuery OR description LIKE :searchQuery")
    fun searchFoods(searchQuery: String): Flow<List<FoodModel>>
}
