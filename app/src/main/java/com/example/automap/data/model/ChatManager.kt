package com.example.automap.data

import com.example.automap.data.model.Chat
import com.example.automap.data.model.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ChatManager {
    private val chatMessages = mutableMapOf<String, MutableList<Message>>()

    private val _chatsFlow = MutableStateFlow<List<Chat>>(emptyList())
    val chatsFlow: StateFlow<List<Chat>> = _chatsFlow.asStateFlow()

    init {
        chatMessages["1"] = mutableListOf(
            Message("1", "Привет! Где собираемся?", "12:00", false),
            Message("2", "На Ленинградской, как обычно", "12:01", true)
        )
        chatMessages["2"] = mutableListOf(
            Message("3", "Крутая тачка на фото", "Вчера", false)
        )
        chatMessages["3"] = mutableListOf(
            Message("4", "Слышал про сходку в пятницу?", "Вчера", false)
        )
        chatMessages["4"] = mutableListOf(
            Message("5", "Кидай координаты", "Пн", false)
        )
        updateChats()
    }

    fun getMessages(chatId: String): MutableList<Message> {
        return chatMessages.getOrPut(chatId) { mutableListOf() }
    }

    fun addMessage(chatId: String, message: Message) {
        chatMessages.getOrPut(chatId) { mutableListOf() }.add(message)
        updateChats()
    }

    fun markAsRead(chatId: String) {
        val chats = _chatsFlow.value.map {
            if (it.id == chatId) it.copy(unreadCount = 0) else it
        }
        _chatsFlow.value = chats
    }

    private fun updateChats() {
        val updatedChats = listOf(
            createChat("1", "Александр", "12:30", 2),
            createChat("2", "Руслан", "Вчера", 0),
            createChat("3", "Петр", "Вчера", 1),
            createChat("4", "Роман", "Пн", 0)
        )
        _chatsFlow.value = updatedChats
    }

    private fun createChat(id: String, name: String, time: String, unread: Int): Chat {
        val messages = chatMessages[id] ?: mutableListOf()
        val lastText = messages.lastOrNull()?.text ?: ""
        return Chat(id, name, lastText, time, unread)
    }
}