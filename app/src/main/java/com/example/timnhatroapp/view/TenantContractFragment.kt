package com.example.timnhatroapp.view.tenant

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.TenantContractAdapter
import com.example.timnhatroapp.model.Contract
import com.example.timnhatroapp.viewmodel.TenantContractViewModel
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.io.FileOutputStream
import java.io.FilePermission

class TenantContractFragment : Fragment() {

    private lateinit var contractList: RecyclerView
    private val viewModel: TenantContractViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tenant_contract, container, false)

        contractList = view.findViewById(R.id.rvTenantContracts)
        contractList.layoutManager = LinearLayoutManager(requireContext())

        // lay email tu login
        val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val tenantEmail = sharedPref.getString("user_email", "")?: ""

        viewModel.fetchContracts(tenantEmail)

        viewModel.contracts.observe(viewLifecycleOwner) { contracts ->
            val pendingContracts = contracts.filter { it.status == "pending" }

            val adapter = TenantContractAdapter(
                pendingContracts,

                onView = { contract -> openPdf(contract) },
                onConfirm = { contract -> confirmContract(contract) },
                onReject = { contract -> rejectContract(contract) },

            )
            contractList.adapter = adapter
        }

        return view
    }

    private fun openPdf(contract: Contract) {
        try {
            val pdfBytes = Base64.decode(contract.pdfBase64, Base64.DEFAULT)
            val file = File(requireContext().cacheDir, contract.fileName)
            FileOutputStream(file).use { it.write(pdfBytes) }

            // Code mở PDF
            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Không thể mở file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmContract(contract: Contract) {
        // Cập nhật trạng thái trong cả 2 node
        updateContractStatus(contract.id, "confirmed", contract.tenantEmail)
    }
    private fun rejectContract(contract: Contract) {
        // cap nhat trang thai trong ca 2 node
        updateContractStatus(contract.id,"rejected", contract.tenantEmail)
    }
    private fun updateContractStatus(contractId: String, status: String, tenantEmail: String) {
        val landlordRef = FirebaseDatabase.getInstance().getReference("Contracts").child(contractId)
        val tenantRef = FirebaseDatabase.getInstance().getReference("TenantContracts")
            .child(tenantEmail.replace(".", ","))
            .child(contractId)

        val updates = hashMapOf<String, Any>(
            "status" to status
        )

        landlordRef.updateChildren(updates)
        tenantRef.updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Đã cập nhật trạng thái hợp đồng", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

}

