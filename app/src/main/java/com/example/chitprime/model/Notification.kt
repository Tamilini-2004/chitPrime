package com.example.chitprime.model

data class Notification(
    val id: String = "",
    val userId: String = "", // Add this field
    val type: String = "", // payment, auction, group, system
    val title: String = "",
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val read: Boolean = false,
    val relatedId: String = "", // ID of related entity
    val relatedType: String = "", // payment, group, auction
    val icon: String = "" // Icon name for UI
)
