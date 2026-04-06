package com.example.chitprime.model

data class Auction(
    val auctionId: String = "",
    val groupId: String = "",
    val groupName: String = "",
    val prizePool: Double = 0.0,
    val auctionType: String = "auction", // auction, lottery
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val status: String = "upcoming", // upcoming, active, completed
    val winnerId: String? = null,
    val winningAmount: Double? = null,
    val participants: List<String> = emptyList(),
    val currentHighestBid: Double = 0.0,
    val minimumBid: Double = 0.0
)
