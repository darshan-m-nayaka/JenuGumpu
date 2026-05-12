package com.jenugumpu.app.presentation.stock

import com.jenugumpu.app.domain.model.Member

data class MemberWithHarvestInfo(
    val member: Member,
    val honeyName: String,
    val totalKg: Double
)
