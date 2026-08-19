package com.example.kindred.domain.usecase.auth

import com.example.kindred.domain.model.User
import com.example.kindred.domain.repository.AuthRepository
import javax.inject.Inject

class SignInWithGoogleUseCase @Inject constructor(
    private val authRepository: AuthRepository
){
    suspend operator fun invoke(idToken:String): Result<User>{
        return authRepository.signInWithGoogle(idToken)
    }
}