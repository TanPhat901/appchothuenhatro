package com.example.timnhatroapp.view.landlord

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.ContractAdapter
import com.example.timnhatroapp.model.Contract
import com.example.timnhatroapp.model.ContractOnl
import com.example.timnhatroapp.viewmodel.ContractViewModel
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class ContractFragment : Fragment() {

    private val viewModel: ContractViewModel by viewModels()
    private lateinit var adapter: ContractAdapter
    private lateinit var contractList: RecyclerView
    private var selectedPdfBase64: String = ""
    private var selectedFileName: String = ""

    private lateinit var databaseReference: DatabaseReference

    private val pickPdfLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedPdfBase64 = encodeFileToBase64(it)
            selectedFileName = getFileNameFromUri(it)
            Toast.makeText(requireContext(), "Đã chọn file: $selectedFileName", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_contract, container, false)
        contractList = view.findViewById(R.id.rvContracts)
        contractList.layoutManager = LinearLayoutManager(requireContext())

        view.findViewById<Button>(R.id.btnAddContract).setOnClickListener { showAddDialog() }
        view.findViewById<Button>(R.id.btnAddContractOnl).setOnClickListener { showAddOnlineDialog() }

        viewModel.contracts.observe(viewLifecycleOwner) { contractOnlList ->
            // Chuyển đổi từ ContractOnl sang Contract
            val contractList = contractOnlList.map { contractOnl ->
                Contract(
                    id = contractOnl.contractId,
                    tenantName = contractOnl.mainTenant.name,
                    tenantEmail = contractOnl.tenantEmail,
                    roomCode = contractOnl.rentalSpace.roomNumber,
                    startDate = "Chưa xác định", // Thay bằng giá trị thực tế nếu có
                    endDate = "Chưa xác định", // Thay bằng giá trị thực tế nếu có
                    fileName = "contract.pdf", // Thay bằng giá trị thực tế nếu có
                    pdfBase64 = "" // Thay bằng giá trị thực tế nếu có
                )
            }

            adapter = ContractAdapter(
                contracts = contractList,
                onView = { openPdfFromBase64(it) },
                onDelete = { contract ->
                    viewModel.deleteContract(contract.id) {
                        Toast.makeText(context, "Đã xoá hợp đồng", Toast.LENGTH_SHORT).show()
                    }
                }
            )
            this.contractList.adapter = adapter
        }

        viewModel.fetchContracts()
        return view
    }

    private fun showAddDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_contract, null)
        val etTenant = dialogView.findViewById<EditText>(R.id.etTenantName)
        val etTenantEmail = dialogView.findViewById<EditText>(R.id.etTenantEmail)
        val etRoom = dialogView.findViewById<EditText>(R.id.etRoomCode)
        val etStart = dialogView.findViewById<EditText>(R.id.etStartDate)
        val etEnd = dialogView.findViewById<EditText>(R.id.etEndDate)
        val btnSelectFile = dialogView.findViewById<Button>(R.id.btnSelectFile)

        btnSelectFile.setOnClickListener { pickPdfLauncher.launch("application/pdf") }

        AlertDialog.Builder(requireContext())
            .setTitle("Thêm hợp đồng")
            .setView(dialogView)
            .setPositiveButton("Lưu") { _, _ ->
                val tenantEmail = etTenantEmail.text.toString().trim()
                if (tenantEmail.isEmpty()) {
                    Toast.makeText(context, "Vui lòng nhập email người thuê", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val contract = Contract(
                    tenantName = etTenant.text.toString(),
                    tenantEmail = etTenantEmail.text.toString(),
                    roomCode = etRoom.text.toString(),
                    startDate = etStart.text.toString(),
                    endDate = etEnd.text.toString(),
                    fileName = selectedFileName,
                    pdfBase64 = selectedPdfBase64
                )
                viewModel.addContract(contract) {
                    Toast.makeText(context, "Đã thêm hợp đồng", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Huỷ", null)
            .show()
    }

    private fun showAddOnlineDialog() {
        val intent = Intent(requireContext(), CreateContractActivity::class.java)
        startActivity(intent)
    }

    private fun encodeFileToBase64(uri: Uri): String {
        val inputStream: InputStream? = requireContext().contentResolver.openInputStream(uri)
        val bytes = inputStream?.readBytes() ?: byteArrayOf()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }

    private fun openPdfFromBase64(contract: Contract) {
        try {
            val pdfBytes = Base64.decode(contract.pdfBase64, Base64.DEFAULT)
            val file = File(requireContext().cacheDir, contract.fileName)
            FileOutputStream(file).use { it.write(pdfBytes) }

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
            Toast.makeText(context, "Không thể mở file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getFileNameFromUri(uri: Uri): String {
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val nameIndex = it.getColumnIndex("_display_name")
            if (nameIndex != -1 && it.moveToFirst()) {
                return it.getString(nameIndex)
            }
        }
        return "contract.pdf"
    }
}
