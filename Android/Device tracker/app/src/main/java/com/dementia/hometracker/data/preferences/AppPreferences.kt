package com.dementia.hometracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val GLOBAL_ALERT_MINUTES = intPreferencesKey("global_alert_minutes")
        val HIGH_CONTRAST_ENABLED = booleanPreferencesKey("high_contrast_enabled")
        val BACKGROUND_SCANNING = booleanPreferencesKey("background_scanning")
        val CLEANUP_DAYS = intPreferencesKey("cleanup_days")
        val CAREGIVER_PIN = stringPreferencesKey("caregiver_pin")
    }

    val globalAlertMinutes: Flow<Int> = context.dataStore.data.map {
        it[Keys.GLOBAL_ALERT_MINUTES] ?: 60
    }

    val highContrastEnabled: Flow<Boolean> = context.dataStore.data.map {
        it[Keys.HIGH_CONTRAST_ENABLED] ?: false
    }

    val backgroundScanningEnabled: Flow<Boolean> = context.dataStore.data.map {
        it[Keys.BACKGROUND_SCANNING] ?: true
    }

    val cleanupDays: Flow<Int> = context.dataStore.data.map {
        it[Keys.CLEANUP_DAYS] ?: 30
    }

    val caregiverPin: Flow<String?> = context.dataStore.data.map {
        it[Keys.CAREGIVER_PIN]
    }

    suspend fun setGlobalAlertMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.GLOBAL_ALERT_MINUTES] = minutes }
    }

    suspend fun setHighContrastEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST_ENABLED] = enabled }
    }

    suspend fun setBackgroundScanningEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BACKGROUND_SCANNING] = enabled }
    }

    suspend fun setCleanupDays(days: Int) {
        context.dataStore.edit { it[Keys.CLEANUP_DAYS] = days }
    }

    suspend fun setCaregiverPin(pin: String?) {
        context.dataStore.edit {
            if (pin == null) it.remove(Keys.CAREGIVER_PIN)
            else it[Keys.CAREGIVER_PIN] = pin
        }
    }
}
