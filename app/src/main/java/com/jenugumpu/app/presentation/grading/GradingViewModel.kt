package com.jenugumpu.app.presentation.grading

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenugumpu.app.domain.model.HoneyGradeResult
import com.jenugumpu.app.domain.usecase.grading.GradeHoneyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject

data class GradingUiState(
    val isLoading: Boolean = false,
    val capturedBitmap: Bitmap? = null,
    val gradeResult: HoneyGradeResult? = null,
    val errorMessage: String? = null,
    val isOfflineMode: Boolean = false
)

@HiltViewModel
class GradingViewModel @Inject constructor(
    private val gradeHoneyUseCase: GradeHoneyUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GradingUiState())
    val uiState: StateFlow<GradingUiState> = _uiState.asStateFlow()

    fun setCapturedBitmap(bitmap: Bitmap) {
        _uiState.update { it.copy(capturedBitmap = bitmap, gradeResult = null) }
    }

    fun analyzeImage(isOnline: Boolean) {
        val bitmap = _uiState.value.capturedBitmap ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val base64 = bitmapToBase64(bitmap)
                gradeHoneyUseCase(base64, isOnline).fold(
                    onSuccess = { result ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                gradeResult = result,
                                isOfflineMode = !isOnline
                            )
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Analysis failed: ${e.message}"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Image processing error: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Compresses bitmap and converts to Base64.
     * Target: < 512KB compressed size.
     */
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        var quality = 85
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)

        // Reduce quality until size < 512KB
        while (outputStream.size() > 512 * 1024 && quality > 20) {
            outputStream.reset()
            quality -= 10
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        }

        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    fun resetState() {
        _uiState.update { GradingUiState() }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
