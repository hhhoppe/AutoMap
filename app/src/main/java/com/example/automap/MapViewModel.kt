package com.example.automap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.automap.data.UserRepository
import com.example.automap.data.model.Activity
import com.example.automap.data.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MapViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserRepository(application)

    fun getUsers(): List<User> {
        return repository.getUsers()
    }

    val activitiesFlow = repository.getActivitiesFlow().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun addActivity(activity: Activity) {
        viewModelScope.launch {
            repository.addActivity(activity)
        }
    }
}