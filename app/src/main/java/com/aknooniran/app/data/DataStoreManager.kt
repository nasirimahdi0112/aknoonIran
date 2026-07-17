package com.aknooniran.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "logo_settings")

class DataStoreManager(private val context: Context) {
    
    companion object {
        private val KEY_OFFSET_X = floatPreferencesKey("logo_offset_x")
        private val KEY_OFFSET_Y = floatPreferencesKey("logo_offset_y")
        private val KEY_OPACITY = floatPreferencesKey("logo_opacity")
        private val KEY_SCALE = floatPreferencesKey("logo_scale")
    }
    
    // Flow to observe logo settings
    val logoSettingsFlow: Flow<LogoSettings> = context.dataStore.data.map { preferences ->
        LogoSettings(
            offsetX = preferences[KEY_OFFSET_X] ?: 0f,
            offsetY = preferences[KEY_OFFSET_Y] ?: 0f,
            opacity = preferences[KEY_OPACITY] ?: 0.8f,
            scale = preferences[KEY_SCALE] ?: 1.0f
        )
    }
    
    // Save logo settings
    suspend fun saveLogoSettings(settings: LogoSettings) {
        context.dataStore.edit { preferences ->
            preferences[KEY_OFFSET_X] = settings.offsetX
            preferences[KEY_OFFSET_Y] = settings.offsetY
            preferences[KEY_OPACITY] = settings.opacity
            preferences[KEY_SCALE] = settings.scale
        }
    }
}

data class LogoSettings(
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val opacity: Float = 0.8f,
    val scale: Float = 1.0f
)
