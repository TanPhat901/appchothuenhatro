package com.example.timnhatroapp.view.common

import com.example.timnhatroapp.viewmodel.LoginViewModel
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.databinding.ActivityLoginBinding  // thay package cho đúng app bạn
import com.google.firebase.FirebaseApp
import com.example.timnhatroapp.model.User
import android.view.View
import com.example.timnhatroapp.view.admin.AdminActivity
import com.example.timnhatroapp.view.landlord.LandlordMainActivity
import com.example.timnhatroapp.view.tenant.TenantMainActivity
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Xử lý sự kiện nhấn vào nút đăng nhập
        binding.buttonLogin.setOnClickListener {
            val email = binding.edtEmail.text.toString().trim()
            val password = binding.edtPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ Email và Mật khẩu", Toast.LENGTH_SHORT).show()
            } else {
                loginViewModel.login(email, password)
            }
        }
        fun onForgotPasswordClick(view: View) {
            // TODO: xử lý quên mật khẩu ở đây
            Toast.makeText(this, "Bạn đã chọn Quên mật khẩu", Toast.LENGTH_SHORT).show()
        }

        // Xử lý sự kiện nhấn vào "Quên mật khẩu?"
        binding.textForgotPassword.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)  // Chuyển đến ForgotPasswordActivity
            startActivity(intent)
        }

        // Xử lý sự kiện nhấn vào "Đăng ký"
        binding.textSignUp.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)  // Chuyển đến SignUpActivity
            startActivity(intent)
        }
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                val userEmail = "user@example.com" // Thay bằng email thực tế
                FirebaseDatabase.getInstance().getReference("Users")
                    .child(userEmail.replace(".", ","))
                    .child("fcmToken")
                    .setValue(token)
            } else {
                Toast.makeText(this, "Không thể lấy FCM token: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        loginViewModel.loginResult.observe(this) { result: Result<User> ->
            result.onSuccess { user ->
                when (user.accountType) {
                    "Người thuê" -> startActivity(Intent(this, TenantMainActivity::class.java))
                    "Chủ trọ" -> startActivity(Intent(this, LandlordMainActivity::class.java))
                    "Admin" -> startActivity(Intent(this, AdminActivity::class.java))
                    else -> Toast.makeText(this, "Loại tài khoản không xác định", Toast.LENGTH_SHORT).show()
                }
                finish()
            }

            result.onFailure { exception ->
                Toast.makeText(this, "Đăng nhập thất bại: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
