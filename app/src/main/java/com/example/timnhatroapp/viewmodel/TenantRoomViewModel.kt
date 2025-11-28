package com.example.timnhatroapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.timnhatroapp.model.Room
import com.example.timnhatroapp.util.ListRoomRepository
import kotlinx.coroutines.launch

class TenantRoomViewModel : ViewModel() {
    private val repository = ListRoomRepository()
    private val _rooms = MutableLiveData<List<Room>>()
    val rooms: LiveData<List<Room>> get() = _rooms

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    fun loadAvailableRooms() {
        viewModelScope.launch {
            try {
                val roomsList = repository.getAvailableRooms()
                _rooms.value = roomsList
            } catch (e: Exception) {
                _error.value = "Lỗi khi tải dữ liệu: ${e.message}"
            }
        }
    }
}