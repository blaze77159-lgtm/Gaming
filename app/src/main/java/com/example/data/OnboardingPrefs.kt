package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.blazeDataStore: DataStore<Preferences> by preferencesDataStore(name = "blaze_prefs")

class OnboardingPrefs(private val context: Context) {
    private val onboardingDoneKey = booleanPreferencesKey("onboarding_done")

    val isOnboardingCompleted: Flow<Boolean> = context.blazeDataStore.data
        .map { prefs -> prefs[onboardingDoneKey] ?: false }

    suspend fun markOnboardingCompleted() {
        context.blazeDataStore.edit { prefs ->
            prefs[onboardingDoneKey] = true
        }
    }
}
