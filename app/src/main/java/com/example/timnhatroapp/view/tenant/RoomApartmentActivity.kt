package com.example.timnhatroapp.view.tenant

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.RoomAdapterTantent
import com.example.timnhatroapp.model.Room
import com.example.timnhatroapp.view.landlord.RoomDetailActivity
import com.google.firebase.firestore.FirebaseFirestore

class RoomApartmentActivity : AppCompatActivity() {
   private lateinit var recyclerView: RecyclerView
    private lateinit var adapterTantent: RoomAdapterTantent
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_apartment)

        // Kết nối các view
       recyclerView = findViewById(R.id.recyclerViewRooms)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapterTantent = RoomAdapterTantent(this){room -> openRoomDetail(room)}
        recyclerView.adapter=adapterTantent

        // Lấy dữ liệu từ Firestore
        loadRoomWithApartment()
    }

    private fun openRoomDetail(room: Room) {
        val intent = Intent(this, RoomDetailActivity::class.java)
        intent.putExtra("ROOM_ID", room.id)
        startActivity(intent)
    }

    private fun loadRoomWithApartment() {
        db.collection("rooms")
            .whereEqualTo("roomType", "Nguyên căn") // Lọc theo roomType
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val newList = task.result?.mapNotNull { document ->
                        try {
                            document.toObject(Room::class.java).apply {
                                id = document.id // Lưu ID của document
                            }
                        } catch (e: Exception) {
                            null // Bỏ qua document không hợp lệ
                        }
                    } ?: emptyList()

                    if (newList.isEmpty()) {
                        Toast.makeText(this, "Không tìm thấy phòng nguyên căn", Toast.LENGTH_SHORT).show()
                    }
                    adapterTantent.updateList(newList)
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