package com.example.timnhatroapp.view.common
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.example.timnhatroapp.R
import com.example.timnhatroapp.viewmodel.RegisterViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var edtUsername: EditText
    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var edtPassword2: EditText
    private lateinit var buttonRegister: Button
    private lateinit var radioAccountType: RadioGroup

    private val registerViewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        initView()
        observerViewModel()

        buttonRegister.setOnClickListener {
            performRegister()
        }
    }

    private fun initView() {
        edtUsername = findViewById(R.id.edtPersonName)
        edtEmail = findViewById(R.id.edtPhoneNumber) // Đã sửa XML nên id vẫn giữ nguyên
        edtPassword = findViewById(R.id.edtPassword)
        edtPassword2 = findViewById(R.id.edtPassword2)
        buttonRegister = findViewById(R.id.buttonRegister)
        radioAccountType = findViewById(R.id.radioAccountType)
    }

    private fun observerViewModel() {
        registerViewModel.registerStatus.observe(this, Observer { isSuccess ->
            if (isSuccess) {
                Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show()

                // Chuyển sang LoginActivity
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish() // Đóng màn hình đăng ký
            }
        })

        registerViewModel.errorMessage.observe(this, Observer { message ->
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        })
    }

    fun onLoginClick(view: android.view.View) {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
    private fun performRegister() {
        val username = edtUsername.text.toString().trim()
        val email = edtEmail.text.toString().trim()
        val password = edtPassword.text.toString()
        val rePassword = edtPassword2.text.toString()

        val selectedAccountType = if (radioAccountType.checkedRadioButtonId == R.id.radioNguoiThue) {
            "Người thuê"
        } else {
            "Chủ trọ"
        }

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || rePassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != rePassword) {
            Toast.makeText(this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show()
            return
        }

        registerViewModel.register(username, email, password, selectedAccountType)
    }
}
