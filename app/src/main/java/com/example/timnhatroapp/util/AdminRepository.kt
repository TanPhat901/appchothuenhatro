package com.example.timnhatroapp.util

import android.util.Log
import com.example.timnhatroapp.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await

interface AdminRepository {
    val users: Flow<List<User>>
    suspend fun loadUsers()
    suspend fun changeAccountType(user: User, newType: String): Result<Unit>
    suspend fun deleteUser(user: User): Result<Unit>
    suspend fun checkAdmin(userId: String): Boolean
}

class AdminRepositoryImpl : AdminRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val _users = MutableStateFlow<List<User>>(emptyList())
    override val users: Flow<List<User>> = _users
    private val TAG = "AdminRepositoryImpl"

    override suspend fun loadUsers() {
        try {
            val snapshot = firestore.collection("users").get().await()
            val userList = snapshot.documents.mapNotNull { doc ->
                val user = doc.toObject(User::class.java)
                if (user?.accountType != "Quản trị") user else null
            }
            _users.value = userList
            Log.d(TAG, "Loaded ${userList.size} users")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading users: $e")
            _users.value = emptyList()
        }
    }

    override suspend fun changeAccountType(user: User, newType: String): Result<Unit> {
        return try {
            if (newType !in listOf("Người thuê", "Chủ trọ")) {
                throw IllegalArgumentException("Invalid account type: $newType")
            }
            firestore.collection("users")
                .document(user.uid)
                .update("accountType", newType)
                .await()
            Log.d(TAG, "Changed account type for ${user.uid} to $newType")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error changing account type for ${user.uid}: $e")
            Result.failure(e)
        }
    }

    override suspend fun deleteUser(user: User): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(user.uid)
                .delete()
                .await()
            Log.d(TAG, "Deleted user ${user.uid}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting user ${user.uid}: $e")
            Result.failure(e)
        }
    }

    override suspend fun checkAdmin(userId: String): Boolean {
        return try {
            val doc = firestore.collection("users")
                .document(userId)
                .get()
                .await()
            doc.getString("accountType") == "Admin"
        } catch (e: Exception) {
            Log.e(TAG, "Error checking admin for $userId: $e")
            false
        }
    }
}