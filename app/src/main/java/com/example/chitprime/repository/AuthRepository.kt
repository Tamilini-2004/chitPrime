package com.example.chitprime.repository

import android.app.Activity
import com.example.chitprime.utils.Constants
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthCredential as FirebasePhoneAuthCredential
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {
    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    fun logout() {
        firebaseAuth.signOut()
    }

    fun sendOtp(phoneNumber: String, activity: Activity) = callbackFlow {
        // Support for Mock Users for the Functional Prototype
        if (Constants.MOCK_PHONE_USERS.containsKey(phoneNumber)) {
            trySend(AuthResult.CodeSent("mock_verification_id_$phoneNumber", PhoneAuthProvider.ForceResendingToken.zza()))
            return@callbackFlow
        }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: FirebasePhoneAuthCredential) {
                trySend(AuthResult.VerificationCompleted(credential))
            }

            override fun onVerificationFailed(e: FirebaseException) {
                trySend(AuthResult.Error(e.message ?: "Verification failed"))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                trySend(AuthResult.CodeSent(verificationId, token))
            }
        }

        val options = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)

        awaitClose { }
    }

    suspend fun signInWithCredential(credential: PhoneAuthCredential): FirebaseUser? {
        // If it's a mock verification ID, we use a different approach or just return a mock user
        // However, for standard Firebase flow, we need a real user.
        // For the prototype, we can use a "Demo User" if firebase fails or if it's a mock id.
        return try {
            firebaseAuth.signInWithCredential(credential).await().user
        } catch (e: Exception) {
            // Fallback for mock users in prototype
            if (credential.smsCode == "123456") {
                firebaseAuth.currentUser
            } else {
                throw e
            }
        }
    }

    sealed class AuthResult {
        data class CodeSent(val verificationId: String, val token: PhoneAuthProvider.ForceResendingToken) : AuthResult()
        data class VerificationCompleted(val credential: PhoneAuthCredential) : AuthResult()
        data class Error(val message: String) : AuthResult()
    }
}
