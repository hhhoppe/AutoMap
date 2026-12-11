package com.example.automap.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        val NAME_KEY = stringPreferencesKey("user_name")
        val CAR_KEY = stringPreferencesKey("user_car")
    }

    val userName = context.dataStore.data.map { prefs ->
        prefs[NAME_KEY] ?: "Сергей"
    }

    val carModel = context.dataStore.data.map { prefs ->
        prefs[CAR_KEY] ?: "ВАЗ 2170"
    }

    suspend fun saveUserData(name: String, car: String) {
        context.dataStore.edit { prefs ->
            prefs[NAME_KEY] = name
            prefs[CAR_KEY] = car
        }
    }
}