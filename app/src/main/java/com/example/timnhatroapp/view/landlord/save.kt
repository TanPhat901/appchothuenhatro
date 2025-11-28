package com.example.timnhatroapp.view.landlord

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
import coil.load
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Intent
import com.example.timnhatroapp.view.tenant.TenantChatActivity

class Save : AppCompatActivity() {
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
                finish()    // hoặc onBackPressed()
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
            val intent = Intent(this, TenantChatActivity::class.java)
            // Truyền ID chủ trọ để chat
            startActivity(intent)
        }


        // Tiện nghi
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
    }
}