package com.example.timnhatroapp.adapter

import android.content.Context
import android.graphics.Paint
import android.icu.text.DecimalFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.bumptech.glide.Glide
import com.example.timnhatroapp.R

import com.example.timnhatroapp.model.Room

class RoomAdapterTantent(
    private var context: Context,

    private val onItemClick: (Room) -> Unit
) : RecyclerView.Adapter<RoomAdapterTantent.RoomViewHolder>() {
    private val roomList = mutableListOf<Room>()

    inner class RoomViewHolder(view: View): RecyclerView.ViewHolder(view){
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvAddress: TextView = view.findViewById(R.id.tvAddress)
        val tvInfo: TextView = view.findViewById(R.id.tvInfo)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvDiscount: TextView = view.findViewById(R.id.tvDiscount)
        val imgRoom: ImageView = view.findViewById(R.id.imgRoom)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_room, parent,false)
        return RoomViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = roomList[position]
        // hien thi thong tin phong
        holder.tvTitle.text= "Phòng ${room.title}"
        holder.tvStatus.text=if (room.available)"Còn Trống" else "Đã thuê"
        holder.tvStatus.setTextColor(
            ContextCompat.getColor(holder.itemView.context,
                if(room.available) android.R.color.holo_green_dark else android.R.color.holo_red_dark)
        )
        holder.tvTitle.text="${room.roomNumber} - ${room.title}"
        holder.tvAddress.text = room.address
        holder.tvInfo.text="${room.area}m² | ${room.capacity} người | Tầng ${room.floor}"
        holder.tvPrice.text=formatPrice(room.price)

//        if (room.discountPrice > 0 && room.discountPrice < room.price){
//            holder.tvDiscount.visibility=View.VISIBLE
//            holder.tvDiscount.text="${room.discountPrice}VNĐ"
//            holder.tvDiscount.paintFlags = holder.tvDiscount.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
//
//
//        }else{
//            holder.tvDiscount.visibility = View.GONE
//        }
        if (room.discountPrice > 0 && room.discountPrice < room.price) {
            holder.tvDiscount.visibility = View.VISIBLE
            holder.tvDiscount.text = "${room.discountPrice}đ"
            holder.tvDiscount.paintFlags = holder.tvDiscount.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvDiscount.visibility = View.GONE
        }
        if (room.available) {
            holder.tvStatus.text = "✅ Còn phòng"
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark))
        } else {
            holder.tvStatus.text = "⛔ Hết phòng"
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark))
        }
        if (room.images.isNotEmpty()){
            Glide.with(context).load(room.images).into(holder.imgRoom)
        }
        holder.imgRoom.load(room.images.firstOrNull()) {
            placeholder(R.drawable.ic_launcher_background)
            error(R.drawable.ic_launcher_background)
        }
        holder.itemView.setOnClickListener {
            onItemClick(room)
        }


    }

    override fun getItemCount() = roomList.size
    private fun formatPrice(price: Int): String{
        val formatter = DecimalFormat("#,###đ")
        return formatter.format(price)
    }
    fun updateList(newList: List<Room>) {
        roomList.apply {
            clear()
            addAll(newList)
        }
        notifyDataSetChanged()
    }
}