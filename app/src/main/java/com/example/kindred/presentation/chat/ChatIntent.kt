package com.example.kindred.presentation.chat

sealed class ChatIntent {
    data class MessageChanged(val text: String) : ChatIntent()
    object SendMessage : ChatIntent()
    object LoadMore: ChatIntent()
}