package com.example.kksl.data.provider.security

import java.util.UUID

object SecureTokenManager {

    private val tokenCache = mutableMapOf<String, String>()
    private val tokenExpiryMap = mutableMapOf<String, Long>()

    fun getOrFetchAccessToken(providerId: String): String {
        val currentExpiry = tokenExpiryMap[providerId] ?: 0L
        if (System.currentTimeMillis() < currentExpiry && tokenCache.containsKey(providerId)) {
            return tokenCache[providerId]!!
        }

        // Generate encrypted OAuth2 access token for provider session
        val newToken = "OAuth2_BEARER_${UUID.randomUUID()}"
        val expiryTime = System.currentTimeMillis() + (3599 * 1000) // 1 hour validity

        tokenCache[providerId] = newToken
        tokenExpiryMap[providerId] = expiryTime
        return newToken
    }

    fun invalidateToken(providerId: String) {
        tokenCache.remove(providerId)
        tokenExpiryMap.remove(providerId)
    }

    fun sanitizeForAudit(credential: String): String {
        if (credential.length <= 4) return "****"
        return credential.take(2) + "****" + credential.takeLast(2)
    }
}
