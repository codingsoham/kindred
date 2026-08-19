package com.example.kindred.presentation.chat

sealed class ChatSideEffect {
    object ScrollToBottom : ChatSideEffect()
    data class ShowError(val message: String) : ChatSideEffect()
}