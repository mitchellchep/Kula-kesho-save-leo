package com.example.kksl.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kesho_user_preferences")

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val MONTHLY_BUDGET = doublePreferencesKey("monthly_budget")
        val DAILY_BUDGET_LIMIT = doublePreferencesKey("daily_budget_limit")
        val BIOMETRICS_ENABLED = booleanPreferencesKey("biometrics_enabled")
        val VOICE_TRANSFER_LIMIT = doublePreferencesKey("voice_transfer_limit")
    }

    val userName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.USER_NAME] ?: "Brian Kamau"
    }

    val userPhone: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.USER_PHONE] ?: "+254 712 345 678"
    }

    val monthlyBudget: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[Keys.MONTHLY_BUDGET] ?: 45000.0
    }

    val dailyBudgetLimit: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[Keys.DAILY_BUDGET_LIMIT] ?: 1200.0
    }

    val biometricsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.BIOMETRICS_ENABLED] ?: true
    }

    val voiceTransferLimit: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[Keys.VOICE_TRANSFER_LIMIT] ?: 5000.0
    }

    suspend fun updateVoiceTransferLimit(limit: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VOICE_TRANSFER_LIMIT] = limit
        }
    }

    suspend fun setBiometricsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BIOMETRICS_ENABLED] = enabled
        }
    }
}
