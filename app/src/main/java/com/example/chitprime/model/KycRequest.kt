package com.example.chitprime.model

data class KycRequest(
    val fullName: String,
    val aadhaarNumber: String,
    val panNumber: String,
    val bankAccountNumber: String,
    val ifscCode: String,
    val profilePhotoUrl: String,
    val aadhaarFrontUrl: String,
    val aadhaarBackUrl: String,
    val panCardUrl: String,
    val bankProofUrl: String? = null
)
