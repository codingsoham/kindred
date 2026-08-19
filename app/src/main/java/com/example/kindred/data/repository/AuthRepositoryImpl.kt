package com.example.kindred.data.repository

import android.app.Activity
import com.example.kindred.data.mapper.toDomain
import com.example.kindred.data.remote.FirebaseAuthDataSource
import com.example.kindred.domain.model.User
import com.example.kindred.domain.repository.AuthRepository
import com.google.firebase.auth.PhoneAuthCredential
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(private val authDataSource: FirebaseAuthDataSource): AuthRepository {
    override fun observeAuthState(): Flow<User> {
       return authDataSource.observeAuthState()
           .map{firebaseUser ->
               firebaseUser?.toDomain() as User
           }
    }

    override fun startPhoneVerification(
        phoneNumber: String,
        activity: Activity,
        onCodeSent: (String) -> Unit,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onVerificationFailed: (Exception) -> Unit
    ) {
        // --- MOCK AUTH BYPASS ---
        // Instantly pretend the SMS was sent for ANY phone number 
        // to bypass Firebase Region and Billing errors during UI development.
        if (phoneNumber.isNotBlank()) {
            onCodeSent("mock_verification_id")
            return
        }
        // ------------------------

        authDataSource.startPhoneVerification(
            phoneNumber = phoneNumber,
            activity = activity,
            onCodeSent = onCodeSent,
            onVerificationCompleted = onVerificationCompleted,
            onVerificationFailed = onVerificationFailed
        )
    }

    override suspend fun signInWithPhone(
        verificationId: String,
        code: String
    ): Result<User> {
        // --- MOCK AUTH BYPASS ---
        if (verificationId == "mock_verification_id") {
            if (code.length >= 6) {
                // Return a fake User successfully
                return Result.success(
                    User(
                        uid = "mock_user_123",
                        trustScore = 100,
                        createdAt = System.currentTimeMillis(),
                        activeHotspotId = null
                    )
                )
            } else {
                return Result.failure(Exception("Mock Error: Code must be at least 6 digits"))
            }
        }
        // ------------------------

        return try {
            val credential = authDataSource.createPhoneCredential(verificationId, code)
            authDataSource.signInWithCredential(credential).map{firebaseUser ->
                firebaseUser.toDomain()
            }
        }catch(e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> {
        return try{
            authDataSource.signInWithGoogleCredential(idToken).map{firebaseUser->
                firebaseUser.toDomain()
            }
        }catch(e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        authDataSource.signOut()
    }

    override fun getCurrentUserId(): String? {
        return authDataSource.getCurrentUserId()
    }
}