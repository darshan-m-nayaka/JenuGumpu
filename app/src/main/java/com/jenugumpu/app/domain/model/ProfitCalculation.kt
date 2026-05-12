package com.jenugumpu.app.domain.model

data class ProfitCalculation(
    val id: Long = 0,
    val salePricePerKg: Double,
    val filteringCost: Double,
    val packagingCost: Double,
    val transportCost: Double,
    val quantityKg: Double,
    val grossRevenue: Double = salePricePerKg * quantityKg,
    val totalCost: Double = (filteringCost + packagingCost + transportCost),
    val netProfit: Double = grossRevenue - totalCost,
    val profitMarginPct: Double = if (grossRevenue > 0) (netProfit / grossRevenue) * 100 else 0.0,
    val calculatedAt: Long = System.currentTimeMillis()
)
