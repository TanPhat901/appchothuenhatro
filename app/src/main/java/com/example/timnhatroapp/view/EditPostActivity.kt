package com.example.timnhatroapp.view

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.timnhatroapp.databinding.ActivityEditRoomBinding
import com.example.timnhatroapp.model.Room
import com.example.timnhatroapp.viewmodel.EditPostViewModel
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.ImageAdapter
import com.google.firebase.firestore.FirebaseFirestore

class EditPostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditRoomBinding


    private val viewModel: EditPostViewModel by viewModels()

    private val selectedImageUris = mutableListOf<Uri>()
    private val existingImageUrls = mutableListOf<String>()

    private lateinit var roomId: String
    private lateinit var existingRoom: Room

    private lateinit var imageAdapter: ImageAdapter

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedImageUris.clear()
            selectedImageUris.addAll(uris.take(10))
            showSelectedImages()
            Toast.makeText(this, "Đã chọn ${selectedImageUris.size} ảnh mới", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditRoomBinding.inflate(layoutInflater)

        setContentView(binding.root)

        roomId = intent.getStringExtra("ROOM_ID") ?: run {
            Toast.makeText(this, "Thiếu mã phòng", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupRecyclerView()
        fetchRoomData(roomId)
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        imageAdapter = ImageAdapter(mutableListOf()) { imageUri ->
            existingImageUrls.remove(imageUri.toString())
            imageAdapter.updateImages(existingImageUrls.map { Uri.parse(it) })
        }


        binding.imageRecyclerView.layoutManager = GridLayoutManager(this, 3)
        binding.imageRecyclerView.adapter = imageAdapter
    }

    private fun fetchRoomData(roomId: String) {
        FirebaseFirestore.getInstance().collection("rooms")
            .document(roomId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    existingRoom = document.toObject(Room::class.java) ?: Room()
                    existingImageUrls.clear()
                    existingImageUrls.addAll(existingRoom.images)
                    imageAdapter.updateImages(existingImageUrls.map { Uri.parse(it) })
                    populateFormWithRoomData(existingRoom)
                } else {
                    Toast.makeText(this, "Phòng không tồn tại", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi khi lấy dữ liệu phòng", Toast.LENGTH_SHORT).show()
            }
    }

    private fun populateFormWithRoomData(room: Room) {
        binding.titleText.setText(room.title)
        binding.roomNumberInput.setText(room.roomNumber)
        binding.addressInput.setText(room.address)
        binding.areaInput.setText(room.area.toString())
        binding.floorInput.setText(room.floor.toString())
        binding.capacityInput.setText(room.capacity.toString())
        binding.priceInput.setText(room.price.toString())
        binding.depositInput.setText(room.deposit.toString())
        binding.discountInput.setText(room.discountPrice.toString())

        if (room.roomType == "Nguyên căn") {
            binding.chipNguyencan.isChecked = true
        } else {
            binding.chipPhongtro.isChecked = true
        }

        room.amenities.forEach {
            when (it) {
                "Vệ sinh khép kín" -> binding.toiletChip.isChecked = true
                "Gác xép" -> binding.loftChip.isChecked = true
                "Ban công" -> binding.balconyChip.isChecked = true
                "Vân tay" -> binding.fingerprintChip.isChecked = true
                "Không chung chủ" -> binding.noOwnerChip.isChecked = true
                "Nuôi pet" -> binding.petChip.isChecked = true
            }
        }
    }

    private fun setupListeners() {
        binding.uploadContainer.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.postButton.setOnClickListener {
            val room = collectRoomData()
            if (room.title.isBlank()) {
                Toast.makeText(this, "Vui lòng nhập tiêu đề", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedImageUris.isNotEmpty()) {
                // Nếu chọn ảnh mới, upload ảnh mới rồi cập nhật phòng
                viewModel.uploadImagesAndEditRoom(this, selectedImageUris, roomId, room)
            } else {
                // Nếu không chọn ảnh mới, dùng ảnh cũ đã giữ lại
                room.images = existingImageUrls
                viewModel.editRoomWithoutUploadingImages(roomId, room)
            }
        }

        binding.saveDraftButton.setOnClickListener {
            finish()
        }
    }

    private fun collectRoomData(): Room {
        val title = binding.titleText.text.toString()
        val roomNumber = binding.roomNumberInput.text.toString()
        val address = binding.addressInput.text.toString()
        val area = binding.areaInput.text.toString().toIntOrNull() ?: 0
        val floor = binding.floorInput.text.toString().toIntOrNull() ?: 0
        val capacity = binding.capacityInput.text.toString().toIntOrNull() ?: 0
        val price = binding.priceInput.text.toString().toIntOrNull() ?: 0
        val deposit = binding.depositInput.text.toString().toIntOrNull() ?: 0
        val discount = binding.discountInput.text.toString().toIntOrNull() ?: 0

        val roomType = if (binding.chipNguyencan.isChecked) "Nguyên căn" else "Phòng trọ"
        val amenities = mutableListOf<String>()
        if (binding.toiletChip.isChecked) amenities.add("Vệ sinh khép kín")
        if (binding.loftChip.isChecked) amenities.add("Gác xép")
        if (binding.balconyChip.isChecked) amenities.add("Ban công")
        if (binding.fingerprintChip.isChecked) amenities.add("Vân tay")
        if (binding.noOwnerChip.isChecked) amenities.add("Không chung chủ")
        if (binding.petChip.isChecked) amenities.add("Nuôi pet")

        return Room(
            title = title,
            roomNumber = roomNumber,
            address = address,
            area = area,
            floor = floor,
            capacity = capacity,
            roomType = roomType,
            price = price,
            deposit = deposit,
            discountPrice = discount,
            ownerId = existingRoom.ownerId,
            amenities = amenities
        )
    }

    private fun observeViewModel() {
//        viewModel.isEditing.observe(this) { isLoading ->
//            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
//        }

        viewModel.editResult.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                setResult(Activity.RESULT_OK)
                finish()
            } else {
                Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showSelectedImages() {
        val urisToShow = selectedImageUris
        imageAdapter.updateImages(urisToShow)
    }
}
