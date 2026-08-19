package com.example.kindred.presentation.auth

sealed class AuthIntent {
    data class PhoneNumberChanged(val number: String): AuthIntent()
    data class OtpCodeChanged(val code: String): AuthIntent()
    object GoogleSignInClicked: AuthIntent()
    data class GoogleSignInResult(val idToken: String) : AuthIntent()
    object SendOtpClicked: AuthIntent()
    object VerifyOtpClicked: AuthIntent()
}