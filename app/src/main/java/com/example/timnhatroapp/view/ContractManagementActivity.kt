package com.example.timnhatroapp.view

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.R

class ContractManagementActivity : AppCompatActivity() {


    private lateinit var btnAddContract: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_contract)

        btnAddContract = findViewById(R.id.btnAddContract)

        // Setup RecyclerView, Adapter, etc.

        btnAddContract.setOnClickListener {
            // Logic for adding a new contract
            Toast.makeText(this, "Thêm hợp đồng mới", Toast.LENGTH_SHORT).show()
        }
    }
}
