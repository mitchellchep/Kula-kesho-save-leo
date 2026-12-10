package com.example.kksl.data.model

data class UpcomingBill(
    val title: String = "Rent + KPLC Tokens",
    val dueDaysText: String = "Bills Due in 3 Days!",
    val reservedAmount: Double = 12000.0
)

data class MicroChallenge(
    val id: String = "1",
    val title: String = "Pass on Extra Soda — grow your savings!",
    val emoji: String = "🥤",
    val saveAmount: Double = 150.0,
    val category: String = "Daily Habit",
    val isCompleted: Boolean = false
)

data class AchievementItem(
    val id: String = "1",
    val emoji: String,
    val title: String,
    val subtitle: String,
    val isUnlocked: Boolean = true,
    val progressPercent: Int = 100
)

data class SpareChangeTransaction(
    val merchant: String = "Naivas purchase",
    val spentAmount: Double = 370.0,
    val roundedTo: Int = 50,
    val autoSavedAmount: Double = 30.0
)
