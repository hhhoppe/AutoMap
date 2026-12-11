package com.example.automap

import androidx.lifecycle.ViewModel
import com.example.automap.data.UserRepository
import com.example.automap.data.model.User

class MapViewModel : ViewModel() {
    private val repository = UserRepository()

    fun getUsers(): List<User> {
        return repository.getUsers()
    }
}