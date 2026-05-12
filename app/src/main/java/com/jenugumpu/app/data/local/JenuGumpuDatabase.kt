package com.jenugumpu.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.jenugumpu.app.data.local.dao.*
import com.jenugumpu.app.data.local.entity.*

@Database(
    entities = [
        HarvestEntryEntity::class,
        HoneyBatchEntity::class,
        MemberEntity::class,
        PriceRecordEntity::class,
        ProfitCalculationEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(DateTypeConverter::class)
abstract class JenuGumpuDatabase : RoomDatabase() {
    abstract fun harvestDao(): HarvestDao
    abstract fun batchDao(): BatchDao
    abstract fun memberDao(): MemberDao
    abstract fun priceDao(): PriceDao
    abstract fun profitDao(): ProfitDao

    companion object {
        const val DATABASE_NAME = "jenu_gumpu_db"
    }
}
