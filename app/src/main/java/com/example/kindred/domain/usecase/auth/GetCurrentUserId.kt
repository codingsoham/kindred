package com.example.kindred.domain.usecase.auth

import com.example.kindred.domain.repository.AuthRepository
import javax.inject.Inject

class GetCurrentUserId @Inject constructor(
    private val authRepository: AuthRepository
){
    suspend operator fun invoke(): String?{
        return authRepository.getCurrentUserId()
    }
}