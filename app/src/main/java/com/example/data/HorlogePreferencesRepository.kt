package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.horlogeDataStore: DataStore<Preferences> by preferencesDataStore(name = "horloge_prefs")

class HorlogePreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SWEEP_SECOND_HAND = booleanPreferencesKey("sweep_second_hand")
        val DISPLAY_MODE = stringPreferencesKey("display_mode")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val WORLD_CITY_IDS = stringPreferencesKey("world_city_ids")
    }

    private val safePreferences: Flow<Preferences> = context.horlogeDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val settingsFlow: Flow<ClockSettings> = safePreferences.map { prefs ->
        ClockSettings(
            is24HourFormat = prefs[Keys.IS_24_HOUR] ?: true,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
            sweepSecondHand = prefs[Keys.SWEEP_SECOND_HAND] ?: true,
            displayMode = prefs[Keys.DISPLAY_MODE]
                ?.let { runCatching { ClockDisplayMode.valueOf(it) }.getOrNull() }
                ?: ClockDisplayMode.ANALOG,
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.DARK,
            keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: false,
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true
        )
    }

    val savedWorldCityIdsFlow: Flow<List<String>> = safePreferences.map { prefs ->
        val raw = prefs[Keys.WORLD_CITY_IDS]
        if (raw == null) {
            WorldCityCatalog.defaultCityIds
        } else if (raw.isBlank()) {
            emptyList()
        } else {
            raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
    }

    suspend fun updateIs24Hour(value: Boolean) {
        context.horlogeDataStore.edit { it[Keys.IS_24_HOUR] = value }
    }

    suspend fun updateShowSeconds(value: Boolean) {
        context.horlogeDataStore.edit { it[Keys.SHOW_SECONDS] = value }
    }

    suspend fun updateSweepSecondHand(value: Boolean) {
        context.horlogeDataStore.edit { it[Keys.SWEEP_SECOND_HAND] = value }
    }

    suspend fun updateDisplayMode(mode: ClockDisplayMode) {
        context.horlogeDataStore.edit { it[Keys.DISPLAY_MODE] = mode.name }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.horlogeDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateKeepScreenAwake(value: Boolean) {
        context.horlogeDataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = value }
    }

    suspend fun updateHapticFeedback(value: Boolean) {
        context.horlogeDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = value }
    }

    suspend fun saveWorldCityIds(ids: List<String>) {
        context.horlogeDataStore.edit { it[Keys.WORLD_CITY_IDS] = ids.joinToString(",") }
    }
}
