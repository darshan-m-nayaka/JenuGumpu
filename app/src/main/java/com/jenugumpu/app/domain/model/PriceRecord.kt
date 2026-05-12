package com.jenugumpu.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class PriceRecord(
    val id: Long = 0,
    val floralSource: String,
    val city: String,
    val retailPrice: Double,
    val wholesalePrice: Double,
    val fetchedAt: Date = Date()
) : Parcelable {
    val isPriceSurgeAlert: Boolean
        get() = retailPrice > (wholesalePrice * 1.5)
}
