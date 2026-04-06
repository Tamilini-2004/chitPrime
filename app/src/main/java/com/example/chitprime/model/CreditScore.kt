package com.example.chitprime.model

data class CreditScore(
    val userId: String = "",
    val score: Int = 0,
    val riskLevel: String = "LOW",
    val lastUpdated: Long = System.currentTimeMillis(),
    val factors: Any? = null // Can be ScoreFactors from ViewModel
)
