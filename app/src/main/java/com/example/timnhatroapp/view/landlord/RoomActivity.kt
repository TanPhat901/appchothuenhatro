package com.example.timnhatroapp.view.landlord

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.RoomAdapter
import com.example.timnhatroapp.model.Room
import com.example.timnhatroapp.view.EditPostActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RoomActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RoomAdapter
    private val roomList = mutableListOf<Room>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_room)
        recyclerView = findViewById(R.id.recyclerViewRooms)

        adapter = RoomAdapter(
            rooms = roomList,
            onEdit = { openEditRoomScreen(it) },
            onDelete = { deleteRoom(it) },
            onToggleAvailability = { toggleAvailability(it) },
            onDetail = { openRoomDetailScreen(it) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        val btnBack = findViewById<Button>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish() // Quay về màn hình trước đó
        }
        fetchRooms()  // Lấy danh sách phòng từ Firebase
    }
    private fun openRoomDetailScreen(room: Room) {
        val intent = Intent(this, RoomDetailActivity::class.java)
        intent.putExtra("ROOM_ID", room.id)
        startActivity(intent)
    }

    private fun fetchRooms() {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("rooms")
            .whereEqualTo("ownerId", currentUserId)  // ✅ Chỉ lấy phòng của người dùng hiện tại
            .get()
            .addOnSuccessListener { result ->
                roomList.clear()
                result.forEach { document ->
                    val room = document.toObject(Room::class.java).copy(id = document.id)
                    roomList.add(room)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi khi lấy phòng: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }



    private fun deleteRoom(room: Room) {
        // Kiểm tra nếu phòng không có id
        if (room.id.isBlank()) {
            Toast.makeText(this, "Không thể xoá phòng vì thiếu ID", Toast.LENGTH_SHORT).show()
            return
        }

        // Nếu có id, thực hiện xóa
        db.collection("rooms").document(room.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Đã xoá phòng", Toast.LENGTH_SHORT).show()
                fetchRooms()  // Cập nhật lại danh sách phòng
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi khi xoá phòng: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }



    private fun toggleAvailability(room: Room) {
        db.collection("rooms").document(room.id)
            .update("available", !room.available)
            .addOnSuccessListener { fetchRooms() }  // Cập nhật lại trạng thái phòng
    }


    private fun openEditRoomScreen(room: Room?) {
        val intent = Intent(this, EditPostActivity::class.java)
        if (room != null) {
            intent.putExtra("ROOM_ID", room.id) // ✅ Truyền đúng mã phòng
        }
        startActivity(intent)
    }
}