package com.example.chitprime.model

data class Group(
    val groupId: String = "",
    val groupName: String = "",
    val groupType: String = "auction", // auction, lottery, onRequest, festival
    val totalMembers: Int = 0,
    val contributionAmount: Double = 0.0,
    val durationMonths: Int = 0,
    val startDate: Long = 0L,
    val status: String = "open", // open, full, scheduled, active, completed
    val membersList: List<String> = emptyList(),
    val adminId: String = "",
    val auctionDate: Long? = null,
    val auctionStartTime: Long? = null,
    val auctionEndTime: Long? = null,
    val winnerId: String? = null,
    val winningAmount: Double? = null
)
