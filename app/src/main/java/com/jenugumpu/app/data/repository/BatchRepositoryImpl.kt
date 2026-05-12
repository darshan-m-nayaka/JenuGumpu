package com.jenugumpu.app.data.repository

import com.jenugumpu.app.data.local.dao.BatchDao
import com.jenugumpu.app.data.local.entity.HoneyBatchEntity
import com.jenugumpu.app.domain.model.HoneyBatch
import com.jenugumpu.app.domain.repository.BatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatchRepositoryImpl @Inject constructor(
    private val dao: BatchDao
) : BatchRepository {

    override fun getAllBatches(): Flow<List<HoneyBatch>> =
        dao.getAllBatches().map { list -> list.map { it.toDomain() } }

    override suspend fun getBatchById(id: Long): HoneyBatch? =
        dao.getBatchById(id)?.toDomain()

    override suspend fun getBatchByCode(batchCode: String): HoneyBatch? =
        dao.getBatchByCode(batchCode)?.toDomain()

    override suspend fun insertBatch(batch: HoneyBatch): Long =
        dao.insertBatch(batch.toEntity())

    override suspend fun updateBatch(batch: HoneyBatch) =
        dao.updateBatch(batch.toEntity())

    override suspend fun deleteBatch(batch: HoneyBatch) =
        dao.deleteBatch(batch.toEntity())

    override suspend fun generateBatchCode(): String {
        val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val prefix = "JG$dateStr"
        val count = dao.countBatchesWithPrefix(prefix)
        val seq = String.format("%03d", count + 1)
        return "$prefix-$seq"
    }

    // ─── Mappers ─────────────────────────────────────────────────────────────

    private fun HoneyBatchEntity.toDomain() = HoneyBatch(
        id = id,
        batchCode = batchCode,
        harvestId = harvestId,
        grade = grade,
        colorName = colorName,
        moisturePct = moisturePct,
        qrPath = qrPath,
        advice = advice
    )

    private fun HoneyBatch.toEntity() = HoneyBatchEntity(
        id = id,
        batchCode = batchCode,
        harvestId = harvestId,
        grade = grade,
        colorName = colorName,
        moisturePct = moisturePct,
        qrPath = qrPath,
        advice = advice
    )
}
