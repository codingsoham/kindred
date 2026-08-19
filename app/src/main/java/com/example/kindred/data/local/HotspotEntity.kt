package com.example.kindred.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hotspots")
data class HotspotEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val category: String,
    val createdBy: String,
    val latitude: Double,
    val longitude: Double,
    val geohash: String,
    val radiusMeters: Int,
    val expiresAt: Long?,
    val memberCount: Int,
    val type: String
)
