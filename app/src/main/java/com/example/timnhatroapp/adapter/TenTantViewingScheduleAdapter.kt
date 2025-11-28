package com.example.timnhatroapp.adapter


import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.ViewingSchedule
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*


class TenTantViewingScheduleAdapter(
    private val scheduleList: List<ViewingSchedule>,
    private val onConfirmClick: (ViewingSchedule) -> Unit
) : RecyclerView.Adapter<TenTantViewingScheduleAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTenantName: TextView = itemView.findViewById(R.id.tvTenantNameTentant)
        val tvRoomTitle: TextView = itemView.findViewById(R.id.tvRoomTitleTentant)
        val tvScheduleTime: TextView = itemView.findViewById(R.id.tvScheduleTimeTentant)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatusTentant)
        val btnConfirm: Button = itemView.findViewById(R.id.btnConfirmTentant)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_viewing_schedule_tentant, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val schedule = scheduleList[position]
        holder.tvTenantName.text = schedule.tenantName
        holder.tvRoomTitle.text = schedule.roomTitle
        holder.tvScheduleTime.text = formatDate(schedule.scheduleTime)
        holder.tvStatus.text = when (schedule.status) {
            "pending" -> "Trạng thái: Chưa xác nhận"
            "confirmed" -> "Trạng thái: Đã xác nhận"
            "cancelled" -> "Trạng thái: Đã hủy"
            else -> "Trạng thái: Không rõ"
        }

        holder.btnConfirm.apply {
            isEnabled = schedule.status == "pending"
            text = if (schedule.status == "pending") "Hủy lịch" else "Đã hủy"
            setOnClickListener {
                if (schedule.status == "pending") {
                    onConfirmClick(schedule)
                }
            }
        }
    }

    override fun getItemCount(): Int = scheduleList.size

    private fun formatDate(date: Date?): String {
        if (date == null) return "Không xác định"
        val formatter = SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.getDefault())
        return formatter.format(date)
    }
}
