package com.example.timnhatroapp.view.landlord
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.databinding.ActivityCreateContractBinding
import com.example.timnhatroapp.model.Contract
import com.example.timnhatroapp.model.ContractOnl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CreateContractActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateContractBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var tenantEmail: String? = null
//    private var tenantId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateContractBinding.inflate(layoutInflater)
        setContentView(binding.root)

//        // Xử lý hiển thị phần khách hàng phụ
//        binding.checkboxHasSecondaryTenant.setOnCheckedChangeListener { _, isChecked ->
//            binding.secondaryTenantInfoLayout.visibility = if (isChecked) View.VISIBLE else View.GONE
//        }


        tenantEmail = intent.getStringExtra("TENANT_EMAIL")
//        tenantId = intent.getStringExtra("TENANT_ID")

//        tenantEmail?.let { loadTenantInfo(it) }


        // giao dien nhap mail
        if (tenantEmail.isNullOrEmpty()) {
            binding.etTenantEmail.visibility = View.VISIBLE
        } else {
            loadTenantInfo(tenantEmail!!)
        }

        binding.btnSaveContract.setOnClickListener {
            if (tenantEmail.isNullOrEmpty()) {
                tenantEmail = binding.etTenantEmail.text.toString()
                if (tenantEmail.isNullOrEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập email người thuê", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                loadTenantInfo(tenantEmail!!)
            } else {
                saveContractToFirebase()
            }
        }
    }

    private fun loadTenantInfo(email: String) {
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("users")
            .whereEqualTo("email", email)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    Toast.makeText(this, "Không tìm thấy người thuê với email này", Toast.LENGTH_SHORT).show()
                } else {
                    val user = documents.documents[0]
                    binding.etRenterName.setText(user.getString("username"))
                    binding.etRenterPhone.setText(user.getString("phone") ?: "")
                    binding.etRenterAddress.setText(user.getString("address") ?: "")
//                    tenantId = user.id
                    // Ẩn trường nhập email sau khi tìm thấy
                    binding.etTenantEmail.visibility = View.GONE
                    binding.tvSelectedEmail.visibility = View.VISIBLE
                    binding.tvSelectedEmail.text = "Email đã chọn: $email"
                    saveContractToFirebase() // Tự động lưu sau khi tải thông tin
                }
            }
            .addOnFailureListener { e ->

                Toast.makeText(this, "Lỗi khi tải thông tin: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveContractToFirebase() {
        val contract = ContractOnl(
            contractId = binding.etContractId.text.toString(),
            contractType = binding.etContractType.text.toString(),
            ownerId = auth.currentUser?.uid ?: "",
//            tenantId = tenantId ?: "",
            tenantEmail = tenantEmail ?: "",
            renterInfo = ContractOnl.RenterInfo(
                name = binding.etRenterName.text.toString(),
                cccd = binding.etRenterCccd.text.toString(),
                phone = binding.etRenterPhone.text.toString(),
                address = binding.etRenterAddress.text.toString()
            ),
            mainTenant = ContractOnl.Tenant(
                name = binding.etMainTenantName.text.toString(),
                cccd = binding.etMainTenantCccd.text.toString(),
                phone = binding.etMainTenantPhone.text.toString(),
                birthDate = binding.etMainTenantBirthDate.text.toString(),
                occupation = binding.etMainTenantOccupation.text.toString(),
                address = binding.etMainTenantAddress.text.toString()
            ),
            secondaryTenant = if (binding.etSecondaryTenantName.text.isNotEmpty()) {
                ContractOnl.Tenant(
                    name = binding.etSecondaryTenantName.text.toString(),
                    cccd = binding.etSecondaryTenantCccd.text.toString(),
                    phone = binding.etSecondaryTenantPhone.text.toString(),
                    birthDate = binding.etSecondaryTenantBirthDate.text.toString(),
                    occupation = binding.etSecondaryTenantOccupation.text.toString(),
                    address = binding.etSecondaryTenantAddress.text.toString()
                )
            } else null,
            rentalSpace = ContractOnl.RentalSpace(
                buildingName = binding.etBuildingName.text.toString(),
                roomNumber = binding.etRoomNumber.text.toString(),
                initialElectricity = binding.etInitialElectricity.text.toString(),
                rentalPrice = binding.etRentPrice.text.toString(),
                startDate = binding.etRentSignDate.text.toString(),
                endDate = binding.etRentExpiryDate.text.toString(),
                numberOfPeople = binding.etNumberOfPeople.text.toString(),
                numberOfVehicles = binding.etNumberOfVehicles.text.toString(),
                vehicleLicensePlate = binding.etVehicleLicensePlate.text.toString()

            ),
            id = binding.etContractId.text.toString()
        )
        if (tenantEmail.isNullOrEmpty()) {
            Toast.makeText(this, "Vui lòng chọn người thuê hợp lệ", Toast.LENGTH_SHORT).show()
            return
        }
        // Validate dữ liệu
//        if (contract.contractId.isEmpty() || contract.mainTenant.name.isEmpty()) {
//            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin bắt buộc", Toast.LENGTH_SHORT).show()
//            return
//        }

        // Lưu hợp đồng
        db.collection("contracts")
            .document(contract.contractId)
            .set(contract)
            .addOnSuccessListener {
                Toast.makeText(this, "Hợp đồng đã được tạo thành công", Toast.LENGTH_SHORT).show()
                sendNotificationToTenant(contract)
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi tạo hợp đồng: ${e.message}", Toast.LENGTH_SHORT).show()
            }

    }

    private fun sendNotificationToTenant(contract: ContractOnl) {
//        if (tenantId.isNullOrEmpty()) return

        val notification = hashMapOf(
            "type" to "new_contract",
            "title" to "Hợp đồng mới cần xác nhận",
            "message" to "Bạn có hợp đồng thuê phòng mới từ chủ trọ",
            "contractId" to contract.contractId,
            "timestamp" to System.currentTimeMillis(),
//            "recipientId" to tenantId,
            "read" to false
        )

        db.collection("notifications").add(notification)
    }

}