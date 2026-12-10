package com.macrofit.app

import com.macrofit.app.domain.NutritionCalculator
import com.macrofit.app.model.FoodEntry
import com.macrofit.app.model.NutritionGoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class NutritionCalculatorTest {

    private val defaultGoal = NutritionGoal(
        dailyCalorieGoal = 2000,
        dailyProteinGoal = 150,
        dailyCarbohydrateGoal = 200,
        dailyFatGoal = 65
    )

    @Test
    fun calculatesTotalsRemainingAndProgressCorrectly() {
        val entries = listOf(
            sampleEntry(id = 1, cal = 540, pro = 38.0, carb = 48.0, fat = 20.0),
            sampleEntry(id = 2, cal = 660, pro = 42.0, carb = 52.0, fat = 12.5)
        )

        val summary = NutritionCalculator.calculateDailySummary(entries, defaultGoal)

        assertEquals(1200, summary.totalCalories)
        assertEquals(80.0, summary.totalProtein, 0.01)
        assertEquals(100.0, summary.totalCarbohydrates, 0.01)
        assertEquals(32.5, summary.totalFat, 0.01)
        assertEquals(800, summary.remainingCalories)
        assertEquals(0.6f, summary.calorieProgress, 0.01f)
        assertEquals(0.5f, summary.carbohydrateProgress, 0.01f)
        assertEquals(2, summary.mealCount)
    }

    @Test
    fun deduplicatesRepeatedEntryIds() {
        val dup = sampleEntry(id = 42, cal = 500, pro = 30.0, carb = 50.0, fat = 15.0)
        val summary = NutritionCalculator.calculateDailySummary(listOf(dup, dup), defaultGoal)

        assertEquals(500, summary.totalCalories)
        assertEquals(1, summary.mealCount)
    }

    @Test
    fun clampsProgressAtOneWhenGoalExceeded() {
        val bigMeal = sampleEntry(id = 1, cal = 2500, pro = 200.0, carb = 300.0, fat = 100.0)
        val summary = NutritionCalculator.calculateDailySummary(listOf(bigMeal), defaultGoal)

        assertEquals(-500, summary.remainingCalories)
        assertEquals(1.0f, summary.calorieProgress, 0.001f)
        assertEquals(1.0f, summary.proteinProgress, 0.001f)
    }

    @Test
    fun todayBoundsSpanFullLocalDay() {
        val (start, end) = NutritionCalculator.todayBoundsMillis(
            date = LocalDate.of(2026, 12, 10),
            zoneId = ZoneId.of("UTC")
        )
        assertTrue(end > start)
        assertEquals(86_399_999L, end - start)
    }

    private fun sampleEntry(
        id: Long,
        cal: Int,
        pro: Double,
        carb: Double,
        fat: Double
    ) = FoodEntry(
        id = id,
        foodName = "Meal $id",
        description = "Desc",
        imagePath = "",
        estimatedServingSize = "1 bowl",
        calories = cal,
        protein = pro,
        carbohydrates = carb,
        fat = fat,
        confidence = "High",
        insights = emptyList(),
        scannedAt = 1_700_000_000_000L
    )
}
