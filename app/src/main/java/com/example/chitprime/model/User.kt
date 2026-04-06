package com.example.chitprime.model

data class User(
    val id: Int = 0,
    val uid: String = "", // Firebase UID or local ID
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val role: String = "user", // user, admin
    val profileImage: String = "",
    val verified: Boolean = false,
    val joinedDate: String = "",
    val memberSince: String = "", // Legacy field if needed
    val creditScore: Int = 0,
    val kycCompleted: Boolean = false,
    val isAdmin: Boolean = false,
    val isBlocked: Boolean = false,
    val aadhaarUrl: String = "",
    val panUrl: String = "",
    val aadhaarFrontUrl: String = "",
    val aadhaarBackUrl: String = "",
    val panCardUrl: String = "",
    val kycStatus: String = "PENDING" // PENDING, APPROVED, REJECTED
)
