package com.example.timnhatroapp.view.tenant

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.TenantRoomAdapter
import com.example.timnhatroapp.model.Room
import com.example.timnhatroapp.view.landlord.RoomDetailActivity
import com.example.timnhatroapp.viewmodel.TenantRoomViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseApp

class TenantRoomActivity : AppCompatActivity() {

    private val viewModel: TenantRoomViewModel by viewModels()
    private lateinit var recyclerView: RecyclerView
    private lateinit var roomAdapter: TenantRoomAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_tenant_main) // Hoặc activity_tenant_room.xml nếu dùng layout riêng

        // Khởi tạo Firebase
        FirebaseApp.initializeApp(this)

        // Thiết lập RecyclerView
        recyclerView = findViewById(R.id.rvListRooms)
        roomAdapter = TenantRoomAdapter(emptyList()) { room ->
            openRoomDetailScreen(room)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = roomAdapter // Gắn adapter ngay lập tức

        // Quan sát LiveData từ ViewModel
        viewModel.rooms.observe(this) { rooms ->
            roomAdapter.updateRooms(rooms ?: emptyList()) // Cập nhật dữ liệu, xử lý null
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Snackbar.make(recyclerView, it, Snackbar.LENGTH_LONG).show()
            }
        }

        // Tải danh sách phòng
        viewModel.loadAvailableRooms()
    }

    private fun openRoomDetailScreen(room: Room) {
        val intent = Intent(this, RoomDetailActivity::class.java)
        intent.putExtra("ROOM_ID", room.id)
        startActivity(intent)
    }
}