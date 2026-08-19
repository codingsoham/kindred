package com.example.kindred.presentation.auth

sealed class AuthSideEffect {
    object NavigateToMap: AuthSideEffect()
    data class ShowError(val message: String): AuthSideEffect()
}
