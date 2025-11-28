package com.example.timnhatroapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.ContractOnl

class ContractOnlAdapter(
    private val contractList: MutableList<ContractOnl>
) : RecyclerView.Adapter<ContractOnlAdapter.ContractViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContractViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_contract_onl, parent, false)
        return ContractViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContractViewHolder, position: Int) {
        val contract = contractList[position]

        // Gán dữ liệu vào các TextView
        holder.tvContractCode.text = contract.contractId
        holder.tvContractType.text = contract.contractType
        holder.tvContractStatus.text = contract.contractStatus
//        holder.tvLandlordName.text = contract.renterInfo.name // Chủ trọ (RenterInfo)
        holder.tvTenantName.text = contract.mainTenant.name  // Người thuê chính
        holder.tvBuildingName.text = contract.rentalSpace.buildingName
        holder.tvRoom.text = contract.rentalSpace.roomNumber
    }

    override fun getItemCount(): Int = contractList.size

    class ContractViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvContractCode: TextView = itemView.findViewById(R.id.tvContractCode)
        val tvContractType: TextView = itemView.findViewById(R.id.tvContractType)
        val tvContractStatus: TextView = itemView.findViewById(R.id.tvStatus)
//        val tvLandlordName: TextView = itemView.findViewById(R.id.tvLandlordName)
        val tvTenantName: TextView = itemView.findViewById(R.id.tvTenantName)
        val tvBuildingName: TextView = itemView.findViewById(R.id.tvBuildingName)
        val tvRoom: TextView = itemView.findViewById(R.id.tvRoom)
    }

    // Phương thức cập nhật danh sách hợp đồng
    fun updateData(newContractList: List<ContractOnl>) {
        contractList.clear()
        contractList.addAll(newContractList)
        notifyDataSetChanged()
    }
}
