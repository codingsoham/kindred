package com.example.kindred.domain.usecase.auth

import com.example.kindred.domain.model.User
import com.example.kindred.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAuthStateUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<User?> {
        return authRepository.observeAuthState()
    }
}