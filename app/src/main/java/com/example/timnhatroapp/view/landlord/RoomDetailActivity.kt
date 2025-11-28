package com.example.timnhatroapp.view.landlord

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.Room
import com.example.timnhatroapp.util.ChatRepositoryImpl
import com.example.timnhatroapp.view.tenant.TenantChatActivity

import com.example.timnhatroapp.viewmodel.ChatViewModel
import com.example.timnhatroapp.viewmodel.ChatViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

import java.util.Calendar
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale
import com.google.firebase.firestore.FieldValue

class RoomDetailActivity : AppCompatActivity() {
    private lateinit var imageView: ImageView
    private lateinit var titleText: TextView
    private lateinit var addressText: TextView
    private lateinit var roomTypeText: TextView
    private lateinit var priceText: TextView
    private lateinit var discountPriceText: TextView
    private lateinit var areaText: TextView
    private lateinit var capacityText: TextView
    private lateinit var floorText: TextView
    private lateinit var statusText: TextView
    private lateinit var depositText: TextView
    private lateinit var amenitiesLayout: LinearLayout
    private lateinit var btnChat: Button
    private lateinit var btnBooking: Button
    private lateinit var viewModel: ChatViewModel

    private val handler = Handler(Looper.getMainLooper())
    private var imageIndex = 0
    private var imageUrls: List<String> = emptyList()
    private var isRunning = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_detail)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = "Chi tiết phòng"

        // Ánh xạ
        btnChat = findViewById(R.id.btnChat)
        btnBooking = findViewById(R.id.btnBooking)
        imageView = findViewById(R.id.imageViewRoom)
        titleText = findViewById(R.id.tvTitle)
        addressText = findViewById(R.id.tvAddress)
        roomTypeText = findViewById(R.id.tvRoomType)
        priceText = findViewById(R.id.tvPrice)
        discountPriceText = findViewById(R.id.tvDiscountPrice)
        areaText = findViewById(R.id.tvArea)
        capacityText = findViewById(R.id.tvCapacity)
        floorText = findViewById(R.id.tvFloor)
        statusText = findViewById(R.id.tvStatus)
        depositText = findViewById(R.id.tvDeposit)
        amenitiesLayout = findViewById(R.id.layoutAmenities)

        // Khởi tạo ViewModel
        val repository = ChatRepositoryImpl()
        viewModel = ViewModelProvider(this, ChatViewModelFactory(repository))
            .get(ChatViewModel::class.java)

        val roomId = intent.getStringExtra("ROOM_ID")
        if (roomId != null) {
            loadRoomDetail(roomId)
        } else {
            Toast.makeText(this, "Không có thông tin phòng", Toast.LENGTH_SHORT).show()
            finish()
        }

        val currentUser = FirebaseAuth.getInstance().currentUser
        val firestore = FirebaseFirestore.getInstance()

        currentUser?.uid?.let { uid ->
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { document ->
                    val accountType = document.getString("accountType")
                    if (accountType == "Chủ trọ") {
                        btnChat.visibility = View.GONE
                        btnBooking.visibility = View.GONE
                    }
                }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadRoomDetail(roomId: String) {
        FirebaseFirestore.getInstance().collection("rooms")
            .document(roomId).get()
            .addOnSuccessListener { document ->
                val room = document.toObject(Room::class.java)
                room?.let { showRoomDetails(it) }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi tải chi tiết phòng", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showRoomDetails(room: Room) {
        titleText.text = "${room.roomNumber} - ${room.title}"
        addressText.text = room.address
        roomTypeText.text = room.roomType
        priceText.text = "${room.price}đ"
        discountPriceText.text = if (room.discountPrice > 0) "${room.discountPrice}đ" else ""
        areaText.text = "${room.area} m²"
        capacityText.text = "${room.capacity} người"
        floorText.text = "Tầng ${room.floor}"
        statusText.text = if (room.available) "✅ Còn phòng" else "❌ Đã thuê"
        depositText.text = "${room.deposit}đ"

        imageUrls = room.images
        if (imageUrls.isNotEmpty()) {
            startImageSlider()
        }

        btnChat.setOnClickListener {
            val tenantId = FirebaseAuth.getInstance().currentUser?.uid
            val ownerId = room.ownerId
            val propertyId = intent.getStringExtra("ROOM_ID")

            if (tenantId == null || ownerId == null || propertyId == null) {
                Toast.makeText(this, "Thông tin không đầy đủ để bắt đầu chat", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            MainScope().launch {
                val chatSessionId = viewModel.createChatSession(tenantId, ownerId, propertyId)
                val intent = Intent(this@RoomDetailActivity, TenantChatActivity::class.java).apply {
                    putExtra("CHAT_SESSION_ID", chatSessionId)
                    putExtra("LANDLORD_ID", ownerId)
                }
                startActivity(intent)
            }
        }

        btnBooking.setOnClickListener {
            showBookingDialog(room)
        }

        room.amenities.forEach { amenity ->
            val tv = TextView(this)
            tv.text = "• $amenity"
            tv.textSize = 14f
            amenitiesLayout.addView(tv)
        }


        room.amenities.forEach { amenity ->
            val tv = TextView(this)
            tv.text = "• $amenity"
            tv.textSize = 14f
            amenitiesLayout.addView(tv)
        }
    }

    private fun startImageSlider() {
        handler.post(object : Runnable {
            override fun run() {
                if (!isRunning || imageUrls.isEmpty()) return
                imageView.load(imageUrls[imageIndex])
                imageIndex = (imageIndex + 1) % imageUrls.size
                handler.postDelayed(this, 5000)
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        handler.removeCallbacksAndMessages(null)
    }

    private fun showBookingDialog(room: Room) {

        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)


        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                // hien thị hop thoại
                val timePickerDialog = TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        //sau khi chon
                        val selectedDateTime = Calendar.getInstance().apply {
                            set(year, month, dayOfMonth, hourOfDay, minute)
                        }

                        // form chon
                        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                        val formattedDate = dateFormat.format(selectedDateTime.time)
                        val formattedTime = timeFormat.format(selectedDateTime.time)

                        //hộp thoại xác nhận
                        MaterialAlertDialogBuilder(this)
                            .setTitle("Xác nhận đặt lịch hẹn")
                            .setMessage(
                                "Bạn có chắc chắn muốn đặt lịch hẹn xem phòng vào:\n" +
                                        "Ngày: $formattedDate\n" +
                                        "Giờ: $formattedTime\n\n" +
                                        "Địa chỉ: ${room.address}"
                            )
                            .setPositiveButton("Xác nhận") { _, _ ->
                                createBooking(room, selectedDateTime.time)
                            }
                            .setNegativeButton("Hủy", null)
                            .show()
                    },
                    currentHour,
                    currentMinute,
                    true
                )
                timePickerDialog.show()
            },
            currentYear,
            currentMonth,
            currentDay
        )

        // Set minimum date to today
        datePickerDialog.datePicker.minDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    private fun createBooking(room: Room, bookingTime: Date) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để đặt lịch", Toast.LENGTH_SHORT).show()
            return
        }
        FirebaseFirestore.getInstance().collection("users").document(currentUser.uid).get()
            .addOnSuccessListener { userDocument ->
                val userName = userDocument.getString("username")
                    ?: FirebaseAuth.getInstance().currentUser?.displayName
                    ?: "Khách"

                val bookingData = hashMapOf(
                    "tenantId" to currentUser.uid,
                    "tenantName" to userName, // Thêm tên người dùng vào booking data
                    "landlordId" to room.ownerId,
                    "roomId" to intent.getStringExtra("ROOM_ID"),
                    "roomTitle" to "${room.roomNumber} - ${room.title}",
                    "roomAddress" to room.address,
                    "bookingTime" to bookingTime,
                    "status" to "pending", // pending, confirmed, cancelled
                    "createdAt" to FieldValue.serverTimestamp()
                )

                FirebaseFirestore.getInstance().collection("bookings")
                    .add(bookingData)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đặt lịch hẹn thành công!", Toast.LENGTH_SHORT).show()


                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi khi đặt lịch: ${e.message}", Toast.LENGTH_SHORT)
                            .show()
                    }
            }

    }
}