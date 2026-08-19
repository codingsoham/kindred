package com.example.kindred.domain.usecase.auth

import com.example.kindred.domain.model.User
import com.example.kindred.domain.repository.AuthRepository
import javax.inject.Inject

class SignInWithPhoneUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(verificationId: String, code: String): Result<User>{
        return authRepository.signInWithPhone(verificationId,code)
    }
}