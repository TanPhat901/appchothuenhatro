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

class RomCheapActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapterTantent: RoomAdapterTantent
    private  var db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rom_cheap)

        // Kết nối các view
        recyclerView = findViewById(R.id.recyclerViewRooms)
        recyclerView.layoutManager= LinearLayoutManager(this)
        adapterTantent = RoomAdapterTantent(this){room -> openRoomDetailScreen(room)}
        recyclerView.adapter=adapterTantent

        // Lấy dữ liệu từ Firestore
        loadRoomWithStudents()
    }

    private fun openRoomDetailScreen(room: Room) {
        val intent = Intent(this, RoomDetailActivity::class.java)
        intent.putExtra("ROOM_ID", room.id)
        startActivity(intent)
    }

    private fun loadRoomWithStudents() {
        db.collection("rooms")
            .whereGreaterThanOrEqualTo("price", 1000000.toLong())
            .whereLessThanOrEqualTo("price",2500000.toLong())
            .get()
            .addOnCompleteListener { task ->
                if(task.isSuccessful){
                    val newList = task.result?.mapNotNull { document ->
                        try {
                            document.toObject(Room::class.java).apply {
                                id = document.id
                            }

                        }catch (e: Exception){
                            null;
                        }
                    }?: emptyList()
                    if (newList.isEmpty()){

                    }
                    adapterTantent.updateList(newList)
                }else{
                    Toast.makeText(this,
                        "Lỗi khi tải dữ liệu: ${task.exception?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }


}
