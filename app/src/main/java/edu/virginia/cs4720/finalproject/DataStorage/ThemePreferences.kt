package edu.virginia.cs4720.finalproject.DataStorage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hooshungry_prefs")

class ThemePreferences(private val context: Context) {
    companion object {
        val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
        val DEFAULT_RADIUS_MILES_KEY = floatPreferencesKey("default_radius_miles")
        val SHOW_MAP_BY_DEFAULT_KEY = booleanPreferencesKey("show_map_by_default")
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DARK_THEME_KEY] ?: false
    }

    val defaultRadiusMiles: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[DEFAULT_RADIUS_MILES_KEY] ?: 5.0f
    }

    val showMapByDefault: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SHOW_MAP_BY_DEFAULT_KEY] ?: false
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DARK_THEME_KEY] = enabled
        }
    }

    suspend fun setDefaultRadiusMiles(radius: Float) {
        context.dataStore.edit { prefs ->
            prefs[DEFAULT_RADIUS_MILES_KEY] = radius
        }
    }

    suspend fun setShowMapByDefault(showMap: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[SHOW_MAP_BY_DEFAULT_KEY] = showMap
        }
    }
}