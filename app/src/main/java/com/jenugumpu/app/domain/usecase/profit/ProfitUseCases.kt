package com.jenugumpu.app.domain.usecase.profit

import com.jenugumpu.app.domain.model.ProfitCalculation
import com.jenugumpu.app.domain.repository.ProfitRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CalculateProfitUseCase @Inject constructor(
    private val repository: ProfitRepository
) {
    suspend operator fun invoke(
        salePricePerKg: Double,
        filteringCost: Double,
        packagingCost: Double,
        transportCost: Double,
        quantityKg: Double
    ): Result<ProfitCalculation> {
        return try {
            require(salePricePerKg >= 0) { "Sale price cannot be negative" }
            require(quantityKg > 0) { "Quantity must be positive" }
            val calc = ProfitCalculation(
                salePricePerKg = salePricePerKg,
                filteringCost = filteringCost,
                packagingCost = packagingCost,
                transportCost = transportCost,
                quantityKg = quantityKg
            )
            val id = repository.saveCalculation(calc)
            Result.success(calc.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class GetProfitHistoryUseCase @Inject constructor(
    private val repository: ProfitRepository
) {
    operator fun invoke(): Flow<List<ProfitCalculation>> = repository.getAllCalculations()
}
