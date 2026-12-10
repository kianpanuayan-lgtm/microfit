package com.macrofit.app.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.macrofit.app.model.FoodEntry
import com.macrofit.app.model.NutritionGoal

@Entity(tableName = "food_entries")
data class FoodEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val foodName: String,
    val description: String,
    val imagePath: String,
    val estimatedServingSize: String,
    val calories: Int,
    val protein: Double,
    val carbohydrates: Double,
    val fat: Double,
    val confidence: String,
    val insights: List<String>,
    val scannedAt: Long
) {
    fun toDomain(): FoodEntry = FoodEntry(
        id = id,
        foodName = foodName,
        description = description,
        imagePath = imagePath,
        estimatedServingSize = estimatedServingSize,
        calories = calories,
        protein = protein,
        carbohydrates = carbohydrates,
        fat = fat,
        confidence = confidence,
        insights = insights,
        scannedAt = scannedAt
    )

    companion object {
        fun fromDomain(entry: FoodEntry): FoodEntryEntity = FoodEntryEntity(
            id = entry.id,
            foodName = entry.foodName,
            description = entry.description,
            imagePath = entry.imagePath,
            estimatedServingSize = entry.estimatedServingSize,
            calories = entry.calories,
            protein = entry.protein,
            carbohydrates = entry.carbohydrates,
            fat = entry.fat,
            confidence = entry.confidence,
            insights = entry.insights,
            scannedAt = entry.scannedAt
        )
    }
}

@Entity(tableName = "nutrition_goals")
data class NutritionGoalEntity(
    @PrimaryKey
    val id: Int = 1,
    val dailyCalorieGoal: Int,
    val dailyProteinGoal: Int,
    val dailyCarbohydrateGoal: Int,
    val dailyFatGoal: Int,
    val updatedAt: Long
) {
    fun toDomain(): NutritionGoal = NutritionGoal(
        id = id,
        dailyCalorieGoal = dailyCalorieGoal,
        dailyProteinGoal = dailyProteinGoal,
        dailyCarbohydrateGoal = dailyCarbohydrateGoal,
        dailyFatGoal = dailyFatGoal,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(goal: NutritionGoal): NutritionGoalEntity = NutritionGoalEntity(
            id = 1,
            dailyCalorieGoal = goal.dailyCalorieGoal,
            dailyProteinGoal = goal.dailyProteinGoal,
            dailyCarbohydrateGoal = goal.dailyCarbohydrateGoal,
            dailyFatGoal = goal.dailyFatGoal,
            updatedAt = goal.updatedAt
        )
    }
}
