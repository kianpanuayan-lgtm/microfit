package com.macrofit.app

import com.macrofit.app.model.AnalysisStatus
import com.macrofit.app.model.ConfidenceLevel
import com.macrofit.app.network.GeminiResponseParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiResponseParserTest {

    @Test
    fun parsesValidStructuredJson() {
        val json = """
            {
              "status": "success",
              "food_name": "Grilled Chicken Rice Bowl",
              "description": "Grilled chicken breast over steamed rice with broccoli.",
              "estimated_serving_size": "1 bowl · approx. 380 g",
              "calories_kcal": 542,
              "protein_g": 41.5,
              "carbohydrates_g": 49.0,
              "fat_g": 16.2,
              "confidence": "high",
              "insights": ["High protein supports post-workout recovery."],
              "disclaimer": "Nutrition values are estimates."
            }
        """.trimIndent()

        val result = GeminiResponseParser.parse(json)
        assertTrue(result.isSuccess)
        val data = result.getOrThrow()
        assertEquals(AnalysisStatus.SUCCESS, data.status)
        assertEquals("Grilled Chicken Rice Bowl", data.foodName)
        assertEquals(542, data.caloriesKcal)
        assertEquals(41.5, data.proteinG, 0.01)
        assertEquals(ConfidenceLevel.HIGH, data.confidence)
    }

    @Test
    fun stripsMarkdownFencesAndParsesUncertainStatus() {
        val fenced = """
            ```json
            {
              "status": "uncertain",
              "food_name": "Mixed Stew",
              "description": "Partially obscured bowl.",
              "estimated_serving_size": "1 bowl",
              "calories_kcal": 410,
              "protein_g": 22,
              "carbohydrates_g": 35,
              "fat_g": 18,
              "confidence": "low",
              "insights": ["Portion size is unclear from this angle."]
            }
            ```
        """.trimIndent()

        val data = GeminiResponseParser.parse(fenced).getOrThrow()
        assertEquals(AnalysisStatus.UNCERTAIN, data.status)
        assertEquals(ConfidenceLevel.LOW, data.confidence)
    }

    @Test
    fun handlesNoFoodDetected() {
        val json = """
            {
              "status": "no_food_detected",
              "food_name": "",
              "description": "Only a laptop keyboard is visible.",
              "calories_kcal": 0,
              "protein_g": 0,
              "carbohydrates_g": 0,
              "fat_g": 0
            }
        """.trimIndent()

        val data = GeminiResponseParser.parse(json).getOrThrow()
        assertEquals(AnalysisStatus.NO_FOOD_DETECTED, data.status)
        assertEquals(0, data.caloriesKcal)
    }

    @Test
    fun rejectsMalformedJsonAndNegativeNumbers() {
        assertTrue(GeminiResponseParser.parse("{not valid json").isFailure)
        val negativeCalories = """
            {
              "status": "success",
              "food_name": "Banana",
              "calories_kcal": -50,
              "protein_g": 1,
              "carbohydrates_g": 25,
              "fat_g": 0
            }
        """.trimIndent()
        assertTrue(GeminiResponseParser.parse(negativeCalories).isFailure)
    }
}
