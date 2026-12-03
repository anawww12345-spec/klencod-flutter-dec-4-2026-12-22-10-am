package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "yawmi_prefs")

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
  }

  val themeModeFlow: Flow<ThemeMode> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.THEME_MODE]
      runCatching { if (raw != null) ThemeMode.valueOf(raw) else ThemeMode.SYSTEM }
        .getOrDefault(ThemeMode.SYSTEM)
    }

  suspend fun getThemeModeSnapshot(): ThemeMode = themeModeFlow.first()

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
  }

  suspend fun getLastActiveDate(): String? = context.dataStore.data.first()[Keys.LAST_ACTIVE_DATE]

  suspend fun setLastActiveDate(date: String) {
    context.dataStore.edit { prefs -> prefs[Keys.LAST_ACTIVE_DATE] = date }
  }
}
