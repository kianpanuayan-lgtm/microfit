package com.macrofit.app.network

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class GeminiGenerateRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String? = null,
    val inlineData: GeminiInlineData? = null
)

data class GeminiInlineData(
    val mimeType: String,
    val data: String
)

data class GeminiGenerationConfig(
    val responseMimeType: String = "application/json",
    val temperature: Double = 0.2
)

data class GeminiGenerateResponse(
    val candidates: List<GeminiCandidate>? = null,
    val error: GeminiApiErrorBody? = null
)

data class GeminiCandidate(
    val content: GeminiResponseContent? = null,
    val finishReason: String? = null
)

data class GeminiResponseContent(
    val parts: List<GeminiResponsePart>? = null
)

data class GeminiResponsePart(
    val text: String? = null
)

data class GeminiApiErrorBody(
    val code: Int? = null,
    val message: String? = null,
    val status: String? = null
)

data class GeminiFoodPayload(
    @SerializedName("status") val status: String? = null,
    @SerializedName("food_name") val foodName: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("estimated_serving_size") val estimatedServingSize: String? = null,
    @SerializedName("calories_kcal") val caloriesKcal: Double? = null,
    @SerializedName("protein_g") val proteinG: Double? = null,
    @SerializedName("carbohydrates_g") val carbohydratesG: Double? = null,
    @SerializedName("fat_g") val fatG: Double? = null,
    @SerializedName("confidence") val confidence: String? = null,
    @SerializedName("insights") val insights: List<String>? = null,
    @SerializedName("disclaimer") val disclaimer: String? = null
)

interface GeminiApiService {

    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Header("x-goog-api-key") apiKey: String,
        @Body request: GeminiGenerateRequest
    ): Response<GeminiGenerateResponse>

    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/"

        fun create(): GeminiApiService {
            // Do not attach HTTP body/header logging interceptors so API keys are never exposed in logs.
            val client = OkHttpClient.Builder()
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .writeTimeout(35, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(GeminiApiService::class.java)
        }
    }
}
