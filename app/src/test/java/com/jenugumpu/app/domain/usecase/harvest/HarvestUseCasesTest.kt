package com.jenugumpu.app.domain.usecase.harvest

import app.cash.turbine.test
import com.jenugumpu.app.domain.model.HarvestEntry
import com.jenugumpu.app.domain.repository.HarvestRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*
import java.util.Date

class HarvestUseCasesTest {

    private lateinit var repository: HarvestRepository
    private lateinit var getAllHarvestsUseCase: GetAllHarvestsUseCase
    private lateinit var addHarvestUseCase: AddHarvestUseCase
    private lateinit var deleteHarvestUseCase: DeleteHarvestUseCase

    private val sampleHarvest = HarvestEntry(
        id = 1L,
        memberId = 1L,
        date = Date(),
        latitude = 12.9716,
        longitude = 77.5946,
        quantityKg = 5.5,
        floralSource = "Forest",
        notes = "High quality batch"
    )

    @Before
    fun setUp() {
        repository = mock()
        getAllHarvestsUseCase = GetAllHarvestsUseCase(repository)
        addHarvestUseCase = AddHarvestUseCase(repository)
        deleteHarvestUseCase = DeleteHarvestUseCase(repository)
    }

    @Test
    fun `getAllHarvestsUseCase returns harvests from repository`() = runTest {
        whenever(repository.getAllHarvests()).thenReturn(flowOf(listOf(sampleHarvest)))

        getAllHarvestsUseCase().test {
            val item = awaitItem()
            assertEquals(1, item.size)
            assertEquals(sampleHarvest, item[0])
            awaitComplete()
        }
    }

    @Test
    fun `addHarvestUseCase returns success with valid data`() = runTest {
        whenever(repository.insertHarvest(any())).thenReturn(1L)

        val result = addHarvestUseCase(sampleHarvest)

        assertTrue(result.isSuccess)
        assertEquals(1L, result.getOrNull())
    }

    @Test
    fun `addHarvestUseCase fails when quantity is zero`() = runTest {
        val invalidHarvest = sampleHarvest.copy(quantityKg = 0.0)

        val result = addHarvestUseCase(invalidHarvest)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("positive") == true)
    }

    @Test
    fun `addHarvestUseCase fails when floralSource is blank`() = runTest {
        val invalidHarvest = sampleHarvest.copy(floralSource = "")

        val result = addHarvestUseCase(invalidHarvest)

        assertTrue(result.isFailure)
    }

    @Test
    fun `deleteHarvestUseCase calls repository delete`() = runTest {
        whenever(repository.deleteHarvest(any())).thenReturn(Unit)

        val result = deleteHarvestUseCase(sampleHarvest)

        assertTrue(result.isSuccess)
        verify(repository).deleteHarvest(sampleHarvest)
    }
}
