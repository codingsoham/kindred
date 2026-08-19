package com.example.kindred.domain.usecase.auth

import android.app.Activity
import com.example.kindred.domain.repository.AuthRepository
import com.google.firebase.auth.PhoneAuthCredential
import javax.inject.Inject

class StartPhoneVerificationUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(
        phoneNumber: String,
        activity: Activity,
        onCodeSent: (String) -> Unit,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onVerificationFailed: (Exception) -> Unit
    ) {
        authRepository.startPhoneVerification(
            phoneNumber,
            activity,
            onCodeSent,
            onVerificationCompleted,
            onVerificationFailed
        )
    }
}
