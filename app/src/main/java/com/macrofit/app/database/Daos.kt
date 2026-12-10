package com.macrofit.app.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodEntryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FoodEntryEntity): Long

    @Query("SELECT * FROM food_entries ORDER BY scannedAt DESC")
    fun observeAll(): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries WHERE scannedAt BETWEEN :startMillis AND :endMillis ORDER BY scannedAt DESC")
    fun observeByDateRange(startMillis: Long, endMillis: Long): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<FoodEntryEntity?>

    @Query("SELECT * FROM food_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FoodEntryEntity?

    @Query(
        "SELECT * FROM food_entries " +
            "WHERE foodName LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' " +
            "ORDER BY scannedAt DESC"
    )
    fun search(query: String): Flow<List<FoodEntryEntity>>

    @Update
    suspend fun update(entry: FoodEntryEntity): Int

    @Query("DELETE FROM food_entries WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}

@Dao
interface NutritionGoalDao {

    @Query("SELECT * FROM nutrition_goals WHERE id = 1 LIMIT 1")
    fun observeGoal(): Flow<NutritionGoalEntity?>

    @Query("SELECT * FROM nutrition_goals WHERE id = 1 LIMIT 1")
    suspend fun getGoal(): NutritionGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: NutritionGoalEntity)
}
