package com.jenugumpu.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profit_calculation")
data class ProfitCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val salePricePerKg: Double,
    val filteringCost: Double,
    val packagingCost: Double,
    val transportCost: Double,
    val quantityKg: Double,
    val grossRevenue: Double,
    val totalCost: Double,
    val netProfit: Double,
    val profitMarginPct: Double,
    val calculatedAt: Long = System.currentTimeMillis()
)
