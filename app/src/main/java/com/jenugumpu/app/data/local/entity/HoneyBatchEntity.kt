package com.jenugumpu.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "honey_batch",
    foreignKeys = [
        ForeignKey(
            entity = HarvestEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["harvestId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("harvestId"), Index("batchCode", unique = true)]
)
data class HoneyBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchCode: String,
    val harvestId: Long,
    val grade: String,
    val colorName: String,
    val moisturePct: Double,
    val qrPath: String = "",
    val advice: String = ""
)
