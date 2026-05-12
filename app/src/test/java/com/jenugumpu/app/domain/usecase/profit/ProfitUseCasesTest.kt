package com.jenugumpu.app.domain.usecase.profit

import com.jenugumpu.app.domain.repository.ProfitRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

class ProfitUseCasesTest {

    private lateinit var repository: ProfitRepository
    private lateinit var calculateProfitUseCase: CalculateProfitUseCase

    @Before
    fun setUp() {
        repository = mock()
        calculateProfitUseCase = CalculateProfitUseCase(repository)
    }

    @Test
    fun `calculateProfitUseCase returns correct profit values`() = runTest {
        whenever(repository.saveCalculation(any())).thenReturn(1L)

        val result = calculateProfitUseCase(
            salePricePerKg = 500.0,
            filteringCost = 200.0,
            packagingCost = 300.0,
            transportCost = 100.0,
            quantityKg = 10.0
        )

        assertTrue(result.isSuccess)
        val calc = result.getOrNull()!!

        // grossRevenue = 500 * 10 = 5000
        assertEquals(5000.0, calc.grossRevenue, 0.01)

        // totalCost = 200 + 300 + 100 = 600
        assertEquals(600.0, calc.totalCost, 0.01)

        // netProfit = 5000 - 600 = 4400
        assertEquals(4400.0, calc.netProfit, 0.01)

        // profitMarginPct = (4400/5000)*100 = 88%
        assertEquals(88.0, calc.profitMarginPct, 0.01)
    }

    @Test
    fun `calculateProfitUseCase fails when quantity is zero`() = runTest {
        val result = calculateProfitUseCase(500.0, 100.0, 100.0, 100.0, 0.0)
        assertTrue(result.isFailure)
    }

    @Test
    fun `calculateProfitUseCase handles negative profit scenario`() = runTest {
        whenever(repository.saveCalculation(any())).thenReturn(1L)

        val result = calculateProfitUseCase(
            salePricePerKg = 100.0,
            filteringCost = 500.0,
            packagingCost = 500.0,
            transportCost = 200.0,
            quantityKg = 5.0
        )

        assertTrue(result.isSuccess)
        val calc = result.getOrNull()!!
        assertTrue("Net profit should be negative", calc.netProfit < 0)
    }
}
