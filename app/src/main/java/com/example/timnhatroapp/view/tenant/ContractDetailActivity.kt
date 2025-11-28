package com.example.timnhatroapp.view.tenant

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.databinding.ActivityContractDetailBinding
import com.example.timnhatroapp.model.ContractOnl
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class ContractDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityContractDetailBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var currentContractId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContractDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Lấy thông tin người dùng hiện tại
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Bạn cần đăng nhập để xem hợp đồng", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        // Lấy hợp đồng theo email của người dùng hiện tại
        fetchContractByTenantEmail(currentUser.email ?: "")

        setupButtons()
    }

    private fun fetchContractByTenantEmail(email: String) {
        db.collection("contracts")
            .whereEqualTo("tenantEmail", email)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    Toast.makeText(this, "Không tìm thấy hợp đồng với email này", Toast.LENGTH_SHORT).show()
                } else {
                    val contract = documents.documents[0]
                    currentContractId = contract.id
                    val contractData = contract.toObject(ContractOnl::class.java)
                    contractData?.let { displayContractInfo(it) }
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi lấy hợp đồng: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun displayContractInfo(contract: ContractOnl) {
        // Thiết lập thông tin cơ bản của hợp đồng
        binding.tvContractId.text = contract.contractId
        binding.tvContractType.text = contract.contractType
        binding.tvContractStatus.text = contract.contractStatus
        binding.tvCreatedAt.text = formatDate(contract.createdAt)

        // Thiết lập thông tin người thuê chính
        binding.tvMainTenantName.text = contract.mainTenant.name
        binding.tvMainTenantCccd.text = contract.mainTenant.cccd
        binding.tvMainTenantBirthDate.text = contract.mainTenant.birthDate
        binding.tvMainTenantAddress.text = contract.mainTenant.address
        binding.tvMainTenantPhone.text = contract.mainTenant.phone
        binding.tvMainTenantOccupation.text = contract.mainTenant.occupation

        // Thiết lập thông tin người thuê phụ (nếu có)
        contract.secondaryTenant?.let {
            binding.tvSecondaryTenantName.text = it.name
            binding.tvSecondaryTenantCccd.text = it.cccd
            binding.tvSecondaryTenantBirthDate.text = it.birthDate
            binding.tvSecondaryTenantAddress.text = it.address
            binding.tvSecondaryTenantPhone.text = it.phone
            binding.tvSecondaryTenantOccupation.text = it.occupation
        }

        // Thiết lập thông tin không gian thuê
        binding.tvBuildingName.text = contract.rentalSpace.buildingName
        binding.tvRoomNumber.text = contract.rentalSpace.roomNumber
        binding.tvInitialElectricity.text = contract.rentalSpace.initialElectricity
        binding.tvRentPrice.text = contract.rentalSpace.rentalPrice
        binding.tvSignDate.text = contract.rentalSpace.startDate
        binding.tvExpiryDate.text = contract.rentalSpace.endDate
        binding.tvNumberOfPeople.text = contract.rentalSpace.numberOfPeople
        binding.tvNumberOfVehicles.text = contract.rentalSpace.numberOfVehicles
        binding.tvVehicleLicensePlate.text = contract.rentalSpace.vehicleLicensePlate
    }

    private fun setupButtons() {
        binding.btnConfirm.setOnClickListener {
            updateContractStatus("Đã xác nhận")
        }

        binding.btnCancel.setOnClickListener {
            updateContractStatus("Đã Hủy")
        }
    }

    private fun updateContractStatus(newStatus: String) {
        if (!::currentContractId.isInitialized) {
            Toast.makeText(this, "Hợp đồng chưa được tải. Vui lòng thử lại.", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("contracts").document(currentContractId)
            .update("contractStatus", newStatus)
            .addOnSuccessListener {
                binding.tvContractStatus.text = newStatus
                updateButtonVisibility(newStatus)
                showToast(getStatusUpdateMessage(newStatus))
            }
            .addOnFailureListener { e ->
                showError("Lỗi cập nhật trạng thái hợp đồng", "Firestore", e)
            }
    }

    private fun updateButtonVisibility(status: String?) {
        val isEnabled = status !in listOf("Đã xác nhận", "Đã hủy")
        binding.btnConfirm.isEnabled = isEnabled
        binding.btnCancel.isEnabled = isEnabled
    }

    private fun formatDate(timestamp: Timestamp?): String {
        return timestamp?.toDate()?.let {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it)
        } ?: "N/A"
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showError(userMessage: String, logTag: String, e: Exception) {
        showToast(userMessage)
        Log.e(logTag, "Error: ${e.message}", e)
    }

    private fun getStatusUpdateMessage(status: String): String {
        return when (status) {
            "Xác nhận thành công" -> "Hợp đồng đã được xác nhận thành công"
            "Chưa xác nhận" -> "Hợp đồng đã bị hủy thành công"
            else -> "Trạng thái hợp đồng đã được cập nhật"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
