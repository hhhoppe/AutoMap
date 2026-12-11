package com.example.automap

import androidx.lifecycle.ViewModel
import com.example.automap.data.ChatRepository
import com.example.automap.data.model.Chat

class ChatsViewModel : ViewModel() {
    private val repository = ChatRepository()

    fun getChats(): List<Chat> {
        return repository.getChats()
    }
}