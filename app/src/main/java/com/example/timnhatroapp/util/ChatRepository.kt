package com.example.timnhatroapp.util

import com.example.timnhatroapp.model.ChatSession
import com.example.timnhatroapp.model.Message
import kotlinx.coroutines.flow.StateFlow

interface ChatRepository {
    val messages: StateFlow<List<Message>>
    suspend fun sendMessage(chatSessionId: String, message: Message)
    fun listenForMessages(chatSessionId: String)
    suspend fun createChatSession(session: ChatSession): String
}