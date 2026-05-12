package com.jenugumpu.app.data.local.dao

import androidx.room.*
import com.jenugumpu.app.data.local.entity.PriceRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PriceDao {

    @Query("SELECT * FROM price_record ORDER BY fetchedAt DESC")
    fun getAllPrices(): Flow<List<PriceRecordEntity>>

    @Query("""
        SELECT * FROM price_record 
        WHERE (:floralSource = '' OR floralSource LIKE '%' || :floralSource || '%')
        AND (:city = '' OR city LIKE '%' || :city || '%')
        ORDER BY fetchedAt DESC
    """)
    fun getPricesByFilter(floralSource: String, city: String): Flow<List<PriceRecordEntity>>

    @Query("""
        SELECT * FROM price_record 
        WHERE floralSource = :floralSource AND city = :city 
        ORDER BY fetchedAt DESC 
        LIMIT 1
    """)
    suspend fun getLatestPrice(floralSource: String, city: String): PriceRecordEntity?

    @Query("""
        SELECT * FROM price_record 
        WHERE (:floralSource = '' OR floralSource LIKE '%' || :floralSource || '%')
        AND fetchedAt >= :sevenDaysAgo 
        ORDER BY fetchedAt ASC
    """)
    fun getLast7DaysPrices(floralSource: String, sevenDaysAgo: Long): Flow<List<PriceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrices(prices: List<PriceRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrice(price: PriceRecordEntity): Long

    @Query("DELETE FROM price_record WHERE fetchedAt < :cutoffTime")
    suspend fun deleteOldPrices(cutoffTime: Long)
}
