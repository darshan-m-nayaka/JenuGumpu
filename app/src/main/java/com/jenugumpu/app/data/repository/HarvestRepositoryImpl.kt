package com.jenugumpu.app.data.repository

import com.jenugumpu.app.data.local.dao.HarvestDao
import com.jenugumpu.app.data.local.entity.HarvestEntryEntity
import com.jenugumpu.app.domain.model.HarvestEntry
import com.jenugumpu.app.domain.repository.HarvestRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HarvestRepositoryImpl @Inject constructor(
    private val dao: HarvestDao
) : HarvestRepository {

    override fun getAllHarvests(): Flow<List<HarvestEntry>> =
        dao.getAllHarvests().map { list -> list.map { it.toDomain() } }

    override fun getHarvestsByMember(memberId: Long): Flow<List<HarvestEntry>> =
        dao.getHarvestsByMember(memberId).map { list -> list.map { it.toDomain() } }

    override suspend fun getHarvestById(id: Long): HarvestEntry? =
        dao.getHarvestById(id)?.toDomain()

    override suspend fun insertHarvest(entry: HarvestEntry): Long =
        dao.insertHarvest(entry.toEntity())

    override suspend fun updateHarvest(entry: HarvestEntry) =
        dao.updateHarvest(entry.toEntity())

    override suspend fun deleteHarvest(entry: HarvestEntry) =
        dao.deleteHarvest(entry.toEntity())

    override suspend fun getTotalQuantity(): Double =
        dao.getTotalQuantity()

    // ─── Mappers ─────────────────────────────────────────────────────────────

    private fun HarvestEntryEntity.toDomain() = HarvestEntry(
        id = id,
        memberId = memberId,
        date = date,
        latitude = latitude,
        longitude = longitude,
        quantityKg = quantityKg,
        floralSource = floralSource,
        notes = notes,
        createdAt = createdAt
    )

    private fun HarvestEntry.toEntity() = HarvestEntryEntity(
        id = id,
        memberId = memberId,
        date = date,
        latitude = latitude,
        longitude = longitude,
        quantityKg = quantityKg,
        floralSource = floralSource,
        notes = notes,
        createdAt = createdAt
    )
}
