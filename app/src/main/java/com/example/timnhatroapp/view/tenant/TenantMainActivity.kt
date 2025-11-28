package com.example.timnhatroapp.view.tenant

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.timnhatroapp.R
import com.example.timnhatroapp.view.common.ProfileFragment
import com.example.timnhatroapp.view.common.SearchFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class TenantMainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_main)

        bottomNavigation = findViewById(R.id.bottomNavigation)

        // Mặc định hiển thị Fragment Home khi mở activity
        if (savedInstanceState == null) {
            replaceFragment(TenantHomeFragment())
        }

        // Xử lý sự kiện chọn menu
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home_tenant -> {
                    replaceFragment(TenantHomeFragment())
                    true
                }

                R.id.nav_profile_tenant -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                R.id.nav_contract_tenant ->{
                    val intent = Intent(this, ContractDetailActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_roomSearch_tenant->{
                    replaceFragment(SearchFragment())
                    true
                }


//                R.id.nav_roomSearch_tenant -> {
//                    startActivity(Intent(this, SearchActivity::class.java))
//                    true
//                }

                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment) // ID container trong activity_tenant_main.xml
            .commit()
    }
}