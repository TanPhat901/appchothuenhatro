package com.example.timnhatroapp.view.tenant

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.TenantRoomAdapter
import com.example.timnhatroapp.model.Room
import com.example.timnhatroapp.view.*
import com.example.timnhatroapp.view.common.SearchFragment
import com.example.timnhatroapp.view.landlord.RoomDetailActivity
import com.example.timnhatroapp.viewmodel.TenantRoomViewModel
import com.google.android.material.snackbar.Snackbar

class TenantHomeFragment : Fragment() {
    private val viewModel: TenantRoomViewModel by viewModels()
    private lateinit var txtUserName: TextView
    private lateinit var edtSearch: EditText
    private lateinit var btnFilter: ImageView
    private lateinit var btnPromoDetail: Button
    private lateinit var layoutStudent: LinearLayout
    private lateinit var layoutLoft: LinearLayout
    private lateinit var layoutApartment: LinearLayout
    private lateinit var layoutCheap: LinearLayout
    private lateinit var bottomNavigation: com.google.android.material.bottomnavigation.BottomNavigationView
    private lateinit var recyclerView: RecyclerView
    private lateinit var roomAdapter: TenantRoomAdapter
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Gắn layout fragment
        return inflater.inflate(R.layout.fragment_tenant_main, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recyclerView = view.findViewById(R.id.rvListRooms)

        // Thiết lập RecyclerView
        roomAdapter = TenantRoomAdapter(emptyList()) { room ->
            openRoomDetailScreen(room)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = roomAdapter // Gắn adapter ngay lập tức

        // Quan sát LiveData từ ViewModel
        viewModel.rooms.observe(viewLifecycleOwner) { rooms ->
            roomAdapter.updateRooms(rooms ?: emptyList())
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Snackbar.make(recyclerView, it, Snackbar.LENGTH_LONG).show()
            }
        }

        // Tải danh sách phòng
        viewModel.loadAvailableRooms()
        // Ánh xạ view từ layout
        txtUserName = view.findViewById(R.id.txtUsername)
        edtSearch = view.findViewById(R.id.edtSearch)
        btnFilter = view.findViewById(R.id.btnFilter)
//        btnPromoDetail = view.findViewById(R.id.btnPromoDetail)
        layoutStudent = view.findViewById(R.id.layoutStudent)
        layoutLoft = view.findViewById(R.id.layoutLoft)
        layoutApartment = view.findViewById(R.id.layoutApartment)
        layoutCheap = view.findViewById(R.id.layoutCheap)
        bottomNavigation = view.findViewById(R.id.bottomNavigation)

        // Lấy tên từ SharedPreferences
        val sharedPref = activity?.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val userName = sharedPref?.getString("username", "Người dùng")
        txtUserName.text = userName

        // Chức năng tìm kiếm
        edtSearch.setOnClickListener {
            startActivity(Intent(requireContext(), SearchFragment::class.java))
        }

        layoutStudent.setOnClickListener {
            startActivity(Intent(requireContext(), RoomStudentActivity::class.java))
        }
        layoutLoft.setOnClickListener {
            startActivity(Intent(requireContext(), RoomLoftActivity::class.java))
//            val intent = Intent(requireContext(), RoomLoftActivity::class.java)
//            intent.putExtra("FILTER", "LOFT") // Truyền bộ lọc
//            startActivity(intent)

        }
        layoutApartment.setOnClickListener {
            startActivity(Intent(requireContext(), RoomApartmentActivity::class.java))
        }
        layoutCheap.setOnClickListener {
            startActivity(Intent(requireContext(), RomCheapActivity::class.java))
        }

//        bottomNavigation.setOnItemSelectedListener { item ->
//            when (item.itemId) {
//                R.id.nav_home_tenant -> {
//                    // Không cần chuyển trang nếu đã ở Home
//                    true
//                }
//
//                R.id.nav_profile_tenant -> {
//                    parentFragmentManager.beginTransaction()
//                        .replace(R.id.fragment_container, ProfileFragment())
//                        .addToBackStack(null)
//                        .commit()
//                    true
//                }
//
//                R.id.nav_roomSearch_tenant -> {
//                    startActivity(Intent(requireContext(), SearchActivity::class.java))
//                    true
//                }
//
//                else -> false
//            }
//        }
    }
    private fun openRoomDetailScreen(room: Room) {
        val intent = Intent(requireContext(), RoomDetailActivity::class.java)
        intent.putExtra("ROOM_ID", room.id)
        startActivity(intent)
    }
}