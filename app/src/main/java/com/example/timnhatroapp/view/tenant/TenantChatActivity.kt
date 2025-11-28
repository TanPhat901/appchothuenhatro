package com.example.timnhatroapp.view.tenant

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.timnhatroapp.adapter.MessageAdapter
import com.example.timnhatroapp.databinding.ActivityTenantChatBinding
import com.example.timnhatroapp.util.ChatRepositoryImpl
import com.example.timnhatroapp.viewmodel.ChatViewModel
import com.example.timnhatroapp.viewmodel.ChatViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class TenantChatActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTenantChatBinding
    private lateinit var viewModel: ChatViewModel
    private lateinit var messageAdapter: MessageAdapter
    private val repository = ChatRepositoryImpl()
    private val TAG = "TenantChatActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTenantChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Kiểm tra đăng nhập
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        if (currentUserId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập.", Toast.LENGTH_LONG).show()
            Log.e(TAG, "Người dùng chưa đăng nhập.")
            finish()
            return
        }

        // Lấy landlordId và propertyId từ intent
        var landlordId = intent.getStringExtra("LANDLORD_ID") ?: ""
        val propertyId = intent.getStringExtra("PROPERTY_ID") ?: ""
        Log.d(TAG, "Nhận được từ intent: landlordId=$landlordId, propertyId=$propertyId")

        // Nếu landlordId rỗng, lấy từ tài liệu phòng trọ
        if (landlordId.isEmpty() && propertyId.isNotEmpty()) {
            lifecycleScope.launch {
                try {
                    val propertyDoc = FirebaseFirestore.getInstance()
                        .collection("properties")
                        .document(propertyId)
                        .get()
                        .await()
                    if (propertyDoc.exists()) {
                        landlordId = propertyDoc.getString("landlordId") ?: ""
                        Log.d(TAG, "Lấy landlordId từ property/$propertyId: $landlordId")
                        if (landlordId.isEmpty()) {
                            Toast.makeText(this@TenantChatActivity, "Không tìm thấy thông tin người cho thuê.", Toast.LENGTH_SHORT).show()
                            Log.e(TAG, "landlordId rỗng trong tài liệu property/$propertyId")
                            finish()
                            return@launch
                        }
                    } else {
                        Toast.makeText(this@TenantChatActivity, "Không tìm thấy thông tin phòng trọ.", Toast.LENGTH_SHORT).show()
                        Log.e(TAG, "Tài liệu property/$propertyId không tồn tại")
                        finish()
                        return@launch
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Lỗi khi lấy tài liệu phòng trọ: ${e.message}", e)
                    Toast.makeText(this@TenantChatActivity, "Lỗi khi tải thông tin phòng trọ.", Toast.LENGTH_LONG).show()
                    finish()
                    return@launch
                }
            }
        }

        // Kiểm tra landlordId
        if (landlordId.isEmpty()) {
            Toast.makeText(this, "Không thể tải thông tin người cho thuê.", Toast.LENGTH_SHORT).show()
            Log.e(TAG, "LANDLORD_ID rỗng.")
            finish()
            return
        }

        // Lấy tên người cho thuê
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(landlordId)
            .addSnapshotListener { userDoc, error ->
                if (error != null) {
                    Log.e(TAG, "Lỗi khi lấy tài liệu người dùng với landlordId=$landlordId: ${error.message}", error)
                    Toast.makeText(this, "Lỗi khi lấy thông tin người cho thuê.", Toast.LENGTH_LONG).show()
                    binding.toolbar.title = "Chat với người cho thuê"
                    binding.tvTenantName.text = "Đang trò chuyện với: Người cho thuê không xác định"
                    return@addSnapshotListener
                }

                if (userDoc != null && userDoc.exists()) {
                    val data = userDoc.data
                    Log.d(TAG, "Dữ liệu tài liệu users/$landlordId: $data")
                    val landlordName = userDoc.getString("username") ?: "Người cho thuê không xác định"
                    Log.d(TAG, "Tên người cho thuê: $landlordName")

                    // Cập nhật toolbar
                    setSupportActionBar(binding.toolbar)
                    supportActionBar?.title = "Chat với $landlordName"
                    supportActionBar?.setDisplayHomeAsUpEnabled(true)

                    // Cập nhật TextView
                    binding.tvTenantName.text = "Đang trò chuyện với: $landlordName"
                } else {
                    Log.e(TAG, "Tài liệu users/$landlordId không tồn tại hoặc rỗng")
                    Toast.makeText(this, "Không tìm thấy thông tin người cho thuê.", Toast.LENGTH_LONG).show()
                    binding.toolbar.title = "Chat với người cho thuê"
                    binding.tvTenantName.text = "Đang trò chuyện với: Người cho thuê không xác định"
                }
            }

        // Khởi tạo ViewModel
        viewModel = ViewModelProvider(this, ChatViewModelFactory(repository))
            .get(ChatViewModel::class.java)

        // Thiết lập RecyclerView
        setupRecyclerView(currentUserId)

        // Kiểm tra hoặc tạo phiên chat
        lifecycleScope.launch {
            try {
                val chatSessionId = viewModel.createChatSession(currentUserId, landlordId, propertyId)
                Log.d(TAG, "Khởi tạo chat: chatSessionId=$chatSessionId, landlordId=$landlordId")

                // Lắng nghe tin nhắn
                viewModel.listenForMessages(chatSessionId)

                // Thu thập tin nhắn
                lifecycleScope.launch {
                    viewModel.messages.collectLatest { messages ->
                        messageAdapter.submitList(messages)
                        binding.rvChatMessages.scrollToPosition(messages.size - 1)
                        Log.d(TAG, "Đã nhận ${messages.size} tin nhắn")
                    }
                }

                // Gửi tin nhắn
                binding.btnSend.setOnClickListener {
                    val content = binding.etMessage.text.toString().trim()
                    if (content.isNotEmpty()) {
                        viewModel.sendMessage(chatSessionId, currentUserId, landlordId, content)
                        binding.etMessage.text.clear()
                        Log.d(TAG, "Gửi tin nhắn: $content")
                    } else {
                        Toast.makeText(this@TenantChatActivity, "Vui lòng nhập nội dung tin nhắn.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi khi kiểm tra/tạo phiên chat: $e")
                Toast.makeText(this@TenantChatActivity, "Lỗi khi tải phiên chat.", Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    private fun setupRecyclerView(currentUserId: String) {
        messageAdapter = MessageAdapter(currentUserId)
        binding.rvChatMessages.apply {
            adapter = messageAdapter
            layoutManager = LinearLayoutManager(this@TenantChatActivity)
        }
        Log.d(TAG, "RecyclerView đã được thiết lập với userId: $currentUserId")
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}