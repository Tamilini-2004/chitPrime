package com.example.chitprime.model

data class Bid(
    val bidId: String = "",
    val groupId: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)
