package com.example.kksl.data.provider.adapters

import com.example.kksl.data.provider.core.FinancialProvider
import com.example.kksl.data.provider.model.AccountAuthRequest
import com.example.kksl.data.provider.model.AccountAuthResult
import com.example.kksl.data.provider.model.FundAllocationRequest
import com.example.kksl.data.provider.model.FundAllocationResult
import com.example.kksl.data.provider.model.FundReleaseResult
import com.example.kksl.data.provider.model.FundRestrictionRequest
import com.example.kksl.data.provider.model.FundRestrictionResult
import com.example.kksl.data.provider.model.ProviderBalanceResult
import com.example.kksl.data.provider.model.ProviderCapability
import com.example.kksl.data.provider.model.ProviderOperationStatus
import com.example.kksl.data.provider.model.ProviderTransactionResult
import com.example.kksl.data.provider.model.ReconciliationResult

class AppLevelLocalProviderAdapter : FinancialProvider {

    override val providerId: String = "APP_LEVEL_LOCAL"
    override val providerName: String = "Mode A: Application-Level In-App Engine"
    override val partnerLicense: String = "In-App Spending & Allocation Tracker"

    override val capabilities: List<ProviderCapability> = listOf(
        ProviderCapability.BALANCE_QUERY,
        ProviderCapability.AUTOMATED_VAULT_ALLOCATION,
        ProviderCapability.RECONCILIATION
    )

    override suspend fun linkAccount(authRequest: AccountAuthRequest): AccountAuthResult {
        return AccountAuthResult(
            isSuccess = true,
            providerAccountId = "LOCAL_ACC_${authRequest.phoneNumber.takeLast(4)}",
            accessToken = "LOCAL_APP_TOKEN",
            message = "Application-level local account registered."
        )
    }

    override suspend fun queryBalance(accountNumber: String): ProviderBalanceResult {
        return ProviderBalanceResult(
            isSuccess = true,
            accountNumber = accountNumber,
            availableBalance = 0.0,
            reservedBalance = 0.0,
            lastSyncedTimestamp = System.currentTimeMillis()
        )
    }

    override suspend fun initiateFundAllocation(request: FundAllocationRequest): FundAllocationResult {
        return FundAllocationResult(
            isSuccess = true,
            transactionId = request.transactionId,
            providerReceiptNumber = "APP_LOCAL_ALLOCATION",
            status = ProviderOperationStatus.SUCCESS,
            message = "In-app allocation of KES ${request.amount.toInt()} tracked locally."
        )
    }

    override suspend fun applyFundRestriction(request: FundRestrictionRequest): FundRestrictionResult {
        return FundRestrictionResult(
            isSuccess = true,
            restrictionId = request.restrictionId,
            providerLockRef = "APP_LOCAL_CAP",
            isHardLocked = false,
            message = "In-app spending cap applied. Note: Does not restrict external bank/M-Pesa accounts."
        )
    }

    override suspend fun releaseFundRestriction(restrictionId: String): FundReleaseResult {
        return FundReleaseResult(
            isSuccess = true,
            restrictionId = restrictionId,
            releasedAmount = 0.0,
            message = "In-app restriction released."
        )
    }

    override suspend fun queryTransactionStatus(transactionId: String): ProviderTransactionResult {
        return ProviderTransactionResult(
            transactionId = transactionId,
            providerReceiptNumber = "APP_LOCAL_TX",
            status = ProviderOperationStatus.SUCCESS,
            amount = 0.0,
            timestamp = System.currentTimeMillis()
        )
    }

    override suspend fun reconcileAccount(accountNumber: String, localAppBalance: Double): ReconciliationResult {
        return ReconciliationResult(
            accountNumber = accountNumber,
            isReconciled = true,
            localAppBalance = localAppBalance,
            providerBalance = localAppBalance,
            differenceAmount = 0.0,
            timestamp = System.currentTimeMillis()
        )
    }
}
