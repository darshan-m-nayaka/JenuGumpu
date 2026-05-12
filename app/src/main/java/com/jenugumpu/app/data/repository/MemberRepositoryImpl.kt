package com.jenugumpu.app.data.repository

import com.jenugumpu.app.data.local.dao.MemberDao
import com.jenugumpu.app.data.local.entity.MemberEntity
import com.jenugumpu.app.domain.model.Member
import com.jenugumpu.app.domain.model.MemberRole
import com.jenugumpu.app.domain.repository.MemberRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemberRepositoryImpl @Inject constructor(
    private val dao: MemberDao
) : MemberRepository {

    override fun getAllMembers(): Flow<List<Member>> =
        dao.getAllMembers().map { list -> list.map { it.toDomain() } }

    override suspend fun getMemberById(id: Long): Member? =
        dao.getMemberById(id)?.toDomain()

    override suspend fun insertMember(member: Member): Long =
        dao.insertMember(member.toEntity())

    override suspend fun updateMember(member: Member) =
        dao.updateMember(member.toEntity())

    override suspend fun deleteMember(member: Member) =
        dao.deleteMember(member.toEntity())

    override suspend fun getMemberCount(): Int = dao.getMemberCount()

    override fun getMembersByGroup(groupId: Long): Flow<List<Member>> =
        dao.getMembersByGroup(groupId).map { list -> list.map { it.toDomain() } }

    // ─── Mappers ─────────────────────────────────────────────────────────────

    private fun MemberEntity.toDomain() = Member(
        id = id,
        name = name,
        phone = phone,
        role = try { MemberRole.valueOf(role) } catch (e: Exception) { MemberRole.HUNTER },
        groupId = groupId
    )

    private fun Member.toEntity() = MemberEntity(
        id = id,
        name = name,
        phone = phone,
        role = role.name,
        groupId = groupId
    )
}
