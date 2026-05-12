package com.jenugumpu.app.data.remote.model

import com.google.gson.annotations.SerializedName

// ─── Gemini Request ─────────────────────────────────────────────────────────

data class GeminiRequest(
    val contents: List<GeminiContent>
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String? = null,
    @SerializedName("inline_data") val inlineData: GeminiInlineData? = null
)

data class GeminiInlineData(
    @SerializedName("mime_type") val mimeType: String,
    val data: String  // Base64 encoded image
)

// ─── Gemini Response ─────────────────────────────────────────────────────────

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    val content: GeminiResponseContent?
)

data class GeminiResponseContent(
    val parts: List<GeminiResponsePart>?
)

data class GeminiResponsePart(
    val text: String?
)

// ─── Price API Response ───────────────────────────────────────────────────────

data class PriceApiResponse(
    val status: String?,
    val total: Int?,
    val records: List<PriceRecord>?
)

data class PriceRecord(
    val state: String?,
    val district: String?,
    val market: String?,
    val commodity: String?,
    @SerializedName("min_price") val minPrice: String?,
    @SerializedName("max_price") val maxPrice: String?,
    @SerializedName("modal_price") val modalPrice: String?,
    val variety: String?,
    @SerializedName("arrival_date") val arrivalDate: String?
)
