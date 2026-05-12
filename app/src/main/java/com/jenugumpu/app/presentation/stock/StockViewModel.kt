package com.jenugumpu.app.presentation.stock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenugumpu.app.domain.model.Member
import com.jenugumpu.app.domain.model.MemberRole
import com.jenugumpu.app.domain.usecase.harvest.GetAllHarvestsUseCase
import com.jenugumpu.app.domain.usecase.member.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StockUiState(
    val members: List<MemberWithHarvestInfo> = emptyList(),
    val isLoading: Boolean = false,
    val totalStock: Double = 0.0,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val hunterCount: Int = 0,
    val leaderCount: Int = 0
)

@HiltViewModel
class StockViewModel @Inject constructor(
    private val getAllMembersUseCase: GetAllMembersUseCase,
    private val addMemberUseCase: AddMemberUseCase,
    private val updateMemberUseCase: UpdateMemberUseCase,
    private val deleteMemberUseCase: DeleteMemberUseCase,
    private val getTotalStockUseCase: GetTotalStockUseCase,
    private val getAllHarvestsUseCase: GetAllHarvestsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StockUiState(isLoading = true))
    val uiState: StateFlow<StockUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            getAllHarvestsUseCase()
                .catch { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
                .combine(getAllMembersUseCase()) { harvests, members ->
                    val totalStock = getTotalStockUseCase()
                    val harvestByMember = harvests.groupBy { it.memberId }
                    val enriched = members.map { member ->
                        val memberHarvests = harvestByMember[member.id] ?: emptyList()
                        val honeyName = memberHarvests
                            .map { it.floralSource }
                            .distinct()
                            .joinToString(", ")
                        val totalKg = memberHarvests.sumOf { it.quantityKg }
                        MemberWithHarvestInfo(
                            member = member,
                            honeyName = honeyName.ifEmpty { "-" },
                            totalKg = totalKg
                        )
                    }
                    _uiState.update {
                        it.copy(
                            members = enriched,
                            isLoading = false,
                            totalStock = totalStock,
                            hunterCount = members.count { m -> m.role == MemberRole.HUNTER },
                            leaderCount = members.count { m -> m.role == MemberRole.GROUP_LEADER }
                        )
                    }
                }
                .collect()
        }
    }

    fun addMember(name: String, phone: String, role: MemberRole, groupId: Long = 0) {
        viewModelScope.launch {
            val member = Member(name = name, phone = phone, role = role, groupId = groupId)
            addMemberUseCase(member).fold(
                onSuccess = { _uiState.update { it.copy(successMessage = "Member added") } },
                onFailure = { e -> _uiState.update { it.copy(errorMessage = e.message) } }
            )
        }
    }

    fun updateMember(member: Member) {
        viewModelScope.launch {
            updateMemberUseCase(member).fold(
                onSuccess = { _uiState.update { it.copy(successMessage = "Member updated") } },
                onFailure = { e -> _uiState.update { it.copy(errorMessage = e.message) } }
            )
        }
    }

    fun deleteMember(member: Member) {
        viewModelScope.launch {
            deleteMemberUseCase(member).fold(
                onSuccess = { _uiState.update { it.copy(successMessage = "Member removed") } },
                onFailure = { e -> _uiState.update { it.copy(errorMessage = e.message) } }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
