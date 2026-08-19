package com.example.kindred.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "messages",
    indices = [
        Index(value = ["hotspotId"]),
        Index(value = ["timestamp"])
    ]
)
data class MessageEntity (
    @PrimaryKey
    val id: String,
    val hotspotId: String,
    val text: String,
    val imageUrl: String?,
    val anonymousId: String,
    val anonDisplayName: String,
    val timestamp: Long
)