package com.example.timnhatroapp.view.landlord

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.timnhatroapp.adapter.MessageAdapter
import com.example.timnhatroapp.databinding.FragmentLandlordChatBinding
import com.example.timnhatroapp.util.ChatRepositoryImpl
import com.example.timnhatroapp.viewmodel.ChatViewModel
import com.example.timnhatroapp.viewmodel.ChatViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class LandlordChatFragment : Fragment() {
    private var _binding: FragmentLandlordChatBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ChatViewModel
    private lateinit var messageAdapter: MessageAdapter
    private val TAG = "LandlordChatFragment"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLandlordChatBinding.inflate(inflater, container, false)
        Log.d(TAG, "Arguments nhận được: ${arguments?.toString()}")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState    )

        val landlordId = FirebaseAuth.getInstance().currentUser?.uid
        if (landlordId == null) {
            Toast.makeText(requireContext(), "Vui lòng đăng nhập để tiếp tục.", Toast.LENGTH_LONG).show()
            Log.e(TAG, "Người dùng chưa đăng nhập.")
            requireActivity().supportFragmentManager.popBackStack()
            return
        }

        val chatSessionId = arguments?.getString("CHAT_SESSION_ID") ?: ""
        val tenantId = arguments?.getString("TENANT_ID") ?: ""
        val tenantName = arguments?.getString("TENANT_NAME") ?: "Người thuê ($tenantId)"

        Log.d(TAG, "CHAT_SESSION_ID: $chatSessionId")
        Log.d(TAG, "TENANT_ID: $tenantId")
        Log.d(TAG, "TENANT_NAME: $tenantName")
        Log.d(TAG, "landlordId: $landlordId")

        if (chatSessionId.isEmpty() || tenantId.isEmpty()) {
            val errorMessage = when {
                chatSessionId.isEmpty() && tenantId.isEmpty() -> "Thiếu cả ID phiên chat và ID người thuê."
                chatSessionId.isEmpty() -> "Thiếu ID phiên chat."
                else -> "Thiếu ID người thuê."
            }
            Toast.makeText(requireContext(), "Lỗi: $errorMessage", Toast.LENGTH_LONG).show()
            Log.e(TAG, "Thiếu dữ liệu: chatSessionId=$chatSessionId, tenantId=$tenantId")
            requireActivity().supportFragmentManager.popBackStack()
            return
        }

        val repository = ChatRepositoryImpl()
        viewModel = ViewModelProvider(this, ChatViewModelFactory(repository))
            .get(ChatViewModel::class.java)

        setupRecyclerView(landlordId)
        viewModel.listenForMessages(chatSessionId)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.messages.collectLatest { messages ->
                messageAdapter.submitList(messages)
                binding.rvChatMessages.scrollToPosition(messages.size - 1)
                Log.d(TAG, "Đã nhận ${messages.size} tin nhắn: $messages")
            }
        }

        binding.btnSend.setOnClickListener {
            val content = binding.etMessage.text.toString().trim()
            if (content.isNotEmpty()) {
                viewModel.sendMessage(chatSessionId, landlordId, tenantId, content)
                binding.etMessage.text.clear()
                Log.d(TAG, "Gửi tin nhắn: $content")
            } else {
                Toast.makeText(requireContext(), "Vui lòng nhập nội dung tin nhắn.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.toolbar.title = "Chat với $tenantName"
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }
        binding.tvTenantName.text = "Đang trò chuyện với: $tenantName"
        Log.d(TAG, "Cập nhật giao diện: toolbar.title=Chat với $tenantName, tvTenantName=Đang trò chuyện với: $tenantName")
    }

    private fun setupRecyclerView(currentUserId: String) {
        messageAdapter = MessageAdapter(currentUserId)
        binding.rvChatMessages.apply {
            adapter = messageAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
        Log.d(TAG, "RecyclerView đã được thiết lập với userId: $currentUserId")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        Log.d(TAG, "Fragment đã được hủy")
    }
}