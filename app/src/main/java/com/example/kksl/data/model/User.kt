package com.example.kksl.data.model

data class UserProfile(
    val name: String = "James Mwangi",
    val phone: String = "+254 712 345 678",
    val pin: String = "1234",
    val badge: String = "New Saver 🌱",
    val safeToSpendToday: Double = 0.0,
    val vaultSavingsTotal: Double = 0.0,
    val initialDepositMade: Boolean = false,
    val todayExpensesTotal: Double = 0.0,
    val dailyBudgetUsedPercent: Int = 0,
    val monthlyBudget: Double = 45000.0,
    val fixedBills: Double = 12000.0,
    val score: Int = 0,
    val streakDays: Int = 0,
    val voiceLimit: Double = 5000.0,
    val biometricsEnabled: Boolean = true,
    val enforcementMode: EnforcementMode = EnforcementMode.MODE_B_PROVIDER_INTEGRATED
)

data class TrustedContact(
    val id: String,
    val name: String,
    val phone: String
)
