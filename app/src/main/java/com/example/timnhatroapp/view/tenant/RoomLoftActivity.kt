package com.example.timnhatroapp.view.tenant

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R

import com.example.timnhatroapp.adapter.RoomAdapterTantent

import com.example.timnhatroapp.model.Room
import com.example.timnhatroapp.view.landlord.RoomDetailActivity
import com.google.firebase.firestore.FirebaseFirestore

class RoomLoftActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RoomAdapterTantent
    private val roomList = mutableListOf<Room>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_loft)

        // Kết nối các view
        recyclerView = findViewById(R.id.recyclerViewRooms)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = RoomAdapterTantent(this){roomList -> openRoomDetail(roomList)}
        recyclerView.adapter=adapter

        // Lấy dữ liệu từ Firestore
        loadRoomsWithLoft()
    }

    private fun openRoomDetail(room: Room){
        val intent = Intent(this, RoomDetailActivity::class.java).apply {
            putExtra("ROOM_ID", room.id)
            putExtra("ROOM_NAME", room.title)
            putExtra("ROOM_PRICE", room.price)
        }
        startActivity(intent)
    }

    private fun loadRoomsWithLoft() {
        db.collection("rooms")
            .whereArrayContains("amenities", "Gác xép") // Lọc phòng có gác xép
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val newList = task.result?.map { document ->
                        document.toObject(Room::class.java).apply {
                            id = document.id // Lưu ID của document
                        }
                    } ?: emptyList()

                    adapter.updateList(newList)
                } else {
                    Toast.makeText(
                        this,
                        "Lỗi khi tải dữ liệu: ${task.exception?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }


}
