package com.jenugumpu.app.data.local.dao

import androidx.room.*
import com.jenugumpu.app.data.local.entity.HoneyBatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BatchDao {

    @Query("SELECT * FROM honey_batch ORDER BY id DESC")
    fun getAllBatches(): Flow<List<HoneyBatchEntity>>

    @Query("SELECT * FROM honey_batch WHERE id = :id")
    suspend fun getBatchById(id: Long): HoneyBatchEntity?

    @Query("SELECT * FROM honey_batch WHERE batchCode = :code")
    suspend fun getBatchByCode(code: String): HoneyBatchEntity?

    @Query("SELECT COUNT(*) FROM honey_batch WHERE batchCode LIKE :prefix || '%'")
    suspend fun countBatchesWithPrefix(prefix: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(entity: HoneyBatchEntity): Long

    @Update
    suspend fun updateBatch(entity: HoneyBatchEntity)

    @Delete
    suspend fun deleteBatch(entity: HoneyBatchEntity)

    @Query("SELECT * FROM honey_batch WHERE harvestId = :harvestId")
    suspend fun getBatchForHarvest(harvestId: Long): HoneyBatchEntity?
}
