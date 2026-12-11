package com.example.automap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.automap.data.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = UserPreferences(application)

    val userName = preferences.userName.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        "Загрузка..."
    )

    val carModel = preferences.carModel.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        "Загрузка..."
    )

    fun saveUser(name: String, car: String) {
        viewModelScope.launch {
            preferences.saveUserData(name, car)
        }
    }
}