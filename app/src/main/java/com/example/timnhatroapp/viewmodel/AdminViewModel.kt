package com.example.timnhatroapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.timnhatroapp.model.User
import com.example.timnhatroapp.util.AdminRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: AdminRepository) : ViewModel() {
    val users: Flow<List<User>> = repository.users
    private val TAG = "AdminViewModel"

    fun loadUsers() {
        viewModelScope.launch {
            repository.loadUsers()
        }
    }

    fun changeAccountType(user: User, newType: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = repository.changeAccountType(user, newType)
            result.fold(
                onSuccess = {
                    repository.loadUsers()
                    onResult(true, null)
                    Log.d(TAG, "Changed account type for ${user.uid} to $newType")
                },
                onFailure = { e ->
                    onResult(false, e.message)
                    Log.e(TAG, "Failed to change account type for ${user.uid}: $e")
                }
            )
        }
    }

    fun deleteUser(user: User, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteUser(user)
            result.fold(
                onSuccess = {
                    repository.loadUsers()
                    onResult(true, null)
                    Log.d(TAG, "Deleted user ${user.uid}")
                },
                onFailure = { e ->
                    onResult(false, e.message)
                    Log.e(TAG, "Failed to delete user ${user.uid}: $e")
                }
            )
        }
    }

    fun checkAdmin(userId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val isAdmin = repository.checkAdmin(userId)
            onResult(isAdmin)
        }
    }
}