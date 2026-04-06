package com.example.chitprime.model

data class Transaction(
    val transactionId: String = "",
    val userId: String = "",
    val groupId: String = "",
    val amount: Double = 0.0,
    val status: String = "PAID", // PAID, PENDING
    val date: Long = System.currentTimeMillis(),
    val month: Int = 0 // Which month of the chit cycle
)
