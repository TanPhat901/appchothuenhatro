package com.example.timnhatroapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.timnhatroapp.util.ChatRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import com.example.timnhatroapp.model.Message
import com.example.timnhatroapp.model.ChatSession

class ChatViewModel(private val repository: ChatRepository) : ViewModel() {
    // StateFlow to observe messages in the chat
    val messages: StateFlow<List<Message>> = repository.messages

    // Send message method
    fun sendMessage(chatSessionId: String, senderId: String, receiverId: String, content: String) {
        viewModelScope.launch {
            val message = Message(
                id = UUID.randomUUID().toString(),
                senderId = senderId,
                receiverId = receiverId,
                content = content,
                timestamp = System.currentTimeMillis()
            )
            repository.sendMessage(chatSessionId, message)
        }
    }

    // Listen for new messages in the chat session
    fun listenForMessages(chatSessionId: String) {
        viewModelScope.launch {
            repository.listenForMessages(chatSessionId)
        }
    }

    // Create chat session, making this a suspending function to properly return sessionId
    suspend fun createChatSession(tenantId: String, landlordId: String, propertyId: String): String {
        val session = ChatSession(
            sessionId = "", // Initially empty, will be updated by the repository
            tenantId = tenantId,
            landlordId = landlordId,
            propertyId = propertyId
        )
        // Wait for the repository to create the session and return the sessionId
        return repository.createChatSession(session)
    }
}
