package com.example.automap

import androidx.lifecycle.ViewModel
import com.example.automap.data.UserRepository
import com.example.automap.data.model.Activity
import com.example.automap.data.model.User

class MapViewModel : ViewModel() {
    private val repository = UserRepository()

    fun getUsers(): List<User> {
        return repository.getUsers()
    }

    fun getActivities(): List<Activity> {
        return repository.getActivities()
    }

    fun addActivity(activity: Activity) {
        repository.addActivity(activity)
    }
}