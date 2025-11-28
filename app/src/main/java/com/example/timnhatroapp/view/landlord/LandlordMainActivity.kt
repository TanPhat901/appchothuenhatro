package com.example.timnhatroapp.view.landlord

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.timnhatroapp.R
import com.example.timnhatroapp.view.common.ProfileFragment
import com.example.timnhatroapp.view.common.SearchFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class LandlordMainActivity : AppCompatActivity() {
    private val TAG = "LandlordMainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_landlord_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        if (savedInstanceState == null) {
            replaceFragment(LandlordHomeFragment())
        }

        bottomNav.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    replaceFragment(LandlordHomeFragment())
                    true
                }
                R.id.nav_profile -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                R.id.nav_roomSearch -> {
                    replaceFragment(SearchFragment())
                    true
                }
                R.id.nav_support -> {
                    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
                    if (currentUserId == null) {
                        Toast.makeText(this, "Vui lòng đăng nhập.", Toast.LENGTH_LONG).show()
                        Log.e(TAG, "Người dùng chưa đăng nhập.")
                        false
                    } else {
                        replaceFragment(ChatListFragment())
                        true
                    }
                }
                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}