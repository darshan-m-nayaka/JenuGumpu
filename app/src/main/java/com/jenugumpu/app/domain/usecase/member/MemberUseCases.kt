package com.jenugumpu.app.domain.usecase.member

import com.jenugumpu.app.domain.model.Member
import com.jenugumpu.app.domain.repository.MemberRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllMembersUseCase @Inject constructor(
    private val repository: MemberRepository
) {
    operator fun invoke(): Flow<List<Member>> = repository.getAllMembers()
}

class AddMemberUseCase @Inject constructor(
    private val repository: MemberRepository
) {
    suspend operator fun invoke(member: Member): Result<Long> {
        return try {
            require(member.name.isNotBlank()) { "Member name is required" }
            require(member.phone.length >= 10) { "Valid phone number required" }
            val id = repository.insertMember(member)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class UpdateMemberUseCase @Inject constructor(
    private val repository: MemberRepository
) {
    suspend operator fun invoke(member: Member): Result<Unit> {
        return try {
            repository.updateMember(member)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class DeleteMemberUseCase @Inject constructor(
    private val repository: MemberRepository
) {
    suspend operator fun invoke(member: Member): Result<Unit> {
        return try {
            repository.deleteMember(member)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class GetTotalStockUseCase @Inject constructor(
    private val harvestRepository: com.jenugumpu.app.domain.repository.HarvestRepository
) {
    suspend operator fun invoke(): Double = harvestRepository.getTotalQuantity()
}
