package com.jenugumpu.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

enum class MemberRole { HUNTER, GROUP_LEADER }

@Parcelize
data class Member(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val role: MemberRole = MemberRole.HUNTER,
    val groupId: Long = 0
) : Parcelable
