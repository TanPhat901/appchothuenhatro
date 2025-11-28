package com.example.timnhatroapp.model

data class Message(
    val id: String = "",
    val content: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val timestamp: Long = 0,
    val senderName: String? = null
)