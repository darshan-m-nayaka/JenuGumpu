package com.jenugumpu.app.data.local.dao

import androidx.room.*
import com.jenugumpu.app.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {

    @Query("SELECT * FROM member ORDER BY name ASC")
    fun getAllMembers(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM member WHERE id = :id")
    suspend fun getMemberById(id: Long): MemberEntity?

    @Query("SELECT * FROM member WHERE groupId = :groupId")
    fun getMembersByGroup(groupId: Long): Flow<List<MemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(entity: MemberEntity): Long

    @Update
    suspend fun updateMember(entity: MemberEntity)

    @Delete
    suspend fun deleteMember(entity: MemberEntity)

    @Query("SELECT COUNT(*) FROM member")
    suspend fun getMemberCount(): Int

    @Query("SELECT * FROM member WHERE role = :role")
    fun getMembersByRole(role: String): Flow<List<MemberEntity>>
}
