package com.example.timnhatroapp.view.landlord

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.timnhatroapp.R
import com.example.timnhatroapp.adapter.ChatSessionAdapter
import com.example.timnhatroapp.databinding.FragmentChatListBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

data class ChatSessionItem(
    val chatSessionId: String,
    val tenantId: String,
    val tenantName: String,
    val lastMessage: String = "",
    val lastMessageTime: Long = 0
)

class ChatListFragment : Fragment() {
    private var _binding: FragmentChatListBinding? = null
    private val binding get() = _binding!!
    private val TAG = "ChatListFragment"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = binding.rvChatSessions
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        val adapter = ChatSessionAdapter { chatSessionId, tenantId, tenantName ->
            Log.d(TAG, "Chọn tenant: chatSessionId=$chatSessionId, tenantId=$tenantId, tenantName=$tenantName")
            val fragment = LandlordChatFragment()
            val bundle = Bundle().apply {
                putString("CHAT_SESSION_ID", chatSessionId)
                putString("TENANT_ID", tenantId)
                putString("TENANT_NAME", tenantName)
            }
            Log.d(TAG, "Truyền arguments: $bundle")
            fragment.arguments = bundle
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
        recyclerView.adapter = adapter

        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        if (currentUserId == null) {
            Log.e(TAG, "Người dùng chưa đăng nhập.")
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.rvChatSessions.visibility = View.GONE
        binding.tvEmptyState.visibility = View.GONE

        FirebaseFirestore.getInstance()
            .collection("chat_sessions")
            .whereEqualTo("landlordId", currentUserId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val chatSessions = mutableListOf<ChatSessionItem>()
                if (querySnapshot.isEmpty) {
                    binding.progressBar.visibility = View.GONE
                    binding.rvChatSessions.visibility = View.GONE
                    binding.tvEmptyState.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                for (doc in querySnapshot) {
                    val chatSessionId = doc.id
                    val tenantId = doc.getString("tenantId") ?: continue
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(tenantId)
                        .get()
                        .addOnSuccessListener { userDoc ->
                            val tenantName = userDoc.getString("username")
                                ?: userDoc.getString("name")
                                ?: userDoc.getString("fullName")
                                ?: userDoc.getString("displayName")
                                ?: "Người thuê ($tenantId)"
                            Log.d(TAG, "Tenant doc data for $tenantId: ${userDoc.data}")

                            // Lấy tin nhắn cuối
                            FirebaseFirestore.getInstance()
                                .collection("chat_sessions")
                                .document(chatSessionId)
                                .collection("messages")
                                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                                .limit(1)
                                .get()
                                .addOnSuccessListener { messageSnapshot ->
                                    var lastMessage = ""
                                    var lastMessageTime = 0L
                                    if (!messageSnapshot.isEmpty) {
                                        val message = messageSnapshot.documents[0].toObject(com.example.timnhatroapp.model.Message::class.java)
                                        lastMessage = message?.content ?: ""
                                        lastMessageTime = message?.timestamp ?: 0L
                                    }
                                    chatSessions.add(ChatSessionItem(chatSessionId, tenantId, tenantName, lastMessage, lastMessageTime))
                                    adapter.submitList(chatSessions.sortedByDescending { it.lastMessageTime })
                                    binding.progressBar.visibility = View.GONE
                                    binding.rvChatSessions.visibility = View.VISIBLE
                                    binding.tvEmptyState.visibility = View.GONE
                                }
                                .addOnFailureListener { e ->
                                    Log.e(TAG, "Lỗi khi lấy tin nhắn cuối cho $chatSessionId: $e")
                                    chatSessions.add(ChatSessionItem(chatSessionId, tenantId, tenantName))
                                    adapter.submitList(chatSessions.sortedByDescending { it.lastMessageTime })
                                    binding.progressBar.visibility = View.GONE
                                    binding.rvChatSessions.visibility = View.VISIBLE
                                    binding.tvEmptyState.visibility = View.GONE
                                }
                        }
                        .addOnFailureListener { e ->
                            Log.e(TAG, "Lỗi khi lấy tên tenant $tenantId: $e")
                            chatSessions.add(ChatSessionItem(chatSessionId, tenantId, "Người thuê ($tenantId)"))
                            adapter.submitList(chatSessions.sortedByDescending { it.lastMessageTime })
                            binding.progressBar.visibility = View.GONE
                            binding.rvChatSessions.visibility = View.VISIBLE
                            binding.tvEmptyState.visibility = View.GONE
                        }
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Lỗi khi lấy danh sách chat: $e")
                binding.progressBar.visibility = View.GONE
                binding.rvChatSessions.visibility = View.GONE
                binding.tvEmptyState.visibility = View.VISIBLE
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}