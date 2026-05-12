package com.jenugumpu.app.domain.repository

import com.jenugumpu.app.domain.model.ProfitCalculation
import kotlinx.coroutines.flow.Flow

interface ProfitRepository {
    fun getAllCalculations(): Flow<List<ProfitCalculation>>
    suspend fun saveCalculation(calc: ProfitCalculation): Long
    suspend fun deleteCalculation(id: Long)
}
