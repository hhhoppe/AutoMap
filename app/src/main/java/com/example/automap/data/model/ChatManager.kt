package com.example.automap.data

import com.example.automap.data.model.Chat
import com.example.automap.data.model.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ChatManager {
    private val chatMessages = mutableMapOf<String, MutableList<Message>>()

    private val unreadCounts = mutableMapOf<String, Int>()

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

        unreadCounts["2"] = 1
        unreadCounts["3"] = 1
        unreadCounts["4"] = 1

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
        unreadCounts[chatId] = 0
        updateChats()
    }

    private fun updateChats() {
        val updatedChats = listOf(
            createChat("1", "Александр", "12:30"),
            createChat("2", "Руслан", "Вчера"),
            createChat("3", "Петр", "Вчера"),
            createChat("4", "Роман", "Пн")
        )
        _chatsFlow.value = updatedChats
    }

    private fun createChat(id: String, name: String, time: String): Chat {
        val messages = chatMessages[id] ?: mutableListOf()
        val lastText = messages.lastOrNull()?.text ?: ""
        val unread = unreadCounts[id] ?: 0
        return Chat(id, name, lastText, time, unread)
    }
}