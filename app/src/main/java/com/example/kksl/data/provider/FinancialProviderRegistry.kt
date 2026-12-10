package com.example.kksl.data.provider

import com.example.kksl.data.provider.adapters.AppLevelLocalProviderAdapter
import com.example.kksl.data.provider.adapters.EquityBankProviderAdapter
import com.example.kksl.data.provider.adapters.MpesaDarajaProviderAdapter
import com.example.kksl.data.provider.core.FinancialProvider
import com.example.kksl.data.provider.sandbox.MpesaDarajaSandboxAdapter
import com.example.kksl.data.provider.sandbox.SandboxScenario

object FinancialProviderRegistry {

    private val registeredProviders = mutableMapOf<String, FinancialProvider>()
    val sandboxAdapter = MpesaDarajaSandboxAdapter(SandboxScenario.SUCCESS)

    init {
        registerProvider(MpesaDarajaProviderAdapter())
        registerProvider(EquityBankProviderAdapter())
        registerProvider(AppLevelLocalProviderAdapter())
        registerProvider(sandboxAdapter)
    }

    fun registerProvider(provider: FinancialProvider) {
        registeredProviders[provider.providerId] = provider
    }

    fun getProvider(providerId: String): FinancialProvider {
        return registeredProviders[providerId] ?: registeredProviders["MPESA_DARAJA_API"]!!
    }

    fun getAllProviders(): List<FinancialProvider> {
        return registeredProviders.values.toList()
    }

    fun setSandboxScenario(scenario: SandboxScenario) {
        sandboxAdapter.activeScenario = scenario
    }
}
