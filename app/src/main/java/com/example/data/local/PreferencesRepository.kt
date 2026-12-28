package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.lafiaDataStore: DataStore<Preferences> by preferencesDataStore(name = "lafia_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val AUTO_CHECK = booleanPreferencesKey("auto_check_enabled")
        val CHECK_INTERVAL_HOURS = intPreferencesKey("check_interval_hours")
        val NOTIFY_EXEMPTIONS = booleanPreferencesKey("notify_on_exemptions")
        val NOTIFY_DAY_BEFORE = booleanPreferencesKey("notify_day_before")
        val RESTRICTION_WINDOW = stringPreferencesKey("restriction_window_label")
        val LAST_FULL_SYNC = longPreferencesKey("last_full_sync_millis")
        val LAST_REMINDER_MONTH = stringPreferencesKey("last_reminder_month_key")
        val SEEN_PERMISSION_PROMPT = booleanPreferencesKey("seen_permission_prompt")
    }

    val preferences: Flow<AlertPreferences> = context.lafiaDataStore.data.map { prefs ->
        AlertPreferences(
            autoCheckEnabled = prefs[Keys.AUTO_CHECK] ?: true,
            checkIntervalHours = prefs[Keys.CHECK_INTERVAL_HOURS] ?: 6,
            notifyOnExemptions = prefs[Keys.NOTIFY_EXEMPTIONS] ?: true,
            notifyDayBefore = prefs[Keys.NOTIFY_DAY_BEFORE] ?: true,
            restrictionWindowLabel = prefs[Keys.RESTRICTION_WINDOW] ?: "7:00 AM – 10:00 AM",
            lastFullSyncMillis = prefs[Keys.LAST_FULL_SYNC] ?: 0L,
            hasSeenPermissionPrompt = prefs[Keys.SEEN_PERMISSION_PROMPT] ?: false,
        )
    }

    suspend fun currentPreferences(): AlertPreferences = preferences.first()

    suspend fun setAutoCheckEnabled(enabled: Boolean) {
        context.lafiaDataStore.edit { it[Keys.AUTO_CHECK] = enabled }
    }

    suspend fun setCheckIntervalHours(hours: Int) {
        context.lafiaDataStore.edit { it[Keys.CHECK_INTERVAL_HOURS] = hours.coerceIn(6, 24) }
    }

    suspend fun setNotifyOnExemptions(enabled: Boolean) {
        context.lafiaDataStore.edit { it[Keys.NOTIFY_EXEMPTIONS] = enabled }
    }

    suspend fun setNotifyDayBefore(enabled: Boolean) {
        context.lafiaDataStore.edit { it[Keys.NOTIFY_DAY_BEFORE] = enabled }
    }

    suspend fun setLastFullSyncMillis(millis: Long) {
        context.lafiaDataStore.edit { it[Keys.LAST_FULL_SYNC] = millis }
    }

    suspend fun setSeenPermissionPrompt(seen: Boolean) {
        context.lafiaDataStore.edit { it[Keys.SEEN_PERMISSION_PROMPT] = seen }
    }

    suspend fun getLastReminderMonthKey(): String? {
        return context.lafiaDataStore.data.first()[Keys.LAST_REMINDER_MONTH]
    }

    suspend fun setLastReminderMonthKey(monthKey: String) {
        context.lafiaDataStore.edit { it[Keys.LAST_REMINDER_MONTH] = monthKey }
    }
}
