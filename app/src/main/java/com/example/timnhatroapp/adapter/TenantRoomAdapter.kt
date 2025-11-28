package com.example.timnhatroapp.adapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.timnhatroapp.R
import com.example.timnhatroapp.model.Room
import java.text.NumberFormat
import java.util.Locale

class TenantRoomAdapter(
    private var roomList: List<Room>,
    private val onRoomClick: (Room) -> Unit
) : RecyclerView.Adapter<TenantRoomAdapter.RoomViewHolder>() {

    class RoomViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgRoom: ImageView = itemView.findViewById(R.id.imgRoom)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvAddress: TextView = itemView.findViewById(R.id.tvAddress)
        val tvInfo: TextView = itemView.findViewById(R.id.tvInfo)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvDiscount: TextView = itemView.findViewById(R.id.tvDiscount)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_room, parent, false)
        return RoomViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = roomList[position]
        holder.tvTitle.text = "${room.roomNumber} - ${room.title}"
        holder.tvAddress.text = room.address
        holder.tvInfo.text = "${room.area}m² | ${room.capacity} người | Tầng ${room.floor}"

        // Định dạng giá tiền
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        holder.tvPrice.text = "${formatter.format(room.price)}đ"
        holder.tvDiscount.text = if (room.discountPrice > 0) "${formatter.format(room.discountPrice)}đ" else ""

        // Hiển thị trạng thái
        holder.tvStatus.text = if (room.available) "✅ Còn phòng" else "❌ Hết phòng"

        // Tải ảnh đầu tiên từ danh sách images
        val imageUrl = room.images.firstOrNull()?.takeIf { it.isNotBlank() }
        Glide.with(holder.itemView.context)
            .load(imageUrl ?: R.drawable.ic_launcher_background)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .into(holder.imgRoom)

        // Xử lý sự kiện nhấn
        holder.itemView.setOnClickListener { onRoomClick(room) }
    }

    override fun getItemCount(): Int = roomList.size

    fun updateRooms(newRooms: List<Room>) {
        roomList = newRooms
        notifyDataSetChanged()
    }
}