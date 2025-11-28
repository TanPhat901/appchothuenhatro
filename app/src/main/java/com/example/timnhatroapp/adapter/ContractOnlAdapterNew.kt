package com.example.timnhatroapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.ContractOnl
import com.google.firebase.firestore.FirebaseFirestore

class ContractOnlAdapterNew(
    private val contracts: MutableList<ContractOnl>,
    private val db: FirebaseFirestore
) : RecyclerView.Adapter<ContractOnlAdapterNew.ContractViewHolder>() {

    inner class ContractViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvContractCode: TextView = itemView.findViewById(R.id.tvContractCode)
        val tvContractType: TextView = itemView.findViewById(R.id.tvContractType)
        val tvBuilding: TextView = itemView.findViewById(R.id.tvBuilding)
        val tvRoom: TextView = itemView.findViewById(R.id.tvRoom)
        val tvRentPrice: TextView = itemView.findViewById(R.id.tvRentPrice)
        val tvSignDate: TextView = itemView.findViewById(R.id.tvSignDate)
        val tvExpiryDate: TextView = itemView.findViewById(R.id.tvExpiryDate)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val btnDelete: Button = itemView.findViewById(R.id.btDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContractViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_contract_onl, parent, false)
        return ContractViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContractViewHolder, position: Int) {
        val contract = contracts[position]

        holder.tvContractCode.text = contract.contractId ?: ""
        holder.tvContractType.text = contract.contractType ?: ""
        holder.tvBuilding.text = contract.rentalSpace?.buildingName ?: ""
        holder.tvRoom.text = contract.rentalSpace?.roomNumber ?: ""
        holder.tvRentPrice.text = contract.rentalSpace?.rentalPrice ?: ""
        holder.tvSignDate.text = contract.rentalSpace?.startDate ?: ""
        holder.tvExpiryDate.text = contract.rentalSpace?.endDate ?: ""
        holder.tvStatus.text = contract.contractStatus ?: ""

        holder.btnDelete.setOnClickListener {
            val contractId = contract.contractId
            if (!contractId.isNullOrEmpty()) {
                db.collection("contracts").document(contractId)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(holder.itemView.context, "Xóa hợp đồng thành công!", Toast.LENGTH_SHORT).show()
                        contracts.removeAt(position)
                        notifyItemRemoved(position)
                        notifyItemRangeChanged(position, contracts.size)  // update lại vị trí các phần tử
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(holder.itemView.context, "Lỗi khi xóa hợp đồng: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(holder.itemView.context, "Hợp đồng không hợp lệ!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = contracts.size
}
