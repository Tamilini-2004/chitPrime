package com.example.chitprime.utils

import com.example.chitprime.model.User

object Constants {
    const val PREFS_NAME = "chitprime_prefs"

    val MOCK_USERS = listOf(
        User(
            uid = "user_1",
            name = "Rajesh Kumar",
            email = "rajesh@example.com",
            verified = true,
            memberSince = "2024-01-15",
            creditScore = 78,
            kycCompleted = true,
            isAdmin = false
        ),
        User(
            uid = "admin_1",
            name = "Admin User",
            email = "admin@chitprime.com",
            verified = true,
            memberSince = "2023-06-01",
            creditScore = 95,
            kycCompleted = true,
            isAdmin = true
        )
    )

    // Specific mapping for phone numbers to mock users for OTP flow
    val MOCK_PHONE_USERS = mapOf(
        "+919876543210" to MOCK_USERS[0],
        "+919999900000" to MOCK_USERS[1]
    )
}
