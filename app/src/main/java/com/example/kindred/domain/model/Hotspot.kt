package com.example.kindred.domain.model

data class Hotspot(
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