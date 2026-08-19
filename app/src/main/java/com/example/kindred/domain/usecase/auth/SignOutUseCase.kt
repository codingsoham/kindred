package com.example.kindred.domain.usecase.auth

import com.example.kindred.domain.repository.AuthRepository
import javax.inject.Inject


class SignOutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend fun invoke(){
        return authRepository.signOut()
    }
}