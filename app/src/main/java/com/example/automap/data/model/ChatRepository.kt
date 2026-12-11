package com.example.automap.data

import com.example.automap.data.model.Chat

class ChatRepository {
    fun getChats(): List<Chat> {
        return listOf(
            Chat("1", "Александр", "Привет! Где собираемся?", "12:30", 2),
            Chat("2", "Руслан", "Крутая тачка на фото", "Вчера", 0),
            Chat("3", "Петр", "Слышал про сходку в пятницу?", "Вчера", 1),
            Chat("4", "Роман", "Кидай координаты", "Пн", 0)
        )
    }
}