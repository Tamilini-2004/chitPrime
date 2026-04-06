package com.example.chitprime.network

import com.example.chitprime.model.CreditScore
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    @GET("credit-score/{userId}")
    suspend fun getCreditScore(@Path("userId") userId: String): Response<CreditScore>
    
    // Add other endpoints for fraud detection, etc.
}
