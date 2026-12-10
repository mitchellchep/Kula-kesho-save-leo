package com.example.kksl.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ExpenseCategory {
    FOOD,
    UTILITIES,
    TRANSPORT,
    ENTERTAINMENT,
    SAVINGS,
    MISC
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "current_user",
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
    val enforcementModeName: String = "MODE_B_PROVIDER_INTEGRATED"
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val timestamp: Long,
    val providerId: String,
    val operationType: String,
    val accountNumber: String,
    val amount: Double,
    val status: String,
    val details: String,
    val providerReceiptNumber: String? = null
)

@Entity(tableName = "chama_groups")
data class ChamaGroupEntity(
    @PrimaryKey val id: String,
    val title: String,
    val destination: String,
    val currentSavedAmount: Double,
    val targetAmount: Double
)

@Entity(tableName = "micro_challenges")
data class MicroChallengeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val emoji: String,
    val saveAmount: Double,
    val category: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val merchant: String,
    val amount: Double,
    val category: ExpenseCategory,
    val timestamp: Long,
    val isAutoSaved: Boolean = false,
    val stkCheckoutRequestId: String? = null,
    val mpesaReceiptNumber: String? = null,
    val status: String = "SUCCESS",
    val providerStatusName: String = "CONFIRMED_BY_PROVIDER",
    val categoryId: String? = null,
    val isDemo: Boolean = false
)

@Entity(tableName = "user_merchant_categories")
data class UserMerchantCategoryEntity(
    @PrimaryKey val normalisedMerchant: String,
    val categoryId: String
)

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey val id: String,
    val title: String,
    val dueDaysText: String,
    val amount: Double,
    val isReserved: Boolean = true
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val emoji: String,
    val estimatedDate: String,
    val currentAmount: Double,
    val targetAmount: Double
)

@Entity(tableName = "chama_members")
data class ChamaMemberEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isCurrentUser: Boolean = false,
    val progressPercent: Int,
    val rank: Int? = null
)

@Entity(tableName = "trusted_contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String
)
