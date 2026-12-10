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
import com.example.kksl.data.provider.security.SecureTokenManager
import java.util.UUID

class EquityBankProviderAdapter : FinancialProvider {

    override val providerId: String = "EQUITY_BANK_API"
    override val providerName: String = "Equity Bank Open Banking API"
    override val partnerLicense: String = "CBK Regulated Commercial Bank"

    override val capabilities: List<ProviderCapability> = listOf(
        ProviderCapability.ACCOUNT_LINKING,
        ProviderCapability.BALANCE_QUERY,
        ProviderCapability.AUTOMATED_VAULT_ALLOCATION,
        ProviderCapability.RESTRICTED_FUND_LOCK,
        ProviderCapability.STATUS_CALLBACK_SYNC,
        ProviderCapability.RECONCILIATION
    )

    override suspend fun linkAccount(authRequest: AccountAuthRequest): AccountAuthResult {
        val token = SecureTokenManager.getOrFetchAccessToken(providerId)
        return AccountAuthResult(
            isSuccess = true,
            providerAccountId = "EQ_ACC_${authRequest.accountNumber.takeLast(4)}",
            accessToken = token,
            message = "Equity Bank account linked successfully."
        )
    }

    override suspend fun queryBalance(accountNumber: String): ProviderBalanceResult {
        return ProviderBalanceResult(
            isSuccess = true,
            accountNumber = accountNumber,
            availableBalance = 1000.0,
            reservedBalance = 5000.0,
            lastSyncedTimestamp = System.currentTimeMillis()
        )
    }

    override suspend fun initiateFundAllocation(request: FundAllocationRequest): FundAllocationResult {
        val receipt = "EQ${(100000..999999).random()}"
        return FundAllocationResult(
            isSuccess = true,
            transactionId = request.transactionId,
            providerReceiptNumber = receipt,
            status = ProviderOperationStatus.SUCCESS,
            message = "Bank standing order transfer of KES ${request.amount.toInt()} executed. Ref: $receipt"
        )
    }

    override suspend fun applyFundRestriction(request: FundRestrictionRequest): FundRestrictionResult {
        val lockRef = "EQ_LOCK_${UUID.randomUUID().toString().take(8).uppercase()}"
        return FundRestrictionResult(
            isSuccess = true,
            restrictionId = request.restrictionId,
            providerLockRef = lockRef,
            isHardLocked = true,
            message = "Equity Bank term deposit lock applied. Lock Ref: $lockRef"
        )
    }

    override suspend fun releaseFundRestriction(restrictionId: String): FundReleaseResult {
        return FundReleaseResult(
            isSuccess = true,
            restrictionId = restrictionId,
            releasedAmount = 0.0,
            message = "Bank restriction $restrictionId released upon term completion."
        )
    }

    override suspend fun queryTransactionStatus(transactionId: String): ProviderTransactionResult {
        return ProviderTransactionResult(
            transactionId = transactionId,
            providerReceiptNumber = "EQ789123",
            status = ProviderOperationStatus.SUCCESS,
            amount = 500.0,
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
