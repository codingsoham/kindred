package com.example.kindred.domain.model

data class Message(
    val id: String,
    val text: String,
    val imageUrl: String?,
    val anonymousId: String,
    val anonDisplayName: String,
    val timestamp: Long
)
