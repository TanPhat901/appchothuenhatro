package com.example.timnhatroapp.adapter

import android.icu.text.SimpleDateFormat
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import com.example.timnhatroapp.R
import com.example.timnhatroapp.view.landlord.ChatSessionItem
import java.util.Date
import java.util.Locale
import android.icu.util.TimeZone
class ChatSessionAdapter(
    private val onItemClick: (chatSessionId: String, tenantId: String, tenantName: String) -> Unit
) : RecyclerView.Adapter<ChatSessionAdapter.ViewHolder>() {
    private var chatSessions = listOf<ChatSessionItem>()
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("vi", "VN")).apply {
        timeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTenantName: TextView = itemView.findViewById(R.id.tv_tenant_name)
        val tvLastMessage: TextView = itemView.findViewById(R.id.tv_last_message)
        val tvLastMessageTime: TextView = itemView.findViewById(R.id.
        tv_last_message_time)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_session, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val session = chatSessions[position]
        Log.d(TAG, "Hiển thị tenantName=${session.tenantName} cho tenantId=${session.tenantId}")
        holder.tvTenantName.text = session.tenantName
        holder.tvLastMessage.text = session.lastMessage.takeIf { it.isNotEmpty() } ?: "Chưa có tin nhắn"
        holder.tvLastMessageTime.text = if (session.lastMessageTime > 0) {
            dateFormat.format(Date(session.lastMessageTime))
        } else {
            ""
        }
        holder.itemView.setOnClickListener {
            onItemClick(session.chatSessionId, session.tenantId, session.tenantName)
        }
    }

    override fun getItemCount(): Int = chatSessions.size

    fun submitList(list: List<ChatSessionItem>) {
        Log.d(TAG, "Cập nhật danh sách chatSessions: $list")
        chatSessions = list
        notifyDataSetChanged()
    }

    companion object {
        private const val TAG = "ChatSessionAdapter"
    }
}