package com.jenugumpu.app.presentation.batch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenugumpu.app.domain.model.HoneyBatch
import com.jenugumpu.app.domain.usecase.batch.*
import com.jenugumpu.app.domain.usecase.harvest.GetAllHarvestsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BatchUiState(
    val batches: List<HoneyBatch> = emptyList(),
    val isLoading: Boolean = false,
    val currentBatch: HoneyBatch? = null,
    val scannedBatch: HoneyBatch? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class BatchViewModel @Inject constructor(
    private val getAllBatchesUseCase: GetAllBatchesUseCase,
    private val createBatchUseCase: CreateBatchUseCase,
    private val getBatchByCodeUseCase: GetBatchByCodeUseCase,
    private val deleteBatchUseCase: DeleteBatchUseCase,
    private val getAllHarvestsUseCase: GetAllHarvestsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BatchUiState(isLoading = true))
    val uiState: StateFlow<BatchUiState> = _uiState.asStateFlow()

    private var syncDone = false

    init {
        loadBatches()
    }

    private fun loadBatches() {
        viewModelScope.launch {
            getAllBatchesUseCase()
                .catch { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
                .collect { batches ->
                    _uiState.update { it.copy(batches = batches, isLoading = false) }
                    if (!syncDone) {
                        syncDone = true
                        syncHarvestsToBatches(batches)
                    }
                }
        }
    }

    private suspend fun syncHarvestsToBatches(existingBatches: List<HoneyBatch>) {
        val existingHarvestIds = existingBatches.map { it.harvestId }.toSet()
        getAllHarvestsUseCase().first().forEach { harvest ->
            if (harvest.id > 0 && harvest.id !in existingHarvestIds) {
                val autoBatch = HoneyBatch(
                    batchCode = "",
                    harvestId = harvest.id,
                    grade = "B",
                    colorName = harvest.floralSource.ifBlank { "Natural" },
                    moisturePct = 18.0,
                    advice = "Auto-generated from harvest entry"
                )
                createBatchUseCase(autoBatch)
                    .onSuccess { createdBatch ->
                        _uiState.update { it.copy(currentBatch = createdBatch) }
                    }
                    .onFailure { e ->
                        _uiState.update { it.copy(errorMessage = e.message) }
                    }
            }
        }
    }

    fun createBatch(
        harvestId: Long,
        grade: String,
        colorName: String,
        moisturePct: Double,
        advice: String
    ) {
        viewModelScope.launch {
            val batch = HoneyBatch(
                batchCode = "",
                harvestId = harvestId,
                grade = grade,
                colorName = colorName,
                moisturePct = moisturePct,
                advice = advice
            )
            createBatchUseCase(batch).fold(
                onSuccess = { createdBatch ->
                    _uiState.update {
                        it.copy(
                            currentBatch = createdBatch,
                            successMessage = "Batch created successfully"
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
            )
        }
    }

    fun lookupBatchByQr(qrContent: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val batch = getBatchByCodeUseCase(qrContent)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    scannedBatch = batch,
                    errorMessage = if (batch == null) "Batch not found: $qrContent" else null
                )
            }
        }
    }

    fun deleteBatch(batch: HoneyBatch) {
        viewModelScope.launch {
            deleteBatchUseCase(batch).fold(
                onSuccess = { _uiState.update { it.copy(successMessage = "Batch deleted") } },
                onFailure = { e -> _uiState.update { it.copy(errorMessage = e.message) } }
            )
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(errorMessage = null, successMessage = null, scannedBatch = null)
        }
    }
}
