package com.jenugumpu.app.domain.repository

import com.jenugumpu.app.domain.model.PriceRecord
import kotlinx.coroutines.flow.Flow

interface PriceRepository {
    fun getPriceRecords(): Flow<List<PriceRecord>>
    suspend fun fetchAndCachePrices(floralSource: String, city: String): Result<List<PriceRecord>>
    fun getPricesByFilter(floralSource: String, city: String): Flow<List<PriceRecord>>
    suspend fun getLatestPrice(floralSource: String, city: String): PriceRecord?
    fun getLast7DaysPrices(floralSource: String): Flow<List<PriceRecord>>
}
