package com.jenugumpu.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class HarvestEntry(
    val id: Long = 0,
    val memberId: Long,
    val date: Date,
    val latitude: Double,
    val longitude: Double,
    val quantityKg: Double,
    val floralSource: String,
    val notes: String = "",
    val createdAt: Date = Date()
) : Parcelable
