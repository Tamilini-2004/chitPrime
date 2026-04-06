package com.example.chitprime.repository

import com.example.chitprime.model.User
import com.example.chitprime.network.ApiService
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val apiService: ApiService
) {
    private val userCollection = firestore.collection("users")

    suspend fun getUserProfile(uid: String): User? {
        return try {
            userCollection.document(uid).get().await().toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun fetchCreditScore(uid: String) = apiService.getCreditScore(uid)

    // Additional methods for updating profile, fraud detection flags, etc.
}
