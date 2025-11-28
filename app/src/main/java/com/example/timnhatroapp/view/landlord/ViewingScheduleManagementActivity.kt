package com.example.timnhatroapp.view.landlord

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.ViewingScheduleAdapter
import com.example.timnhatroapp.model.ViewingSchedule
import com.google.firebase.firestore.FirebaseFirestore

class ViewingScheduleManagementActivity : AppCompatActivity() {

    private lateinit var rvViewingSchedule: RecyclerView
    private val scheduleList = mutableListOf<ViewingSchedule>()
    private lateinit var adapter: ViewingScheduleAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_viewing_schedule_management)

        rvViewingSchedule = findViewById(R.id.rvViewingSchedule)

        // Setup RecyclerView
        rvViewingSchedule.layoutManager = LinearLayoutManager(this)
        adapter = ViewingScheduleAdapter(scheduleList) { schedule ->
            confirmSchedule(schedule)
        }
        rvViewingSchedule.adapter = adapter

        // Fetch data from Firestore
        fetchBookings()
    }

    private fun fetchBookings() {
        val db = FirebaseFirestore.getInstance()
        db.collection("bookings")
            .get()
            .addOnSuccessListener { result ->
                scheduleList.clear()
                for (document in result) {
                    val schedule = document.toObject(ViewingSchedule::class.java)
                    schedule.id = document.id // Lưu lại ID của document
                    scheduleList.add(schedule)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Log.e("Firebase", "Error getting bookings: ", exception)
            }
    }

    private fun confirmSchedule(schedule: ViewingSchedule) {
        // Logic xác nhận lịch hẹn
        val db = FirebaseFirestore.getInstance()
        db.collection("bookings").document(schedule.id)
            .update("status", "confirmed")
            .addOnSuccessListener {
                schedule.status = "confirmed"
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Log.e("Firebase", "Error updating status: ", exception)
            }
    }
}
