package com.example.kksl.data.model

data class ChamaGroup(
    val id: String,
    val title: String,
    val destination: String,
    val memberCount: Int,
    val currentSavedAmount: Double,
    val targetAmount: Double,
    val progressPercent: Int,
    val members: List<ChamaMember> = emptyList()
)

data class ChamaMember(
    val id: String,
    val name: String,
    val isCurrentUser: Boolean = false,
    val progressPercent: Int = 0,
    val rank: Int? = null
)
