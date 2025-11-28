package com.example.timnhatroapp.util

import android.util.Log
import com.example.timnhatroapp.model.ChatSession
import com.example.timnhatroapp.model.Message
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

class ChatRepositoryImpl : ChatRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    override val messages: StateFlow<List<Message>> = _messages
    private val TAG = "ChatRepositoryImpl"
    private val userNameCache = mutableMapOf<String, String>()

    override suspend fun sendMessage(chatSessionId: String, message: Message) {
        if (chatSessionId.isEmpty()) {
            Log.e(TAG, "Chat session ID is empty")
            throw IllegalArgumentException("Chat session ID cannot be empty")
        }
        val path = "chat_sessions/$chatSessionId/messages/${message.id}"
        Log.d(TAG, "Sending message to $path: $message")
        try {
            val senderName = getUserName(message.senderId)
            val messageWithSenderName = message.copy(senderName = senderName)
            firestore.collection("chat_sessions")
                .document(chatSessionId)
                .collection("messages")
                .document(message.id)
                .set(messageWithSenderName)
                .await()
            Log.d(TAG, "Message sent successfully to $path")
        } catch (e: Exception) {
            Log.e(TAG, "Error sending message to $path: ${e.message}", e)
            throw e
        }
    }

    override fun listenForMessages(chatSessionId: String) {
        if (chatSessionId.isEmpty()) {
            Log.e(TAG, "Chat session ID is empty")
            throw IllegalArgumentException("Chat session ID cannot be empty")
        }
        val path = "chat_sessions/$chatSessionId/messages"
        Log.d(TAG, "Listening for messages at $path")
        firestore.collection("chat_sessions")
            .document(chatSessionId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening for messages at $path: ${error.message}", error)
                    // Không xóa danh sách tin nhắn hiện tại
                    return@addSnapshotListener
                }
                if (snapshot == null || snapshot.isEmpty) {
                    Log.d(TAG, "No messages found at $path")
                    _messages.value = emptyList()
                    return@addSnapshotListener
                }
                try {
                    val messages = snapshot.documents.mapNotNull { doc ->
                        val message = doc.toObject(Message::class.java) ?: return@mapNotNull null
                        // Gọi getUserName đồng bộ nếu đã có trong cache, nếu không thì bất đồng bộ
                        val senderName = userNameCache[message.senderId] ?: runBlocking(Dispatchers.IO) {
                            getUserName(message.senderId)
                        }
                        message.copy(senderName = senderName)
                    }
                    Log.d(TAG, "Received ${messages.size} messages at $path: $messages")
                    _messages.value = messages
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing messages at $path: ${e.message}", e)
                    // Không xóa danh sách tin nhắn hiện tại
                }
            }
    }

    override suspend fun createChatSession(session: ChatSession): String {
        Log.d(TAG, "Checking chat session for tenantId=${session.tenantId}, landlordId=${session.landlordId}")
        try {
            val querySnapshot = firestore.collection("chat_sessions")
                .whereEqualTo("tenantId", session.tenantId)
                .whereEqualTo("landlordId", session.landlordId)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                val existingSessionId = querySnapshot.documents[0].id
                Log.d(TAG, "Found existing chat session with ID: $existingSessionId")
                return existingSessionId
            }

            val sessionRef = firestore.collection("chat_sessions").document()
            val newSession = session.copy(sessionId = sessionRef.id)
            sessionRef.set(newSession).await()
            Log.d(TAG, "Created new chat session with ID: ${sessionRef.id}")
            return sessionRef.id
        } catch (e: Exception) {
            Log.e(TAG, "Error creating/checking chat session: ${e.message}", e)
            throw e
        }
    }

    private suspend fun getUserName(userId: String): String {
        if (userId.isEmpty()) {
            Log.e(TAG, "UserId is empty")
            return "Không xác định"
        }
        userNameCache[userId]?.let {
            Log.d(TAG, "Lấy tên từ cache cho userId=$userId: $it")
            return it
        }
        try {
            val userDoc = firestore.collection("users")
                .document(userId)
                .get()
                .await()
            if (!userDoc.exists()) {
                Log.e(TAG, "Document users/$userId không tồn tại")
                return "Không xác định"
            }
            val data = userDoc.data
            Log.d(TAG, "Dữ liệu document users/$userId: $data")
            val name = userDoc.getString("username")
                ?: userDoc.getString("name")
                ?: userDoc.getString("fullName")
                ?: userDoc.getString("displayName")
                ?: "Không xác định"
            Log.d(TAG, "Lấy tên từ Firestore cho userId=$userId: $name")
            userNameCache[userId] = name
            return name
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi lấy tên cho userId=$userId: ${e.message}", e)
            return "Không xác định"
        }
    }

    fun clearUserNameCache() {
        Log.d(TAG, "Xóa userNameCache")
        userNameCache.clear()
    }
}