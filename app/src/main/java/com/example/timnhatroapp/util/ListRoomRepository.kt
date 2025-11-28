package com.example.timnhatroapp.util

import com.example.timnhatroapp.model.Room
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ListRoomRepository {
    private val db = FirebaseFirestore.getInstance()
    private val roomsCollection = db.collection("rooms")

    suspend fun getAvailableRooms(): List<Room> {
        return try {
            val snapshot = roomsCollection
                .whereEqualTo("available", true)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Room::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}