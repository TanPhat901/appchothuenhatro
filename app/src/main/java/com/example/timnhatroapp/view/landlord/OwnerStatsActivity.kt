package com.example.timnhatroapp.view.landlord

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.databinding.ActivityOwnerStatsBinding
import com.example.timnhatroapp.model.OwnerStatsViewModel
import com.google.firebase.auth.FirebaseAuth

class OwnerStatsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOwnerStatsBinding
    private val viewModel: OwnerStatsViewModel by viewModels()
    private val TAG = "OwnerStatsActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOwnerStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hiển thị trạng thái tải
        setLoadingState(true)

        // Lấy userId từ Firebase Authentication
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId.isNullOrEmpty()) {
            Log.e(TAG, "Người dùng chưa đăng nhập")
            Toast.makeText(this, "Vui lòng đăng nhập để xem thống kê!", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        Log.d(TAG, "Người dùng đã đăng nhập với userId: $userId")

        // Quan sát trạng thái tải
        viewModel.isLoading.observe(this) { isLoading ->
            setLoadingState(isLoading)
        }

        // Quan sát lỗi
        viewModel.error.observe(this) { errorMessage ->
            if (errorMessage != null) {
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = errorMessage
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            } else {
                binding.tvError.visibility = View.GONE
            }
        }

        // Quan sát dữ liệu thống kê và cập nhật UI
        viewModel.stats.observe(this) { stats ->
            if (stats == null) {
                Log.e(TAG, "Nhận được thống kê rỗng")
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = "Không thể tải dữ liệu thống kê"
                return@observe
            }
            Log.d(TAG, "Cập nhật UI với thống kê: $stats")
            binding.tvTotalRooms.text = "Tổng số phòng: ${stats.totalRooms}"
            binding.tvAvailableRooms.text = "Phòng còn trống: ${stats.availableRooms}"
            binding.tvRentedRooms.text = "Phòng đã cho thuê: ${stats.rentedRooms}"
            binding.tvTotalRevenue.text = "Doanh thu tiềm năng: ${stats.totalPotentialRevenue} VNĐ"
            binding.tvAvgPrice.text = "Giá trung bình: ${stats.avgPrice.toLong()} VNĐ"
            binding.tvAvgArea.text = "Diện tích trung bình: ${stats.avgArea} m²"
            binding.tvCommonAmenities.text = "Tiện ích phổ biến: ${
                stats.commonAmenities.entries.joinToString { "${it.key} (${it.value})" }
            }"
        }

        // Tải thống kê với userId
        viewModel.loadStats(userId)
    }

    private fun setLoadingState(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.statsContainer.visibility = if (isLoading) View.GONE else View.VISIBLE
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, OwnerStatsActivity::class.java)
            context.startActivity(intent)
        }
    }
}