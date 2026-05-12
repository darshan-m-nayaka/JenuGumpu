package com.jenugumpu.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class HoneyBatch(
    val id: Long = 0,
    val batchCode: String,
    val harvestId: Long,
    val grade: String,
    val colorName: String,
    val moisturePct: Double,
    val qrPath: String = "",
    val advice: String = ""
) : Parcelable
