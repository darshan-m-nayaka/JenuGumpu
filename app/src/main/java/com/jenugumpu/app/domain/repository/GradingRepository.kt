package com.jenugumpu.app.domain.repository

import com.jenugumpu.app.domain.model.HoneyGradeResult

interface GradingRepository {
    suspend fun gradeHoneyImage(base64Image: String): Result<HoneyGradeResult>
    fun offlineFallbackGrade(dominantColor: String): HoneyGradeResult
}
