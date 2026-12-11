package com.example.automap.data

import com.example.automap.data.model.Chat
import com.example.automap.data.model.Message

object ChatManager {
    private val chatMessages = mutableMapOf<String, MutableList<Message>>()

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
    }

    fun getMessages(chatId: String): MutableList<Message> {
        return chatMessages.getOrPut(chatId) { mutableListOf() }
    }

    fun addMessage(chatId: String, message: Message) {
        chatMessages.getOrPut(chatId) { mutableListOf() }.add(message)
    }

    fun getChats(): List<Chat> {
        return listOf(
            Chat("1", "Александр", getLastMessageText("1"), "12:30", 2),
            Chat("2", "Руслан", getLastMessageText("2"), "Вчера", 0),
            Chat("3", "Петр", getLastMessageText("3"), "Вчера", 1),
            Chat("4", "Роман", getLastMessageText("4"), "Пн", 0)
        )
    }

    private fun getLastMessageText(chatId: String): String {
        val messages = chatMessages[chatId] ?: return ""
        return messages.lastOrNull()?.text ?: ""
    }
}