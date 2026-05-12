package com.jenugumpu.app.data.repository

import com.jenugumpu.app.data.local.dao.ProfitDao
import com.jenugumpu.app.data.local.entity.ProfitCalculationEntity
import com.jenugumpu.app.domain.model.ProfitCalculation
import com.jenugumpu.app.domain.repository.ProfitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfitRepositoryImpl @Inject constructor(
    private val dao: ProfitDao
) : ProfitRepository {

    override fun getAllCalculations(): Flow<List<ProfitCalculation>> =
        dao.getAllCalculations().map { list -> list.map { it.toDomain() } }

    override suspend fun saveCalculation(calc: ProfitCalculation): Long =
        dao.insertCalculation(calc.toEntity())

    override suspend fun deleteCalculation(id: Long) = dao.deleteCalculation(id)

    // ─── Mappers ─────────────────────────────────────────────────────────────

    private fun ProfitCalculationEntity.toDomain() = ProfitCalculation(
        id = id,
        salePricePerKg = salePricePerKg,
        filteringCost = filteringCost,
        packagingCost = packagingCost,
        transportCost = transportCost,
        quantityKg = quantityKg,
        grossRevenue = grossRevenue,
        totalCost = totalCost,
        netProfit = netProfit,
        profitMarginPct = profitMarginPct,
        calculatedAt = calculatedAt
    )

    private fun ProfitCalculation.toEntity() = ProfitCalculationEntity(
        id = id,
        salePricePerKg = salePricePerKg,
        filteringCost = filteringCost,
        packagingCost = packagingCost,
        transportCost = transportCost,
        quantityKg = quantityKg,
        grossRevenue = grossRevenue,
        totalCost = totalCost,
        netProfit = netProfit,
        profitMarginPct = profitMarginPct,
        calculatedAt = calculatedAt
    )
}
