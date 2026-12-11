package com.example.automap.data.model

data class Chat(
    val id: String,
    val userName: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int = 0
)