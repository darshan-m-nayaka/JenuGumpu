package com.jenugumpu.app.presentation.harvest

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.jenugumpu.app.domain.model.HarvestEntry
import com.jenugumpu.app.domain.usecase.harvest.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*
import org.mockito.kotlin.*
import java.util.Date

@ExperimentalCoroutinesApi
class HarvestViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var viewModel: HarvestViewModel
    private lateinit var getAllHarvests: GetAllHarvestsUseCase
    private lateinit var addHarvest: AddHarvestUseCase
    private lateinit var updateHarvest: UpdateHarvestUseCase
    private lateinit var deleteHarvest: DeleteHarvestUseCase
    private lateinit var getHarvestById: GetHarvestByIdUseCase

    private val fakeHarvest = HarvestEntry(
        id = 1L, memberId = 1L, date = Date(),
        latitude = 0.0, longitude = 0.0,
        quantityKg = 5.0, floralSource = "Forest"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getAllHarvests = mock()
        addHarvest = mock()
        updateHarvest = mock()
        deleteHarvest = mock()
        getHarvestById = mock()
        whenever(getAllHarvests()).thenReturn(flowOf(listOf(fakeHarvest)))
        viewModel = HarvestViewModel(getAllHarvests, addHarvest, updateHarvest, deleteHarvest, getHarvestById)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state loads harvests`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.harvests.size)
            assertEquals(5.0, state.totalQuantity, 0.01)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleteHarvest updates state with success message`() = runTest {
        whenever(deleteHarvest(any())).thenReturn(Result.success(Unit))

        viewModel.deleteHarvest(fakeHarvest)

        viewModel.uiState.test {
            val state = awaitItem()
            assertNotNull(state.successMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
