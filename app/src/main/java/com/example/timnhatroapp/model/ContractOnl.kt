package com.example.timnhatroapp.model
import android.os.Parcelable
import com.google.firebase.Timestamp
import kotlinx.parcelize.Parcelize
@Parcelize
data class ContractOnl(
    val contractId: String = "",
    val contractType: String = "",
    val contractStatus: String = "pending", // pending, confirmed, cancelled
    val createdAt: Timestamp = Timestamp.now(),
    val ownerId: String = "", // ID chủ trọ
    val tenantId: String = "", // ID khách thuê
    val tenantEmail: String = "", // Email khách thuê
    val rentalPrice: String = "", // Giá phòng
    val startDate: String = "", // Ngày bắt đầu
    val endDate: String = "", // Ngày kết thúc
    val renterInfo: RenterInfo = RenterInfo(),
    val mainTenant: Tenant = Tenant(),
    val secondaryTenant: Tenant? = null,
    val rentalSpace: RentalSpace = RentalSpace(),
    val id: String = ""
) : Parcelable {

    @Parcelize
    data class RenterInfo(
        val name: String = "",
        val cccd: String = "",
        val phone: String = "",
        val address: String = ""
    ) : Parcelable

    @Parcelize
    data class Tenant(
        val name: String = "",
        val cccd: String = "",
        val phone: String = "",
        val birthDate: String = "",
        val occupation: String = "",
        val address: String = ""
    ) : Parcelable

    @Parcelize
    data class RentalSpace(
        val buildingName: String = "",
        val roomNumber: String = "",
        val initialElectricity: String = "",

        val numberOfPeople: String = "",
        val numberOfVehicles: String = "",
        val vehicleLicensePlate: String = "",
        val rentalPrice: String = "",
        val startDate: String = "",
        val endDate: String = ""
    ) : Parcelable

}