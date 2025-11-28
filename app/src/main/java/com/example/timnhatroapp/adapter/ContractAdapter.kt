package com.example.timnhatroapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.Contract

class ContractAdapter(
    private val contracts: List<Contract>,
    private val onView: (Contract) -> Unit,
    private val onDelete: (Contract) -> Unit
) : RecyclerView.Adapter<ContractAdapter.ContractViewHolder>() {

    inner class ContractViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTenant: TextView = itemView.findViewById(R.id.tvTenantName)
        val tvRoom: TextView = itemView.findViewById(R.id.tvRoomCode)
        val tvDates: TextView = itemView.findViewById(R.id.tvDates)
        val btnView: Button = itemView.findViewById(R.id.btnViewContract)
        val btnDelete: Button = itemView.findViewById(R.id.btnDeleteContract)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContractViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_contract, parent, false)
        return ContractViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContractViewHolder, position: Int) {
        val contract = contracts[position]
        holder.tvTenant.text = "Người thuê: ${contract.tenantName}"
        holder.tvRoom.text = "Mã phòng: ${contract.roomCode}"
        holder.tvDates.text = "Từ ${contract.startDate} đến ${contract.endDate}"
        holder.btnView.setOnClickListener { onView(contract) }
        holder.btnDelete.setOnClickListener { onDelete(contract) }
    }

    override fun getItemCount(): Int = contracts.size
}
