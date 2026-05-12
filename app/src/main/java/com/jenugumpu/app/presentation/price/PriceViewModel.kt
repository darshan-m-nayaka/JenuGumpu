package com.jenugumpu.app.presentation.price

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenugumpu.app.domain.model.PriceRecord
import com.jenugumpu.app.domain.usecase.price.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PriceUiState(
    val prices: List<PriceRecord> = emptyList(),
    val trendPrices: List<PriceRecord> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val selectedFloralSource: String = "",
    val selectedCity: String = "",
    val hasSurgeAlert: Boolean = false
)

@HiltViewModel
class PriceViewModel @Inject constructor(
    private val getPricesUseCase: GetPricesUseCase,
    private val fetchLatestPricesUseCase: FetchLatestPricesUseCase,
    private val getPriceTrendUseCase: GetPriceTrendUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PriceUiState(isLoading = true))
    val uiState: StateFlow<PriceUiState> = _uiState.asStateFlow()
    private var pricesJob: Job? = null
    private var trendJob: Job? = null

    init {
        loadPrices()
        loadTrend()
        refreshPrices()
    }

    private fun loadPrices() {
        pricesJob?.cancel()
        pricesJob = viewModelScope.launch {
            getPricesUseCase(
                _uiState.value.selectedFloralSource,
                _uiState.value.selectedCity
            ).catch { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }.collect { prices ->
                _uiState.update {
                    it.copy(
                        prices = prices,
                        isLoading = false,
                        hasSurgeAlert = prices.any { p -> p.isPriceSurgeAlert }
                    )
                }
            }
        }
    }

    private fun loadTrend() {
        trendJob?.cancel()
        trendJob = viewModelScope.launch {
            getPriceTrendUseCase(_uiState.value.selectedFloralSource)
                .catch { }
                .collect { trend ->
                    _uiState.update { it.copy(trendPrices = trend) }
                }
        }
    }

    fun refreshPrices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            fetchLatestPricesUseCase(
                _uiState.value.selectedFloralSource,
                _uiState.value.selectedCity
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isRefreshing = false) }
                    loadPrices()
                    loadTrend()
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isRefreshing = false, errorMessage = "Failed to refresh: ${e.message}")
                    }
                    loadPrices()
                    loadTrend()
                }
            )
        }
    }

    fun applyFilter(floralSource: String, city: String) {
        _uiState.update {
            it.copy(selectedFloralSource = floralSource, selectedCity = city)
        }
        refreshPrices()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
