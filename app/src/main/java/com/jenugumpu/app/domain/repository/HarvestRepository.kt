package com.jenugumpu.app.domain.repository

import com.jenugumpu.app.domain.model.HarvestEntry
import kotlinx.coroutines.flow.Flow

interface HarvestRepository {
    fun getAllHarvests(): Flow<List<HarvestEntry>>
    fun getHarvestsByMember(memberId: Long): Flow<List<HarvestEntry>>
    suspend fun getHarvestById(id: Long): HarvestEntry?
    suspend fun insertHarvest(entry: HarvestEntry): Long
    suspend fun updateHarvest(entry: HarvestEntry)
    suspend fun deleteHarvest(entry: HarvestEntry)
    suspend fun getTotalQuantity(): Double
}
