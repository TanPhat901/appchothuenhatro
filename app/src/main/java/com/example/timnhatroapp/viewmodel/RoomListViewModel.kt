package com.example.timnhatroapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.timnhatroapp.model.Room
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class RoomListViewModel : ViewModel() {

    private val _rooms = MutableLiveData<List<Room>>()
    val rooms: LiveData<List<Room>> get() = _rooms

    private val firestore = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    fun fetchRooms(ownerId: String) {
        listener?.remove()
        listener = firestore.collection("rooms")
            .whereEqualTo("ownerId", ownerId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val roomList = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Room::class.java)?.copy(id = doc.id)
                    }
                    _rooms.value = roomList
                }
            }
    }


    fun deleteRoom(roomId: String) {
        firestore.collection("rooms").document(roomId).delete()
    }

    fun toggleRoomStatus(room: Room) {
        firestore.collection("rooms").document(room.id)
            .update("available", !room.available)
    }
}