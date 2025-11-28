package com.example.timnhatroapp.view.admin

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.AdminAdapter
import com.example.timnhatroapp.databinding.ActivityAdminBinding
import com.example.timnhatroapp.model.User
import com.example.timnhatroapp.util.AdminRepositoryImpl
import com.example.timnhatroapp.viewmodel.AdminViewModel
import com.example.timnhatroapp.viewmodel.AdminViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.collectLatest

class AdminActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminBinding
    private lateinit var viewModel: AdminViewModel
    private val TAG = "AdminActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Khởi tạo ViewModel
        val repository = AdminRepositoryImpl()
        viewModel = ViewModelProvider(this, AdminViewModelFactory(repository))
            .get(AdminViewModel::class.java)

        // Kiểm tra quyền admin
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        if (currentUserId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        viewModel.checkAdmin(currentUserId) { isAdmin ->
            if (!isAdmin) {
                Toast.makeText(this, "Chỉ quản trị viên có thể truy cập.", Toast.LENGTH_LONG).show()
                finish()
            }
        }

        // Thiết lập RecyclerView
        val recyclerView = binding.rvUsers
        recyclerView.layoutManager = LinearLayoutManager(this)
        val adapter = AdminAdapter(
            onChangeType = { user ->
                showChangeTypeDialog(user)
            },
            onDelete = { user ->
                showDeleteDialog(user)
            }
        )
        recyclerView.adapter = adapter

        // Thu thập danh sách người dùng
        lifecycleScope.launchWhenStarted {
            viewModel.users.collectLatest { users ->
                adapter.submitList(users)
                binding.progressBar.visibility = View.GONE
                binding.rvUsers.visibility = if (users.isEmpty()) View.GONE else View.VISIBLE
                binding.tvEmptyState.visibility = if (users.isEmpty()) View.VISIBLE else View.GONE
                Log.d(TAG, "Received ${users.size} users")
            }
        }

        // Tải dữ liệu
        binding.progressBar.visibility = View.VISIBLE
        binding.rvUsers.visibility = View.GONE
        binding.tvEmptyState.visibility = View.GONE
        viewModel.loadUsers()

        // Toolbar
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun showChangeTypeDialog(user: User) {
        val accountTypes = arrayOf("Người thuê", "Chủ trọ")
        AlertDialog.Builder(this)
            .setTitle("Đổi loại tài khoản cho ${user.username}")
            .setItems(accountTypes) { _, which ->
                val newType = accountTypes[which]
                viewModel.changeAccountType(user, newType) { success, error ->
                    if (success) {
                        Toast.makeText(this, "Đã đổi loại tài khoản thành $newType", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Lỗi: ${error ?: "Không xác định"}", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showDeleteDialog(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Xóa tài khoản")
            .setMessage("Bạn có chắc muốn xóa tài khoản ${user.username}? Hành động này không thể hoàn tác.")
            .setPositiveButton("Xóa") { _, _ ->
                viewModel.deleteUser(user) { success, error ->
                    if (success) {
                        Toast.makeText(this, "Đã xóa tài khoản ${user.username}", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Lỗi: ${error ?: "Không xác định"}", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
