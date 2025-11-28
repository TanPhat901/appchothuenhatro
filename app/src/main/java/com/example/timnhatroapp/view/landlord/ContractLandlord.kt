package com.example.timnhatroapp.view.landlord

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.ContractOnlAdapterNew
import com.example.timnhatroapp.model.ContractOnl
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

class ContractLandlord : Fragment() {

    private lateinit var rvContracts: RecyclerView
    private val contracts = mutableListOf<ContractOnl>()
    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: ContractOnlAdapterNew

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_contract_landlord, container, false)
        rvContracts = view.findViewById(R.id.rvContracts)
        rvContracts.layoutManager = LinearLayoutManager(requireContext())

        // Khởi tạo adapter và gán cho RecyclerView
        adapter = ContractOnlAdapterNew(contracts, db)
        rvContracts.adapter = adapter

        loadContracts()

        view.findViewById<Button>(R.id.btnAddContractOnl).setOnClickListener {
            val intent = Intent(requireContext(), CreateContractActivity::class.java)
            startActivity(intent)
        }

        return view
    }

    private fun loadContracts() {
        db.collection("contracts")
            .get()
            .addOnSuccessListener { documents ->
                contracts.clear()
                for (document in documents) {
                    val contract = document.toObject(ContractOnl::class.java)
                    contracts.add(contract)
                }

                if (contracts.isEmpty()) {
                    Toast.makeText(requireContext(), "Không có hợp đồng nào!", Toast.LENGTH_SHORT).show()
                }
                adapter.notifyDataSetChanged() // cập nhật lại dữ liệu cho adapter
            }
            .addOnFailureListener { e ->
                Log.e("ContractLandlord", "Error fetching contracts: ${e.message}")
                Toast.makeText(requireContext(), "Lỗi khi tải dữ liệu: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
