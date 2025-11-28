package com.example.timnhatroapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.User

class AdminAdapter(
    private val onChangeType: (User) -> Unit,
    private val onDelete: (User) -> Unit
) : RecyclerView.Adapter<AdminAdapter.ViewHolder>() {
    private var users = listOf<User>()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUsername: TextView = itemView.findViewById(R.id.tv_username)
        val tvEmail: TextView = itemView.findViewById(R.id.tv_email)
        val tvAccountType: TextView = itemView.findViewById(R.id.tv_account_type)
        val btnChangeType: Button = itemView.findViewById(R.id.btn_change_type)
        val btnDelete: Button = itemView.findViewById(R.id.btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        holder.tvUsername.text = user.username
        holder.tvEmail.text = user.email
        holder.tvAccountType.text = user.accountType
        holder.btnChangeType.setOnClickListener {
            onChangeType(user)
        }
        holder.btnDelete.setOnClickListener {
            onDelete(user)
        }
    }

    override fun getItemCount(): Int = users.size

    fun submitList(list: List<User>) {
        users = list
        notifyDataSetChanged()
    }
}