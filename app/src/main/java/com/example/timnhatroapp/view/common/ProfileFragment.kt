package com.example.timnhatroapp.view.common

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.timnhatroapp.databinding.FragmentProfileBinding
import com.example.timnhatroapp.view.landlord.RoomActivity
import com.example.timnhatroapp.view.landlord.CreatePostActivity
import com.example.timnhatroapp.view.landlord.ViewingScheduleManagementActivity
import com.example.timnhatroapp.view.tenant.ViewingScheduleActivity
import com.example.timnhatroapp.viewmodel.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val vm: ProfileViewModel by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        // Ngay khi Fragment được tạo, ẩn phần tìm kiếm
//        binding.searchTenant.visibility = View.GONE
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
            return binding.root
        }
        // Load user từ ViewModel
        vm.loadUser(currentUser.uid)
        // Quan sát sự thay đổi của user
        vm.user.observe(viewLifecycleOwner) { user ->
            // Đặt dữ liệu cho các TextView
            binding.tvName.text = user.username
            binding.tvGmail.text = user.email
            // Lưu thông tin người dùng vào SharedPreferences
            requireActivity()
                .getSharedPreferences("UserPrefs", AppCompatActivity.MODE_PRIVATE)
                .edit()
                .putString("username", user.username)
                .apply()
            // Kiểm tra loại tài khoản của người dùng
            val isLandlord = user.accountType == "Chủ trọ"
            // Ngay khi có dữ liệu người dùng, ẩn/hiển thị phần tìm kiếm cho phù hợp
//            if (isLandlord) {
//                binding.searchTenant.visibility = View.GONE // Ẩn phần tìm kiếm cho chủ trọ
//            } else {
//                binding.searchTenant.visibility = View.VISIBLE // Hiển thị phần tìm kiếm cho người thuê
//            }
            // Kiểm tra loại tài khoản và hiển thị các phần tử tương ứng
            if (!isLandlord) {
                // Ẩn phần Quản lý kho phòng và Đăng tin cho người thuê
                binding.rowViewingSchedule.visibility = View.GONE
                binding.rowManageInventory.visibility = View.GONE
                binding.rowPostNew.visibility = View.GONE
            } else {
                // Nếu là chủ trọ, hiển thị đầy đủ các phần
                binding.rowViewingSchedule.visibility = View.VISIBLE
                binding.rowManageInventory.visibility = View.VISIBLE
                binding.rowPostNew.visibility = View.VISIBLE
            }
        }
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Các sự kiện khác
        binding.btnBack.setOnClickListener { requireActivity().onBackPressed() }
        binding.rowViewingSchedule.setOnClickListener {
            startActivity(Intent(requireContext(), ViewingScheduleManagementActivity::class.java))
        }
        binding.rowManageInventory.setOnClickListener {
            startActivity(Intent(requireContext(), RoomActivity::class.java))
        }
        binding.rowPostNew.setOnClickListener {
            startActivity(Intent(requireContext(), CreatePostActivity::class.java))
        }
        binding.rowLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            requireActivity()
                .getSharedPreferences("UserPrefs", AppCompatActivity.MODE_PRIVATE)
                .edit().clear().apply()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
        binding.rowSchedule.setOnClickListener {
            startActivity(Intent(requireContext(), ViewingScheduleActivity::class.java))
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}