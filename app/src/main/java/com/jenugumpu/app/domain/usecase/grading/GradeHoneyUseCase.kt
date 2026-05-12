package com.jenugumpu.app.domain.usecase.grading

import com.jenugumpu.app.domain.model.HoneyGradeResult
import com.jenugumpu.app.domain.repository.GradingRepository
import javax.inject.Inject

class GradeHoneyUseCase @Inject constructor(
    private val repository: GradingRepository
) {
    suspend operator fun invoke(base64Image: String, isOnline: Boolean): Result<HoneyGradeResult> {
        return if (isOnline) {
            repository.gradeHoneyImage(base64Image)
        } else {
            Result.success(repository.offlineFallbackGrade("amber"))
        }
    }
}
