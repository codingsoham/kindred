package com.example.kindred.presentation.auth

data class AuthUiState(
    val isLoading: Boolean =false,
    val phoneNumber: String ="",
    val verificationId: String?=null,
    val otpCode: String="",
    val isOtpSent: Boolean =false,
    val error: String? =null,
    val isAuthenticated: Boolean=false
)