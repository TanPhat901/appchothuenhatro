package com.example.timnhatroapp.view.landlord

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.databinding.ActivityCreatePostBinding
import com.example.timnhatroapp.model.Room
import com.example.timnhatroapp.viewmodel.CreatePostViewModel
import java.util.UUID
class CreatePostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreatePostBinding
    private val viewModel: CreatePostViewModel by viewModels()
    private val selectedImageUris = mutableListOf<Uri>()

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedImageUris.clear()
            selectedImageUris.addAll(uris.take(10))
            Toast.makeText(this, "Đã chọn ${selectedImageUris.size} ảnh", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreatePostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeViewModel()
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
            if (selectedImageUris.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ít nhất 1 ảnh", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val roomWithId = room.copy(id = UUID.randomUUID().toString())
            viewModel.uploadImagesAndAddRoom(this, selectedImageUris, room)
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
            amenities = amenities
        )
    }

    private fun observeViewModel() {
        viewModel.isPosting.observe(this) { isLoading ->
            // TODO: show progress bar if needed
        }

        viewModel.postResult.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Đăng bài thành công", Toast.LENGTH_SHORT).show()
                setResult(Activity.RESULT_OK)
                finish()
            } else {
                Toast.makeText(this, "Đăng bài thất bại", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
