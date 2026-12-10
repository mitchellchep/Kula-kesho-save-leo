package com.example.kksl.data.provider.sandbox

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

enum class SandboxScenario {
    SUCCESS,
    FAILED_INSUFFICIENT_FUNDS,
    TIMEOUT_CALLBACK,
    RECONCILIATION_MISMATCH
}

class MpesaDarajaSandboxAdapter(
    var activeScenario: SandboxScenario = SandboxScenario.SUCCESS
) : FinancialProvider {

    override val providerId: String = "MPESA_DARAJA_SANDBOX"
    override val providerName: String = "Safaricom M-Pesa Daraja Sandbox (Test Environment)"
    override val partnerLicense: String = "Safaricom Daraja Developer Sandbox (Shortcode 174379)"

    override val capabilities: List<ProviderCapability> = listOf(
        ProviderCapability.ACCOUNT_LINKING,
        ProviderCapability.BALANCE_QUERY,
        ProviderCapability.STK_PUSH_PAYMENT,
        ProviderCapability.AUTOMATED_VAULT_ALLOCATION,
        ProviderCapability.RESTRICTED_FUND_LOCK,
        ProviderCapability.STATUS_CALLBACK_SYNC,
        ProviderCapability.RECONCILIATION
    )

    override suspend fun linkAccount(authRequest: AccountAuthRequest): AccountAuthResult {
        val token = SecureTokenManager.getOrFetchAccessToken(providerId)
        val sanitizedPhone = SecureTokenManager.sanitizeForAudit(authRequest.phoneNumber)
        return AccountAuthResult(
            isSuccess = true,
            providerAccountId = "SANDBOX_ACC_${authRequest.phoneNumber.takeLast(4)}",
            accessToken = token,
            message = "Sandbox M-Pesa account $sanitizedPhone linked successfully via Daraja Test Passkey."
        )
    }

    override suspend fun queryBalance(accountNumber: String): ProviderBalanceResult {
        val available = if (activeScenario == SandboxScenario.FAILED_INSUFFICIENT_FUNDS) 10.0 else 2500.0
        val reserved = 12000.0
        return ProviderBalanceResult(
            isSuccess = true,
            accountNumber = accountNumber,
            availableBalance = available,
            reservedBalance = reserved,
            lastSyncedTimestamp = System.currentTimeMillis()
        )
    }

    override suspend fun initiateFundAllocation(request: FundAllocationRequest): FundAllocationResult {
        return when (activeScenario) {
            SandboxScenario.SUCCESS -> {
                val receipt = "WSB${(100000..999999).random()}SAND"
                FundAllocationResult(
                    isSuccess = true,
                    transactionId = request.transactionId,
                    providerReceiptNumber = receipt,
                    status = ProviderOperationStatus.SUCCESS,
                    message = "Sandbox STK Push of KES ${request.amount.toInt()} confirmed! Receipt: $receipt"
                )
            }
            SandboxScenario.FAILED_INSUFFICIENT_FUNDS -> {
                FundAllocationResult(
                    isSuccess = false,
                    transactionId = request.transactionId,
                    providerReceiptNumber = null,
                    status = ProviderOperationStatus.FAILED,
                    message = "Sandbox STK Push Failed: Insufficient funds in test account."
                )
            }
            SandboxScenario.TIMEOUT_CALLBACK -> {
                FundAllocationResult(
                    isSuccess = false,
                    transactionId = request.transactionId,
                    providerReceiptNumber = null,
                    status = ProviderOperationStatus.PENDING,
                    message = "Sandbox STK Push Timed Out: User did not enter PIN on handset within 60s."
                )
            }
            SandboxScenario.RECONCILIATION_MISMATCH -> {
                val receipt = "WSB_MISMATCH_${(100..999).random()}"
                FundAllocationResult(
                    isSuccess = true,
                    transactionId = request.transactionId,
                    providerReceiptNumber = receipt,
                    status = ProviderOperationStatus.SUCCESS,
                    message = "Sandbox allocation succeeded with reconciliation flag."
                )
            }
        }
    }

    override suspend fun applyFundRestriction(request: FundRestrictionRequest): FundRestrictionResult {
        val lockRef = "SANDBOX_LOCK_${UUID.randomUUID().toString().take(6).uppercase()}"
        return FundRestrictionResult(
            isSuccess = true,
            restrictionId = request.restrictionId,
            providerLockRef = lockRef,
            isHardLocked = true,
            message = "Sandbox fund restriction applied for KES ${request.amount.toInt()}. Lock Ref: $lockRef"
        )
    }

    override suspend fun releaseFundRestriction(restrictionId: String): FundReleaseResult {
        return FundReleaseResult(
            isSuccess = true,
            restrictionId = restrictionId,
            releasedAmount = 0.0,
            message = "Sandbox fund restriction $restrictionId released upon test release condition."
        )
    }

    override suspend fun queryTransactionStatus(transactionId: String): ProviderTransactionResult {
        return ProviderTransactionResult(
            transactionId = transactionId,
            providerReceiptNumber = "WSB901SAND",
            status = if (activeScenario == SandboxScenario.SUCCESS) ProviderOperationStatus.SUCCESS else ProviderOperationStatus.FAILED,
            amount = 300.0,
            timestamp = System.currentTimeMillis()
        )
    }

    override suspend fun reconcileAccount(accountNumber: String, localAppBalance: Double): ReconciliationResult {
        val providerBalance = if (activeScenario == SandboxScenario.RECONCILIATION_MISMATCH) localAppBalance + 100.0 else localAppBalance
        val isMatched = providerBalance == localAppBalance
        return ReconciliationResult(
            accountNumber = accountNumber,
            isReconciled = isMatched,
            localAppBalance = localAppBalance,
            providerBalance = providerBalance,
            differenceAmount = providerBalance - localAppBalance,
            timestamp = System.currentTimeMillis()
        )
    }
}
