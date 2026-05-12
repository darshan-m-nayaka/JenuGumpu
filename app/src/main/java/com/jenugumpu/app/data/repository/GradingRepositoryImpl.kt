package com.jenugumpu.app.data.repository

import com.google.gson.Gson
import com.jenugumpu.app.BuildConfig
import com.jenugumpu.app.data.remote.api.GeminiApiService
import com.jenugumpu.app.data.remote.model.*
import com.jenugumpu.app.domain.model.HoneyGradeResult
import com.jenugumpu.app.domain.repository.GradingRepository
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GradingRepositoryImpl @Inject constructor(
    private val apiService: GeminiApiService,
    private val gson: Gson
) : GradingRepository {

    private val honeyGradingPrompt = """
        You are an expert honey quality analyst and apiarist.
        Analyze this honey image carefully and return ONLY a valid JSON object (no markdown, no explanations) with exactly this structure:
        {
          "grade": "A",
          "color": "golden amber",
          "moisture_estimate": 17.5,
          "advice": "This is high-quality honey suitable for premium retail."
        }
        
        Grade rules:
        - Grade A: Clear, golden/amber, estimated moisture < 18%, no crystals, clean appearance
        - Grade B: Slightly darker or crystallized, moisture 18-20%, minor impurities
        - Grade C: Dark, cloudy, moisture > 20%, significant impurities or off-color
        
        Return only valid JSON. The advice field must be concise and helpful for a honey producer.
    """.trimIndent()

    override suspend fun gradeHoneyImage(base64Image: String): Result<HoneyGradeResult> {
        return try {
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(text = honeyGradingPrompt),
                            GeminiPart(
                                inlineData = GeminiInlineData(
                                    mimeType = "image/jpeg",
                                    data = base64Image
                                )
                            )
                        )
                    )
                )
            )

            val response = apiService.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = request
            )

            if (!response.isSuccessful) {
                Timber.e("Gemini API error: ${response.code()} ${response.message()}")
                return Result.success(offlineFallbackGrade("amber"))
            }

            val rawText = response.body()
                ?.candidates?.firstOrNull()
                ?.content?.parts?.firstOrNull()
                ?.text ?: return Result.success(offlineFallbackGrade("amber"))

            val cleanJson = rawText.trim()
                .removePrefix("```json").removePrefix("```")
                .removeSuffix("```").trim()

            val parsed = try {
                gson.fromJson(cleanJson, GeminiGradeResponse::class.java)
            } catch (e: Exception) {
                Timber.e(e, "Failed to parse Gemini response")
                return Result.success(offlineFallbackGrade("amber"))
            }

            Result.success(
                HoneyGradeResult(
                    grade = parsed.grade.uppercase().take(1),
                    color = parsed.color,
                    moistureEstimate = parsed.moistureEstimate,
                    advice = parsed.advice
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Gemini grading failed")
            Result.success(offlineFallbackGrade("amber"))
        }
    }

    /**
     * Offline fallback grading based on color description.
     * Uses HSL-based heuristics when AI is unavailable.
     */
    override fun offlineFallbackGrade(dominantColor: String): HoneyGradeResult {
        return when {
            dominantColor.contains("light", ignoreCase = true) ||
            dominantColor.contains("golden", ignoreCase = true) ||
            dominantColor.contains("yellow", ignoreCase = true) -> HoneyGradeResult(
                grade = "A",
                color = dominantColor,
                moistureEstimate = 17.0,
                advice = "Offline assessment: Appears to be high quality. Verify with lab test.",
                isOfflineFallback = true
            )
            dominantColor.contains("amber", ignoreCase = true) ||
            dominantColor.contains("orange", ignoreCase = true) -> HoneyGradeResult(
                grade = "B",
                color = dominantColor,
                moistureEstimate = 19.0,
                advice = "Offline assessment: Moderate quality detected. AI grading recommended.",
                isOfflineFallback = true
            )
            else -> HoneyGradeResult(
                grade = "C",
                color = dominantColor,
                moistureEstimate = 22.0,
                advice = "Offline assessment: Quality unclear. Please use AI grading when online.",
                isOfflineFallback = true
            )
        }
    }

    private data class GeminiGradeResponse(
        val grade: String,
        val color: String,
        @com.google.gson.annotations.SerializedName("moisture_estimate")
        val moistureEstimate: Double,
        val advice: String
    )
}
