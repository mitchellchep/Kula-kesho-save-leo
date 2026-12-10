package com.example.kksl.data.provider.core

import com.example.kksl.data.provider.model.AccountAuthRequest
import com.example.kksl.data.provider.model.AccountAuthResult
import com.example.kksl.data.provider.model.FundAllocationRequest
import com.example.kksl.data.provider.model.FundAllocationResult
import com.example.kksl.data.provider.model.FundReleaseResult
import com.example.kksl.data.provider.model.FundRestrictionRequest
import com.example.kksl.data.provider.model.FundRestrictionResult
import com.example.kksl.data.provider.model.ProviderBalanceResult
import com.example.kksl.data.provider.model.ProviderCapability
import com.example.kksl.data.provider.model.ProviderTransactionResult
import com.example.kksl.data.provider.model.ReconciliationResult

interface FinancialProvider {
    val providerId: String
    val providerName: String
    val partnerLicense: String
    val capabilities: List<ProviderCapability>

    suspend fun linkAccount(authRequest: AccountAuthRequest): AccountAuthResult
    suspend fun queryBalance(accountNumber: String): ProviderBalanceResult
    suspend fun initiateFundAllocation(request: FundAllocationRequest): FundAllocationResult
    suspend fun applyFundRestriction(request: FundRestrictionRequest): FundRestrictionResult
    suspend fun releaseFundRestriction(restrictionId: String): FundReleaseResult
    suspend fun queryTransactionStatus(transactionId: String): ProviderTransactionResult
    suspend fun reconcileAccount(accountNumber: String, localAppBalance: Double): ReconciliationResult
}
