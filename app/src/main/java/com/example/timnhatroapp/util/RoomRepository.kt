package com.example.timnhatroapp.util

import android.util.Log
import com.example.timnhatroapp.model.Room
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await

class RoomRepository {
    private val db = FirebaseFirestore.getInstance()
    private val roomsCollection = db.collection("rooms")
    private val TAG = "RoomRepository"

    // Phương thức hiện tại để lấy danh sách phòng (giữ nguyên)
    suspend fun getRoomsByOwnerId(ownerId: String): List<Room> {
        return try {
            Log.d(TAG, "Đang lấy danh sách phòng cho ownerId: $ownerId")
            val snapshot = roomsCollection
                .whereEqualTo("ownerId", ownerId)
                .get()
                .await()
            Log.d(TAG, "Truy vấn Firestore trả về ${snapshot.documents.size} tài liệu")
            val rooms = snapshot.documents.mapNotNull { doc ->
                val room = doc.toObject<Room>()
                if (room == null) {
                    Log.w(TAG, "Không thể phân tích tài liệu ${doc.id} thành đối tượng Room")
                }
                room
            }
            Log.d(TAG, "Đã lấy được ${rooms.size} phòng hợp lệ")
            rooms
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi lấy danh sách phòng: ${e.message}", e)
            emptyList()
        }
    }

    // Phương thức mới để lắng nghe thay đổi thời gian thực
    fun listenToRoomsByOwnerId(
        ownerId: String,
        onRoomsChanged: (List<Room>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        Log.d(TAG, "Bắt đầu lắng nghe thay đổi phòng cho ownerId: $ownerId")
        return roomsCollection
            .whereEqualTo("ownerId", ownerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Lỗi khi lắng nghe thay đổi phòng: ${error.message}", error)
                    onError(error)
                    return@addSnapshotListener
                }
                if (snapshot == null) {
                    Log.w(TAG, "Snapshot rỗng cho ownerId: $ownerId")
                    onRoomsChanged(emptyList())
                    return@addSnapshotListener
                }
                val rooms = snapshot.documents.mapNotNull { doc ->
                    val room = doc.toObject<Room>()
                    if (room == null) {
                        Log.w(TAG, "Không thể phân tích tài liệu ${doc.id} thành đối tượng Room")
                    }
                    room
                }
                Log.d(TAG, "Nhận được ${rooms.size} phòng từ snapshot cho ownerId: $ownerId")
                onRoomsChanged(rooms)
            }
    }
}