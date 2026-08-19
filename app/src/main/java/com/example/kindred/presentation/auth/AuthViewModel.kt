package com.example.kindred.presentation.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.example.kindred.domain.usecase.auth.SignInWithGoogleUseCase
import com.example.kindred.domain.usecase.auth.SignInWithPhoneUseCase
import com.example.kindred.domain.usecase.auth.StartPhoneVerificationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container

import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInWithPhoneUseCase: SignInWithPhoneUseCase,
    private val startPhoneVerificationUseCase: StartPhoneVerificationUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase
): ContainerHost<AuthUiState, AuthSideEffect>, ViewModel() {
    override val container= container<AuthUiState, AuthSideEffect>(AuthUiState())

    fun onPhoneNumberChanged(number:String)= intent{
        reduce{
            state.copy(phoneNumber = number)
        }
    }

    fun onOtpChanged(code:String)= intent{
        reduce{
            state.copy(otpCode = code)
        }
    }
    fun sendOtpClicked(activity: Activity)=intent{
        val phone = state.phoneNumber
        if (phone.isBlank()) {
            postSideEffect(AuthSideEffect.ShowError("Please enter a valid phone number"))
            return@intent
        }

        reduce { state.copy(isLoading = true, error = null) }

        startPhoneVerificationUseCase(
            phoneNumber = phone,
            activity = activity,
            onCodeSent = {verificationId->
                handleCodeSent(verificationId)
            },
            onVerificationCompleted = {credential->


            },
            onVerificationFailed = {error->
                handleVerificationFailed(error)
            },
        )
    }
    private fun handleCodeSent(verificationId: String) = intent {
        reduce {
            state.copy(
                isLoading = false,
                isOtpSent = true,
                verificationId = verificationId,
                error = null
            )
        }
    }
    private fun handleVerificationFailed(error: Exception) = intent {
        reduce { state.copy(isLoading = false, error = error.message) }
        postSideEffect(AuthSideEffect.ShowError(error.message ?: "Failed to send SMS"))
    }

    fun verifyOtpClicked() = intent {
        val verificationId = state.verificationId
        val code = state.otpCode

        if (verificationId == null || code.isBlank()) {
            postSideEffect(AuthSideEffect.ShowError("Please enter the code"))
            return@intent
        }

        reduce { state.copy(isLoading = true, error = null) }

        val result = signInWithPhoneUseCase(verificationId, code)

        result.onSuccess { user ->
            reduce { state.copy(isLoading = false, isAuthenticated = true) }
            postSideEffect(AuthSideEffect.NavigateToMap)
        }.onFailure { error ->
            reduce { state.copy(isLoading = false, error = error.message) }
            postSideEffect(AuthSideEffect.ShowError(error.message ?: "Verification failed"))
        }
    }

    fun onGoogleSignInClicked()= intent{


    }
    fun googleSignInResult(idToken: String) = intent{
        reduce { state.copy(isLoading = true, error = null) }
        val result=signInWithGoogleUseCase(idToken)

        result.onSuccess { user ->
            reduce { state.copy(isLoading = false, isAuthenticated = true) }
            postSideEffect(AuthSideEffect.NavigateToMap)
        }.onFailure { error ->
            reduce { state.copy(isLoading = false, error = error.message) }
            postSideEffect(AuthSideEffect.ShowError(error.message ?: "Verification failed"))
        }
    }
}