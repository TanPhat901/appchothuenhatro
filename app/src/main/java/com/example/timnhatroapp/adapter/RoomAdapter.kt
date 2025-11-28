package com.example.timnhatroapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.Room
import android.graphics.Paint
import coil.load
import java.text.NumberFormat
import java.util.Locale

class RoomAdapter(

    private val rooms: List<Room>,
    private val onEdit: (Room) -> Unit,
    private val onDelete: (Room) -> Unit,
    private val onToggleAvailability: (Room) -> Unit,
    private val onDetail: (Room) -> Unit
) : RecyclerView.Adapter<RoomAdapter.RoomViewHolder>() {


    inner class RoomViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
//        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
//        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
        val tvAddress: TextView = view.findViewById(R.id.tvAddress)
        val tvInfo: TextView = view.findViewById(R.id.tvInfo)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvDiscount: TextView = view.findViewById(R.id.tvDiscount)
        val imgRoom: ImageView = view.findViewById(R.id.imgRoom)

//        val btnToggleStatus: ImageButton = view.findViewById(R.id.btnToggleStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_room, parent, false)
        return RoomViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = rooms[position]
        holder.tvTitle.text = room.title
        holder.tvStatus.text = if (room.available) "Còn trống" else "Đã thuê"
        holder.tvStatus.setTextColor(
            ContextCompat.getColor(holder.itemView.context,
                if (room.available) android.R.color.holo_green_dark else android.R.color.holo_red_dark
            )
        )
        holder.tvTitle.text = "${room.roomNumber} - ${room.title}"
        holder.tvAddress.text = room.address
        holder.tvInfo.text = "${room.area}m² | ${room.capacity} người | Tầng ${room.floor}"
        holder.tvPrice.text = "${room.price}đ"


        if (room.discountPrice > 0 && room.discountPrice < room.price) {
            holder.tvDiscount.visibility = View.VISIBLE
            holder.tvDiscount.text = "${room.price}đ" // Giá gốc
            holder.tvDiscount.paintFlags = holder.tvDiscount.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            holder.tvPrice.text = "${room.discountPrice}đ" // Giá sau khuyến mãi
        } else {
            holder.tvDiscount.visibility = View.GONE
            holder.tvPrice.text = "${room.price}đ"
        }


        holder.imgRoom.load(room.images.firstOrNull()) {
            placeholder(R.drawable.ic_launcher_background)
            error(R.drawable.ic_launcher_background)
        }

        holder.itemView.setOnClickListener {
            val popup = PopupMenu(holder.itemView.context, it)
            popup.menuInflater.inflate(R.menu.room_item_menu, popup.menu)
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {

                    R.id.menu_detail -> {
                        onDetail(room)
                        true
                    }
                    R.id.menu_edit -> {
                        onEdit(room)
                        true
                    }
                    R.id.menu_delete -> {
                        onDelete(room)
                        true
                    }
                    R.id.menu_toggle_status -> {
                        onToggleAvailability(room)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun getItemCount() = rooms.size
}
