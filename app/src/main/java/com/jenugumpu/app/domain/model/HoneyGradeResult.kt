package com.jenugumpu.app.domain.model

data class HoneyGradeResult(
    val grade: String,       // A, B, or C
    val color: String,
    val moistureEstimate: Double,
    val advice: String,
    val isOfflineFallback: Boolean = false
)
