package com.jenugumpu.app.presentation.profit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenugumpu.app.domain.model.ProfitCalculation
import com.jenugumpu.app.domain.usecase.profit.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfitUiState(
    val calculations: List<ProfitCalculation> = emptyList(),
    val currentCalculation: ProfitCalculation? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class ProfitViewModel @Inject constructor(
    private val calculateProfitUseCase: CalculateProfitUseCase,
    private val getProfitHistoryUseCase: GetProfitHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfitUiState())
    val uiState: StateFlow<ProfitUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            getProfitHistoryUseCase()
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message) } }
                .collect { calcs ->
                    _uiState.update { it.copy(calculations = calcs) }
                }
        }
    }

    fun calculate(
        salePricePerKg: Double,
        filteringCost: Double,
        packagingCost: Double,
        transportCost: Double,
        quantityKg: Double
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            calculateProfitUseCase(
                salePricePerKg, filteringCost, packagingCost, transportCost, quantityKg
            ).fold(
                onSuccess = { result ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentCalculation = result,
                            successMessage = "Calculation saved"
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message)
                    }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
