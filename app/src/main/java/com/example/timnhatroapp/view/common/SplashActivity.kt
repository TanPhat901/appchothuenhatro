package com.example.timnhatroapp.view.common

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    private val SPLASH_DURATION = 2000L // 2 giây

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hiệu ứng fade-in cho logo
        binding.ivLogo.animate()
            .alpha(0.9f) // Đặt alpha tối đa là 0.9 như trong layout
            .setDuration(1000)
            .start()

        // Chuyển hướng đến LoginActivity sau 2 giây
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }, SPLASH_DURATION)
    }
}