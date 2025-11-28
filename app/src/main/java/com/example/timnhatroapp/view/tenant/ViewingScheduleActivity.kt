package com.example.timnhatroapp.view.tenant

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.TenTantViewingScheduleAdapter

import com.example.timnhatroapp.adapter.ViewingScheduleAdapter
import com.example.timnhatroapp.model.ViewingSchedule
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ViewingScheduleActivity : AppCompatActivity() {
    private lateinit var rvViewingScheduleTentant: RecyclerView
    private val scheduleList = mutableListOf<ViewingSchedule>()
    private lateinit var adapter: TenTantViewingScheduleAdapter
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_viewing_schedule)

        // Setup RecyclerView
        rvViewingScheduleTentant = findViewById(R.id.rvViewingScheduleTenant)
        rvViewingScheduleTentant.layoutManager = LinearLayoutManager(this)
        adapter = TenTantViewingScheduleAdapter(scheduleList) { schedule ->
            // Xử lý khi click vào item (ví dụ: hủy lịch)
            showCancelDialog(schedule)
        }
        rvViewingScheduleTentant.adapter = adapter

        // Fetch data
        if (currentUserId != null) {
            fetchBookings(currentUserId)
        } else {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun fetchBookings(tenantId: String) {
        val db = FirebaseFirestore.getInstance()
        db.collection("bookings")
            .whereEqualTo("tenantId", tenantId)
            .get()
            .addOnSuccessListener { result ->
                scheduleList.clear()
                for (document in result) {
                    val scheduleTime = document.getTimestamp("scheduleTime")?.toDate() // Sửa thành scheduleTime
                    val schedule = document.toObject(ViewingSchedule::class.java).apply {
                        id = document.id
                        this.scheduleTime = scheduleTime // Cập nhật lại thời gian đã convert
                    }
                    scheduleList.add(schedule)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Log.e("Firebase", "Error getting bookings: ", exception)
                Toast.makeText(this, "Lỗi khi tải lịch", Toast.LENGTH_SHORT).show()
            }

    }

    private fun showCancelDialog(schedule: ViewingSchedule) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hủy lịch xem phòng?")
            .setMessage("Bạn chắc chắn muốn hủy lịch vào ${formatDate(schedule.scheduleTime)}?") // Sửa thành scheduleTime
            .setPositiveButton("Hủy lịch") { _, _ ->
                cancelBooking(schedule.id)
            }
            .setNegativeButton("Không", null)
            .show()
    }

    private fun cancelBooking(bookingId: String) {
        FirebaseFirestore.getInstance().collection("bookings")
            .document(bookingId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Đã hủy lịch", Toast.LENGTH_SHORT).show()
                fetchBookings(currentUserId!!)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi hủy lịch: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun formatDate(date: Date?): String {
        if (date == null) return "Không xác định"
        return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(date)
    }
}