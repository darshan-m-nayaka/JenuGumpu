package com.jenugumpu.app.data.local.dao

import androidx.room.*
import com.jenugumpu.app.data.local.entity.HarvestEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HarvestDao {

    @Query("SELECT * FROM harvest_entry ORDER BY date DESC")
    fun getAllHarvests(): Flow<List<HarvestEntryEntity>>

    @Query("SELECT * FROM harvest_entry WHERE memberId = :memberId ORDER BY date DESC")
    fun getHarvestsByMember(memberId: Long): Flow<List<HarvestEntryEntity>>

    @Query("SELECT * FROM harvest_entry WHERE id = :id")
    suspend fun getHarvestById(id: Long): HarvestEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHarvest(entity: HarvestEntryEntity): Long

    @Update
    suspend fun updateHarvest(entity: HarvestEntryEntity)

    @Delete
    suspend fun deleteHarvest(entity: HarvestEntryEntity)

    @Query("SELECT COALESCE(SUM(quantityKg), 0.0) FROM harvest_entry")
    suspend fun getTotalQuantity(): Double

    @Query("SELECT COUNT(*) FROM harvest_entry")
    suspend fun getCount(): Int

    @Query("SELECT * FROM harvest_entry WHERE floralSource = :source ORDER BY date DESC")
    fun getHarvestsBySource(source: String): Flow<List<HarvestEntryEntity>>
}
