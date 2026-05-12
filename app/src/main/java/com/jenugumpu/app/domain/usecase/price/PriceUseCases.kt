package com.jenugumpu.app.domain.usecase.price

import com.jenugumpu.app.domain.model.PriceRecord
import com.jenugumpu.app.domain.repository.PriceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPricesUseCase @Inject constructor(
    private val repository: PriceRepository
) {
    operator fun invoke(floralSource: String = "", city: String = ""): Flow<List<PriceRecord>> {
        return if (floralSource.isBlank() && city.isBlank()) {
            repository.getPriceRecords()
        } else {
            repository.getPricesByFilter(floralSource, city)
        }
    }
}

class FetchLatestPricesUseCase @Inject constructor(
    private val repository: PriceRepository
) {
    suspend operator fun invoke(floralSource: String, city: String): Result<List<PriceRecord>> =
        repository.fetchAndCachePrices(floralSource, city)
}

class GetPriceTrendUseCase @Inject constructor(
    private val repository: PriceRepository
) {
    operator fun invoke(floralSource: String): Flow<List<PriceRecord>> =
        repository.getLast7DaysPrices(floralSource)
}
