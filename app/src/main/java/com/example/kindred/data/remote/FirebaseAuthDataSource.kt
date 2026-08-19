package com.example.kindred.data.remote

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class FirebaseAuthDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {
    fun getCurrentUserId(): String?{
        return firebaseAuth.currentUser?.uid
    }
    fun startPhoneVerification(
        phoneNumber: String,
        activity: Activity,
        onCodeSent: (String) -> Unit,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onVerificationFailed: (Exception) -> Unit
    ){
        firebaseAuth.firebaseAuthSettings.setAppVerificationDisabledForTesting(true)
        val options= PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L,TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object: PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    onVerificationCompleted(credential)
                }
                override fun onVerificationFailed(e: FirebaseException) {
                    onVerificationFailed(e)
                }

                override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    onCodeSent(verificationId)
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)

    }

    suspend fun signInWithCredential(credential: AuthCredential): Result<FirebaseUser>{
        return try {
            val result= firebaseAuth.signInWithCredential(credential).await()
            Result.success(result.user!!)
        }catch(e: Exception){
            Result.failure(e)
        }
    }

    fun createPhoneCredential(verificationId: String, code: String): PhoneAuthCredential{
        return PhoneAuthProvider.getCredential(verificationId,code)
    }

    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener= FirebaseAuth.AuthStateListener{auth->
            trySend(auth.currentUser)
        }

        firebaseAuth.addAuthStateListener(listener)
        awaitClose{
            firebaseAuth.removeAuthStateListener(listener)
        }
    }
    suspend fun signInWithGoogleCredential(idToken: String): Result<FirebaseUser>{
        val credential= GoogleAuthProvider.getCredential(idToken,null)

        return signInWithCredential(credential)
    }

    fun signOut(){
        return firebaseAuth.signOut()
    }
}