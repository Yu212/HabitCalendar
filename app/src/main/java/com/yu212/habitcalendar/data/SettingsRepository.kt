package com.yu212.habitcalendar.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val selectedCalendarKey = longPreferencesKey("selected_calendar_id")

    val selectedCalendarId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[selectedCalendarKey]
    }

    suspend fun setSelectedCalendarId(id: Long) {
        context.dataStore.edit { prefs ->
            prefs[selectedCalendarKey] = id
        }
    }

    suspend fun clearSelectedCalendarId() {
        context.dataStore.edit { prefs ->
            prefs.remove(selectedCalendarKey)
        }
    }
}
