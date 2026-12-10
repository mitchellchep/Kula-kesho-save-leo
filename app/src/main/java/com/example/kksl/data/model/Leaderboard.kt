package com.example.kksl.data.model

data class LeaderboardItem(
    val rank: Int,
    val name: String,
    val school: String,
    val amountSaved: Double,
    val isCurrentUser: Boolean = false,
    val medalEmoji: String? = null
)
