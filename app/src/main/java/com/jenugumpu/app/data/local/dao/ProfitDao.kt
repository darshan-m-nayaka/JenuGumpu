package com.jenugumpu.app.data.local.dao

import androidx.room.*
import com.jenugumpu.app.data.local.entity.ProfitCalculationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfitDao {

    @Query("SELECT * FROM profit_calculation ORDER BY calculatedAt DESC")
    fun getAllCalculations(): Flow<List<ProfitCalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(entity: ProfitCalculationEntity): Long

    @Query("DELETE FROM profit_calculation WHERE id = :id")
    suspend fun deleteCalculation(id: Long)

    @Query("SELECT COUNT(*) FROM profit_calculation")
    suspend fun getCount(): Int
}
