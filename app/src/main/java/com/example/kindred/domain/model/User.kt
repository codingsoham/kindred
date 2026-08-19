package com.example.kindred.domain.model

data class User(
    val uid: String,
    val trustScore: Int,
    val createdAt: Long,
    val activeHotspotId: String?
)
