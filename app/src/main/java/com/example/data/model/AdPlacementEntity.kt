package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ad_placements")
data class AdPlacementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val adType: String,
    val slot: String,
    val imageUri: String = "",
    val targetUrl: String = "",
    val htmlCode: String = "",
    val heightDp: Int = 120,
    val isActive: Boolean = true,
    val clicksCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
