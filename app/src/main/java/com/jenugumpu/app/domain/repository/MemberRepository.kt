package com.jenugumpu.app.domain.repository

import com.jenugumpu.app.domain.model.Member
import kotlinx.coroutines.flow.Flow

interface MemberRepository {
    fun getAllMembers(): Flow<List<Member>>
    suspend fun getMemberById(id: Long): Member?
    suspend fun insertMember(member: Member): Long
    suspend fun updateMember(member: Member)
    suspend fun deleteMember(member: Member)
    suspend fun getMemberCount(): Int
    fun getMembersByGroup(groupId: Long): Flow<List<Member>>
}
