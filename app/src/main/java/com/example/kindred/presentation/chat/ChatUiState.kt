package com.example.kindred.presentation.chat

import com.example.kindred.domain.model.AnonProfile
import com.example.kindred.domain.model.Message


data class ChatUiState(
    val hotspotId: String = "",
    val hotspotName: String = "",
    val anonProfile: AnonProfile? = null,
    val messages: List<Message> = emptyList(),
    val currentMessage: String = "",
    val isSending: Boolean = false,
    val typingMembers: List<String> = emptyList()
)