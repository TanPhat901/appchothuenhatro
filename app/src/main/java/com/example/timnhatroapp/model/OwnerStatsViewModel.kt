package com.example.timnhatroapp.model

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.timnhatroapp.util.RoomRepository
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class OwnerStatsViewModel : ViewModel() {
    private val repository = RoomRepository()
    private val _stats = MutableLiveData<OwnerStats?>()
    val stats: LiveData<OwnerStats?> = _stats
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    private val TAG = "OwnerStatsViewModel"
    private var listenerRegistration: ListenerRegistration? = null

    data class OwnerStats(
        val totalRooms: Int = 0,
        val availableRooms: Int = 0,
        val rentedRooms: Int = 0,
        val totalPotentialRevenue: Long = 0L,
        val avgPrice: Double = 0.0,
        val avgArea: Double = 0.0,
        val commonAmenities: Map<String, Int> = emptyMap()
    )

    fun loadStats(ownerId: String) {
        if (ownerId.isEmpty()) {
            Log.e(TAG, "Mã ownerId không hợp lệ")
            _error.postValue("Mã người dùng không hợp lệ")
            _isLoading.postValue(false)
            return
        }

        // Dừng listener cũ nếu có
        stopListening()

        viewModelScope.launch {
            _isLoading.postValue(true)
            _error.postValue(null)
            Log.d(TAG, "Bắt đầu lắng nghe thống kê cho ownerId: $ownerId")

            listenerRegistration = repository.listenToRoomsByOwnerId(
                ownerId = ownerId,
                onRoomsChanged = { rooms ->
                    updateStats(rooms)
                },
                onError = { error ->
                    Log.e(TAG, "Lỗi khi lắng nghe phòng: ${error.message}", error)
                    _error.postValue("Lỗi khi tải dữ liệu: ${error.message}")
                    _stats.postValue(null)
                    _isLoading.postValue(false)
                }
            )
        }
    }

    private fun updateStats(rooms: List<Room>) {
        if (rooms.isEmpty()) {
            Log.w(TAG, "Không tìm thấy phòng nào")
            _error.postValue("Không tìm thấy phòng nào cho người dùng này")
            _stats.postValue(null)
            _isLoading.postValue(false)
            return
        }

        val totalRooms = rooms.size
        val availableRooms = rooms.count { it.available }
        val rentedRooms = totalRooms - availableRooms
        val totalPotentialRevenue = rooms.sumOf { room ->
            val price = when {
                room.discountPrice > room.price * 10 -> {
                    Log.w(TAG, "Giá giảm không hợp lệ cho phòng ${room.id}: ${room.discountPrice}")
                    room.price
                }
                room.discountPrice > 0 -> room.discountPrice
                else -> room.price
            }.toLong()
            price
        }
        val avgPrice = if (totalRooms > 0) totalPotentialRevenue / totalRooms.toDouble() else 0.0
        val avgArea = if (totalRooms > 0) rooms.sumOf { it.area } / totalRooms.toDouble() else 0.0
        val amenitiesCount = mutableMapOf<String, Int>()
        rooms.forEach { room ->
            room.amenities.forEach { amenity ->
                amenitiesCount[amenity] = amenitiesCount.getOrDefault(amenity, 0) + 1
            }
        }

        val ownerStats = OwnerStats(
            totalRooms,
            availableRooms,
            rentedRooms,
            totalPotentialRevenue,
            avgPrice,
            avgArea,
            amenitiesCount
        )
        Log.d(TAG, "Cập nhật thống kê: $ownerStats")
        _stats.postValue(ownerStats)
        _isLoading.postValue(false)
    }

    private fun stopListening() {
        listenerRegistration?.remove()
        listenerRegistration = null
        Log.d(TAG, "Đã dừng lắng nghe thay đổi phòng")
    }

    override fun onCleared() {
        super.onCleared()
        stopListening()
    }
}