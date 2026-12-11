package com.example.automap

import androidx.lifecycle.ViewModel
import com.example.automap.data.ChatManager
import com.example.automap.data.model.Chat
import kotlinx.coroutines.flow.StateFlow

class ChatsViewModel : ViewModel() {
    val chats: StateFlow<List<Chat>> = ChatManager.chatsFlow

    fun markAsRead(chatId: String) {
        ChatManager.markAsRead(chatId)
    }
}