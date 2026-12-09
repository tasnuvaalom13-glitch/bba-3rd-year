package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SourceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studyDataStore by preferencesDataStore(name = "bba_accounting_prefs")

enum class ThemePreference(val labelBn: String, val labelEn: String) {
    SYSTEM("সিস্টেম থিম", "System Default"),
    LIGHT("লাইট মোড", "Light Mode"),
    DARK("ডার্ক মোড", "Dark Mode")
}

class PreferencesManager(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val sourceModeKey = stringPreferencesKey("default_source_mode")

    val themePreference: Flow<ThemePreference> = context.studyDataStore.data.map { prefs ->
        val raw = prefs[themeKey]
        ThemePreference.entries.firstOrNull { it.name == raw } ?: ThemePreference.SYSTEM
    }

    val defaultSourceMode: Flow<SourceMode> = context.studyDataStore.data.map { prefs ->
        val raw = prefs[sourceModeKey]
        SourceMode.entries.firstOrNull { it.name == raw } ?: SourceMode.SMART
    }

    suspend fun setThemePreference(mode: ThemePreference) {
        context.studyDataStore.edit { prefs ->
            prefs[themeKey] = mode.name
        }
    }

    suspend fun setDefaultSourceMode(mode: SourceMode) {
        context.studyDataStore.edit { prefs ->
            prefs[sourceModeKey] = mode.name
        }
    }
}
