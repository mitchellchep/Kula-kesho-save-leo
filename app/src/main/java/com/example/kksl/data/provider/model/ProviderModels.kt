package com.example.kksl.data.provider.model

enum class ProviderCapability {
    ACCOUNT_LINKING,
    BALANCE_QUERY,
    STK_PUSH_PAYMENT,
    AUTOMATED_VAULT_ALLOCATION,
    RESTRICTED_FUND_LOCK,
    STATUS_CALLBACK_SYNC,
    RECONCILIATION
}

enum class ProviderOperationStatus {
    SUCCESS,
    PENDING,
    FAILED,
    REJECTED
}

data class AccountAuthRequest(
    val phoneNumber: String,
    val accountNumber: String,
    val authPin: String,
    val clientToken: String? = null
)

data class AccountAuthResult(
    val isSuccess: Boolean,
    val providerAccountId: String?,
    val accessToken: String?,
    val message: String
)

data class ProviderBalanceResult(
    val isSuccess: Boolean,
    val accountNumber: String,
    val availableBalance: Double,
    val reservedBalance: Double,
    val lastSyncedTimestamp: Long
)

data class FundAllocationRequest(
    val transactionId: String,
    val sourceAccount: String,
    val targetAccount: String,
    val amount: Double,
    val purpose: String
)

data class FundAllocationResult(
    val isSuccess: Boolean,
    val transactionId: String,
    val providerReceiptNumber: String?,
    val status: ProviderOperationStatus,
    val message: String
)

data class FundRestrictionRequest(
    val restrictionId: String,
    val accountNumber: String,
    val amount: Double,
    val releaseCondition: String,
    val lockUntilTimestamp: Long
)

data class FundRestrictionResult(
    val isSuccess: Boolean,
    val restrictionId: String,
    val providerLockRef: String?,
    val isHardLocked: Boolean,
    val message: String
)

data class FundReleaseResult(
    val isSuccess: Boolean,
    val restrictionId: String,
    val releasedAmount: Double,
    val message: String
)

data class ProviderTransactionResult(
    val transactionId: String,
    val providerReceiptNumber: String?,
    val status: ProviderOperationStatus,
    val amount: Double,
    val timestamp: Long
)

data class ReconciliationResult(
    val accountNumber: String,
    val isReconciled: Boolean,
    val localAppBalance: Double,
    val providerBalance: Double,
    val differenceAmount: Double,
    val timestamp: Long
)
