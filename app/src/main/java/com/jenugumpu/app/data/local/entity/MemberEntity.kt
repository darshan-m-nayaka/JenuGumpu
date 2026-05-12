package com.jenugumpu.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "member")
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val role: String = "HUNTER",  // HUNTER or GROUP_LEADER
    val groupId: Long = 0
)
