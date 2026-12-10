package com.macrofit.app.model

enum class AnalysisStatus {
    SUCCESS,
    UNCERTAIN,
    NO_FOOD_DETECTED
}

enum class ConfidenceLevel(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    companion object {
        fun fromRaw(raw: String?): ConfidenceLevel = when (raw?.trim()?.lowercase()) {
            "high" -> HIGH
            "medium", "moderate" -> MEDIUM
            else -> LOW
        }
    }
}

data class FoodAnalysisResult(
    val status: AnalysisStatus,
    val foodName: String,
    val description: String,
    val estimatedServingSize: String,
    val caloriesKcal: Int,
    val proteinG: Double,
    val carbohydratesG: Double,
    val fatG: Double,
    val confidence: ConfidenceLevel,
    val insights: List<String>,
    val disclaimer: String
)

data class FoodEntry(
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
)

data class NutritionGoal(
    val id: Int = 1,
    val dailyCalorieGoal: Int = 2000,
    val dailyProteinGoal: Int = 150,
    val dailyCarbohydrateGoal: Int = 220,
    val dailyFatGoal: Int = 65,
    val updatedAt: Long = System.currentTimeMillis()
)

data class DailyNutritionSummary(
    val totalCalories: Int,
    val totalProtein: Double,
    val totalCarbohydrates: Double,
    val totalFat: Double,
    val remainingCalories: Int,
    val calorieProgress: Float,
    val proteinProgress: Float,
    val carbohydrateProgress: Float,
    val fatProgress: Float,
    val mealCount: Int
)
