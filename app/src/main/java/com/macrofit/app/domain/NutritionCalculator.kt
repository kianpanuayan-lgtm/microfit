package com.macrofit.app.domain

import com.macrofit.app.model.DailyNutritionSummary
import com.macrofit.app.model.FoodEntry
import com.macrofit.app.model.NutritionGoal
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

object NutritionCalculator {

    fun calculateDailySummary(
        entries: List<FoodEntry>,
        goal: NutritionGoal
    ): DailyNutritionSummary {
        // Deduplicate by non-zero ID to avoid accidental double counting.
        val uniqueEntries = entries.distinctBy { if (it.id != 0L) it.id else System.identityHashCode(it).toLong() }

        val totalCalories = uniqueEntries.sumOf { it.calories.coerceAtLeast(0) }
        val totalProtein = uniqueEntries.sumOf { it.protein.coerceAtLeast(0.0) }
        val totalCarbs = uniqueEntries.sumOf { it.carbohydrates.coerceAtLeast(0.0) }
        val totalFat = uniqueEntries.sumOf { it.fat.coerceAtLeast(0.0) }

        val remainingCalories = goal.dailyCalorieGoal - totalCalories

        return DailyNutritionSummary(
            totalCalories = totalCalories,
            totalProtein = roundOneDecimal(totalProtein),
            totalCarbohydrates = roundOneDecimal(totalCarbs),
            totalFat = roundOneDecimal(totalFat),
            remainingCalories = remainingCalories,
            calorieProgress = safeProgress(totalCalories.toDouble(), goal.dailyCalorieGoal.toDouble()),
            proteinProgress = safeProgress(totalProtein, goal.dailyProteinGoal.toDouble()),
            carbohydrateProgress = safeProgress(totalCarbs, goal.dailyCarbohydrateGoal.toDouble()),
            fatProgress = safeProgress(totalFat, goal.dailyFatGoal.toDouble()),
            mealCount = uniqueEntries.size
        )
    }

    fun todayBoundsMillis(
        date: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, Long> {
        val start = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L
        return start to end
    }

    private fun safeProgress(consumed: Double, target: Double): Float {
        if (target <= 0.0) return 0f
        return (consumed / target).toFloat().coerceIn(0f, 1f)
    }

    private fun roundOneDecimal(value: Double): Double = (value * 10.0).roundToInt() / 10.0
}
