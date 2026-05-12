package com.jenugumpu.app.domain.repository

import com.jenugumpu.app.domain.model.HoneyBatch
import kotlinx.coroutines.flow.Flow

interface BatchRepository {
    fun getAllBatches(): Flow<List<HoneyBatch>>
    suspend fun getBatchById(id: Long): HoneyBatch?
    suspend fun getBatchByCode(batchCode: String): HoneyBatch?
    suspend fun insertBatch(batch: HoneyBatch): Long
    suspend fun updateBatch(batch: HoneyBatch)
    suspend fun deleteBatch(batch: HoneyBatch)
    suspend fun generateBatchCode(): String
}
