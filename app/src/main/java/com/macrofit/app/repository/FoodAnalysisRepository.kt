package com.macrofit.app.repository

import android.content.Context
import android.net.Uri
import com.macrofit.app.BuildConfig
import com.macrofit.app.model.FoodAnalysisResult
import com.macrofit.app.network.ConnectivityChecker
import com.macrofit.app.network.GeminiApiService
import com.macrofit.app.network.GeminiContent
import com.macrofit.app.network.GeminiGenerateRequest
import com.macrofit.app.network.GeminiGenerationConfig
import com.macrofit.app.network.GeminiInlineData
import com.macrofit.app.network.GeminiPart
import com.macrofit.app.network.GeminiResponseParser
import com.macrofit.app.utils.ImageProcessor
import com.macrofit.app.utils.ImageValidationError
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.net.SocketTimeoutException

sealed class AnalysisFailure(message: String) : Exception(message) {
    class Offline : AnalysisFailure("Live AI analysis needs an internet connection. Reconnect and try again.")
    class MissingApiKey : AnalysisFailure(
        "Gemini API key is not configured. Add GEMINI_API_KEY to local.properties and rebuild the app."
    )
    class UnsupportedImage(reason: String) : AnalysisFailure(reason)
    class Timeout : AnalysisFailure("The Gemini request timed out. Please check your connection and try again.")
    class RateLimited : AnalysisFailure("Gemini API rate limit reached. Wait a moment and try again.")
    class ApiError(reason: String) : AnalysisFailure(reason)
}

class FoodAnalysisRepository(
    private val context: Context,
    private val apiService: GeminiApiService,
    private val connectivityChecker: ConnectivityChecker
) {

    suspend fun analyzeFoodImage(imageUri: Uri): Result<FoodAnalysisResult> {
        if (!connectivityChecker.isOnline()) {
            return Result.failure(AnalysisFailure.Offline())
        }

        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isEmpty()) {
            return Result.failure(AnalysisFailure.MissingApiKey())
        }

        val processed = ImageProcessor.prepareForGemini(context, imageUri).getOrElse { err ->
            val msg = err.message ?: "This image could not be processed."
            return Result.failure(
                if (err is ImageValidationError) AnalysisFailure.UnsupportedImage(msg)
                else AnalysisFailure.UnsupportedImage(msg)
            )
        }

        return try {
            val request = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(
                                inlineData = GeminiInlineData(
                                    mimeType = "image/jpeg",
                                    data = processed.base64Jpeg
                                )
                            ),
                            GeminiPart(text = MACROFIT_FOOD_PROMPT)
                        )
                    )
                ),
                generationConfig = GeminiGenerationConfig(
                    responseMimeType = "application/json",
                    temperature = 0.2
                )
            )

            val configuredModel = BuildConfig.GEMINI_MODEL
                .trim()
                .removePrefix("models/")
                .ifBlank { "gemini-3.5-flash-lite" }

            val response = apiService.generateContent(
                model = configuredModel,
                apiKey = apiKey,
                request = request
            )

            if (!response.isSuccessful) {
                return when (response.code()) {
                    429 -> Result.failure(AnalysisFailure.RateLimited())
                    401, 403 -> Result.failure(
                        AnalysisFailure.ApiError("Gemini API authentication failed (HTTP ${response.code()}). Verify your GEMINI_API_KEY.")
                    )
                    else -> Result.failure(
                        AnalysisFailure.ApiError("Gemini API request failed (HTTP ${response.code()}). Please try again.")
                    )
                }
            }

            val rawJson = response.body()
                ?.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull { !it.text.isNullOrBlank() }
                ?.text

            GeminiResponseParser.parse(rawJson).fold(
                onSuccess = { Result.success(it) },
                onFailure = { parseErr ->
                    Result.failure(
                        AnalysisFailure.ApiError(
                            "Gemini returned an unexpected format (${parseErr.message ?: "invalid response"}). Please retry."
                        )
                    )
                }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: SocketTimeoutException) {
            Result.failure(AnalysisFailure.Timeout())
        } catch (_: IOException) {
            Result.failure(AnalysisFailure.Offline())
        } catch (e: Exception) {
            Result.failure(AnalysisFailure.ApiError(e.message ?: "Unexpected error during analysis."))
        }
    }

    companion object {
        val MACROFIT_FOOD_PROMPT = """
            You are MacroFit, a food recognition and nutrition estimation assistant for gym-goers.

            Analyze the supplied food image.

            Identify the visible food, estimate its serving size, calories, protein, carbohydrates, and fat.
            Provide useful nutrition insights for people who want to manage their fitness and nutrition.

            Rules:
            - Analyze only what is reasonably visible in the image.
            - Do not invent hidden ingredients or exact laboratory measurements.
            - If the image is unclear or portion/food identity is uncertain, set "status" to "uncertain" and "confidence" to "low".
            - If no recognizable food is present, set "status" to "no_food_detected" and numeric macros to 0.
            - Clearly state that all nutritional values are estimates.
            - Return valid JSON only matching this exact schema:
            {
              "status": "success" | "uncertain" | "no_food_detected",
              "food_name": "string",
              "description": "short description of visible food",
              "estimated_serving_size": "e.g. 1 bowl · approx. 350 g",
              "calories_kcal": 0,
              "protein_g": 0,
              "carbohydrates_g": 0,
              "fat_g": 0,
              "confidence": "high" | "medium" | "low",
              "insights": ["Nutrition insight", "Fitness-related insight"],
              "disclaimer": "Nutrition values are AI-generated estimates and may vary depending on portion size, ingredients, and preparation."
            }
        """.trimIndent()
    }
}
