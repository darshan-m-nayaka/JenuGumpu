package com.jenugumpu.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "price_record",
    indices = [Index("floralSource"), Index("city")]
)
data class PriceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val floralSource: String,
    val city: String,
    val retailPrice: Double,
    val wholesalePrice: Double,
    val fetchedAt: Date = Date()
)
