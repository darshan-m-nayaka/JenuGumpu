package com.jenugumpu.app.presentation.harvest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenugumpu.app.domain.model.HarvestEntry
import com.jenugumpu.app.domain.model.Member
import com.jenugumpu.app.domain.model.MemberRole
import com.jenugumpu.app.domain.usecase.harvest.*
import com.jenugumpu.app.domain.usecase.member.AddMemberUseCase
import com.jenugumpu.app.domain.usecase.member.GetAllMembersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class HarvestUiState(
    val harvests: List<HarvestEntry> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val totalQuantity: Double = 0.0
)

@HiltViewModel
class HarvestViewModel @Inject constructor(
    private val getAllHarvestsUseCase: GetAllHarvestsUseCase,
    private val addHarvestUseCase: AddHarvestUseCase,
    private val updateHarvestUseCase: UpdateHarvestUseCase,
    private val deleteHarvestUseCase: DeleteHarvestUseCase,
    private val getHarvestByIdUseCase: GetHarvestByIdUseCase,
    private val getAllMembersUseCase: GetAllMembersUseCase,
    private val addMemberUseCase: AddMemberUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HarvestUiState(isLoading = true))
    val uiState: StateFlow<HarvestUiState> = _uiState.asStateFlow()

    // Keeps deleted item for undo
    private var lastDeletedEntry: HarvestEntry? = null

    init {
        loadHarvests()
    }

    private fun loadHarvests() {
        viewModelScope.launch {
            getAllHarvestsUseCase()
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
                .collect { harvests ->
                    val total = harvests.sumOf { it.quantityKg }
                    _uiState.update {
                        it.copy(
                            harvests = harvests,
                            isLoading = false,
                            totalQuantity = total
                        )
                    }
                }
        }
    }

    fun addHarvest(
        memberId: Long,
        quantityKg: Double,
        floralSource: String,
        latitude: Double,
        longitude: Double,
        notes: String
    ) {
        viewModelScope.launch {
            val resolvedMemberId = runCatching { resolveMemberId(memberId) }
                .getOrElse { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.message ?: "Unable to resolve member for harvest")
                    }
                    return@launch
                }
            val entry = HarvestEntry(
                memberId = resolvedMemberId,
                date = Date(),
                latitude = latitude,
                longitude = longitude,
                quantityKg = quantityKg,
                floralSource = floralSource,
                notes = notes
            )
            addHarvestUseCase(entry).fold(
                onSuccess = {
                    _uiState.update { it.copy(successMessage = "Harvest added successfully") }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
            )
        }
    }

    private suspend fun resolveMemberId(requestedId: Long): Long {
        val members = getAllMembersUseCase().first()
        if (members.isNotEmpty()) {
            return if (requestedId > 0 && members.any { it.id == requestedId }) {
                requestedId
            } else {
                members.first().id
            }
        }

        val defaultMember = Member(
            name = "Default Member",
            phone = "0000000000",
            role = MemberRole.HUNTER
        )
        return addMemberUseCase(defaultMember).getOrElse {
            throw IllegalStateException(it.message ?: "Unable to create a default member")
        }
    }

    fun updateHarvest(entry: HarvestEntry) {
        viewModelScope.launch {
            updateHarvestUseCase(entry).fold(
                onSuccess = {
                    _uiState.update { it.copy(successMessage = "Harvest updated") }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
            )
        }
    }

    fun deleteHarvest(entry: HarvestEntry) {
        viewModelScope.launch {
            lastDeletedEntry = entry
            deleteHarvestUseCase(entry).fold(
                onSuccess = {
                    _uiState.update { it.copy(successMessage = "Harvest deleted") }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
            )
        }
    }

    fun undoDelete() {
        lastDeletedEntry?.let { entry ->
            viewModelScope.launch {
                addHarvestUseCase(entry.copy(id = 0))
                lastDeletedEntry = null
                _uiState.update { it.copy(successMessage = "Harvest restored") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
