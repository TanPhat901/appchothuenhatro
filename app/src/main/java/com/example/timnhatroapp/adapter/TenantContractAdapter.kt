package com.example.timnhatroapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.Contract

class TenantContractAdapter(
    private val contracts: List<Contract>,
    private val onView: (Contract) -> Unit,
    private val onConfirm: (Contract) -> Unit,
    private val onReject: (Contract) -> Unit
) : RecyclerView.Adapter<TenantContractAdapter.ContractViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContractViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tenant_contract, parent, false)
        return ContractViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContractViewHolder, position: Int) {
        val contract = contracts[position]
        holder.bind(contract)

        holder.btnView.setOnClickListener { onView(contract) }
        holder.btnConfirm.setOnClickListener { onConfirm(contract) }


        // Hiển thị trạng thái hợp đồng
        when (contract.status) {
            "confirmed" -> {
                holder.btnConfirm.isEnabled = false

                holder.statusText.text = "Đã xác nhận"
            }
            "rejected" -> {
                holder.btnConfirm.isEnabled = false

                holder.statusText.text = "Đã từ chối"
            }
            else -> {
                holder.btnConfirm.isEnabled = true

                holder.statusText.text = "Chờ xác nhận"
            }
        }
    }

    override fun getItemCount() = contracts.size

    inner class ContractViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val btnView: Button = itemView.findViewById(R.id.btnView)
        val btnConfirm: Button = itemView.findViewById(R.id.btnConfirm)

        val statusText: TextView = itemView.findViewById(R.id.tvStatus)
        private val tvRoomCode: TextView = itemView.findViewById(R.id.tvRoomCode)
        private val tvStartDate: TextView = itemView.findViewById(R.id.tvStartDate)

        fun bind(contract: Contract) {
            tvRoomCode.text = "Phòng: ${contract.roomCode}"
            tvStartDate.text = "Ngày bắt đầu: ${contract.startDate}"
        }
    }
}