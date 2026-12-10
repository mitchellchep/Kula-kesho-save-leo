package com.example.kksl.data.model

enum class EnforcementMode(val displayName: String, val badgeEmoji: String, val shortDescription: String) {
    MODE_A_APP_LEVEL(
        displayName = "Mode A: Application-Level",
        badgeEmoji = "📱",
        shortDescription = "In-app spending limits & tracking. Does not physically restrict external bank/M-Pesa accounts."
    ),
    MODE_B_PROVIDER_INTEGRATED(
        displayName = "Mode B: Provider-Integrated",
        badgeEmoji = "🏦",
        shortDescription = "Live M-Pesa Daraja & Bank partner API integration. Enforces real fund restrictions and locked savings."
    )
}

enum class ProviderTransactionStatus(val displayName: String, val badgeColorHex: String) {
    PENDING_PROVIDER_CONFIRMATION("Pending Provider Confirmation", "#FFA000"),
    CONFIRMED_BY_PROVIDER("Confirmed by Regulated Provider", "#10B981"),
    FAILED_PROVIDER_DECLINED("Failed / Provider Declined", "#EF4444"),
    RECONCILED("Reconciled & Synced", "#3B82F6")
}

data class FinancialProviderStatus(
    val providerName: String = "Safaricom M-Pesa Daraja API",
    val isOnline: Boolean = true,
    val partnerLicense: String = "CBK Regulated PSP / Paybill 400200",
    val supportedCapabilities: List<String> = listOf(
        "Live M-Pesa STK Push",
        "Authorized Account Balance Query",
        "Automated Vault Allocation",
        "Restricted Withdrawal Lock",
        "Transaction Status Callback & Reconciliation"
    ),
    val reconciledBalance: Double = 0.0,
    val lastSyncTimestamp: Long = System.currentTimeMillis()
)
