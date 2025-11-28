package com.example.timnhatroapp.view.common

import android.os.Bundle
import android.text.TextUtils
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.R
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var edtEmail: EditText
    private lateinit var buttonSubmit: Button
    private lateinit var textViewBackToLogin: TextView
    private lateinit var buttonBack: ImageButton
    private lateinit var emailInputLayout: TextInputLayout

    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        // Khởi tạo Firebase Auth
        firebaseAuth = FirebaseAuth.getInstance()

        // Ánh xạ các thành phần giao diện
        edtEmail = findViewById(R.id.edtEmail)
        buttonSubmit = findViewById(R.id.buttonSubmit)
        textViewBackToLogin = findViewById(R.id.textViewBackToLogin)
        buttonBack = findViewById(R.id.buttonBack)
        emailInputLayout = findViewById(R.id.emailInputLayout)

        // Xử lý sự kiện khi click nút Gửi yêu cầu
        buttonSubmit.setOnClickListener {
            resetPassword()
        }

        // Xử lý sự kiện khi click quay lại đăng nhập
        textViewBackToLogin.setOnClickListener {
            finish() // Quay lại màn hình trước đó (Login)
        }

        // Xử lý sự kiện khi click nút back trên toolbar
        buttonBack.setOnClickListener {
            finish() // Quay lại màn hình trước đó
        }
    }

    private fun resetPassword() {
        // Lấy email từ EditText
        val email = edtEmail.text.toString().trim()

        // Kiểm tra email có hợp lệ không
        when {
            TextUtils.isEmpty(email) -> {
                emailInputLayout.error = "Vui lòng nhập email"
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                emailInputLayout.error = "Email không hợp lệ"
                return
            }
            else -> {
                // Xóa thông báo lỗi nếu có
                emailInputLayout.error = null
            }
        }

        // Hiển thị trạng thái đang xử lý
        buttonSubmit.isEnabled = false
        buttonSubmit.text = "ĐANG XỬ LÝ..."

        // Gửi yêu cầu đặt lại mật khẩu qua Firebase
        firebaseAuth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Gửi email thành công
                    Toast.makeText(
                        this,
                        "Đã gửi email đặt lại mật khẩu tới $email",
                        Toast.LENGTH_LONG
                    ).show()

                    // Hiển thị dialog thành công
                    showSuccessDialog(email)
                } else {
                    // Gửi email thất bại
                    val errorMessage = task.exception?.message ?: "Không thể gửi email đặt lại mật khẩu"

                    Toast.makeText(
                        this,
                        "Lỗi: $errorMessage",
                        Toast.LENGTH_LONG
                    ).show()
                }

                // Khôi phục trạng thái nút
                buttonSubmit.isEnabled = true
                buttonSubmit.text = "GỬI YÊU CẦU"
            }
    }

    private fun showSuccessDialog(email: String) {
        AlertDialog.Builder(this)
            .setTitle("Gửi email thành công")
            .setMessage(
                "Hướng dẫn đặt lại mật khẩu đã được gửi tới $email\n\n" +
                        "Vui lòng kiểm tra hộp thư của bạn và làm theo hướng dẫn để đặt lại mật khẩu."
            )
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                finish() // Quay lại màn hình đăng nhập
            }
            .setCancelable(false)
            .show()
    }
}