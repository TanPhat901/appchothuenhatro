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

class RoomStudentActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RoomAdapterTantent

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_student)

        // Kết nối các view
        recyclerView = findViewById(R.id.recyclerViewRooms)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = RoomAdapterTantent(this){room -> openRoomDetail(room)}
        recyclerView.adapter=adapter

        // Lấy dữ liệu từ Firestore
        loadRoomsWithStudents()// ID của document
    }



    private fun openRoomDetail(room: Room) {
        val intent = Intent(this, RoomDetailActivity::class.java).apply {
            putExtra("ROOM_ID", room.id)
            putExtra("ROOM_NAME", room.title)
            putExtra("ROOM_PRICE", room.price)
        }
        startActivity(intent)
    }

    private fun loadRoomsWithStudents() {
        db.collection("rooms")

            // Thêm kiểm tra kiểu dữ liệu cho chắc chắn
            .whereGreaterThanOrEqualTo("price", 2000000.toLong())
            .whereLessThanOrEqualTo("price", 3000000.toLong())
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val newList = task.result?.mapNotNull { document ->
                        try {
                            document.toObject(Room::class.java).apply {
                                id = document.id
                            }
                        } catch (e: Exception) {
                            null // Bỏ qua document không hợp lệ
                        }
                    } ?: emptyList()

                    if (newList.isEmpty()) {
                        Toast.makeText(this, "Không tìm thấy phòng phù hợp", Toast.LENGTH_SHORT).show()
                    }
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