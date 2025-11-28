package com.example.timnhatroapp.view

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.R

class RoomManagementActivity : AppCompatActivity() {

    private lateinit var btnAddRoom: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_room)
//        btnAddRoom = findViewById(R.id.btnAddRoom)

        // Setup RecyclerView, Adapter, etc.

//        btnAddRoom.setOnClickListener {
//            // Logic for adding a new room
//            Toast.makeText(this, "Thêm phòng mới", Toast.LENGTH_SHORT).show()
//        }
    }
}
