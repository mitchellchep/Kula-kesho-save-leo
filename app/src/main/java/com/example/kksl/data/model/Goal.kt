package com.example.kksl.data.model

data class SavingsGoal(
    val id: String,
    val title: String,
    val emoji: String,
    val estimatedDate: String,
    val currentAmount: Double,
    val targetAmount: Double
) {
    val progressPercent: Int
        get() = if (targetAmount > 0) ((currentAmount / targetAmount) * 100).toInt() else 0
}
