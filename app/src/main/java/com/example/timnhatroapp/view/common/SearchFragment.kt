package com.example.timnhatroapp.view.common

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.timnhatroapp.adapter.RoomAdapterTantent
import com.example.timnhatroapp.databinding.FragmentSearchBinding
import com.example.timnhatroapp.model.Room
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.Normalizer

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: RoomAdapterTantent
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchButton()
        loadInitialRooms()
    }

    private fun setupRecyclerView() {
        adapter = RoomAdapterTantent(requireContext()) { room ->
            showRoomDetails(room)
        }
        binding.recyclerViewRooms.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@SearchFragment.adapter
        }
    }

    private fun setupSearchButton() {
        binding.btnSearch.setOnClickListener {
            hideKeyboard()
            binding.progressBar.visibility = View.VISIBLE
            searchRoomsByName(binding.etKeyword.text.toString().trim())
        }
    }

    private fun searchRoomsByName(keyword: String) {
        if (keyword.isEmpty()) {
            loadInitialRooms()
            return
        }

        // Tìm kiếm không dấu và không phân biệt hoa thường
        val normalizedKeyword = Normalizer.normalize(keyword, Normalizer.Form.NFD)
            .replace("\\p{M}".toRegex(), "")
            .lowercase()

        db.collection("rooms").get()
            .addOnSuccessListener { documents ->
                binding.progressBar.visibility = View.GONE

                val filteredRooms = documents.mapNotNull { doc ->
                    doc.toObject(Room::class.java).apply { id = doc.id }
                }.filter { room ->
                    val normalizedTitle = Normalizer.normalize(room.title, Normalizer.Form.NFD)
                        .replace("\\p{M}".toRegex(), "")
                        .lowercase()
                    normalizedTitle.contains(normalizedKeyword)
                }

                if (filteredRooms.isNotEmpty()) {
                    adapter.updateList(filteredRooms)
                    showEmptyState(false)
                    Toast.makeText(requireContext(), "Tìm thấy ${filteredRooms.size} phòng", Toast.LENGTH_SHORT).show()
                } else {
                    showEmptyState(true)
                    Toast.makeText(requireContext(), "Không tìm thấy phòng nào phù hợp", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Lỗi tìm kiếm: ${exception.message}", Toast.LENGTH_SHORT).show()
                showEmptyState(true)
            }
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun showEmptyState(show: Boolean) {
        binding.emptyStateView.visibility = if (show) View.VISIBLE else View.GONE
        binding.recyclerViewRooms.visibility = if (show) View.GONE else View.VISIBLE
    }

    private fun loadInitialRooms() {
        binding.progressBar.visibility = View.VISIBLE
        db.collection("rooms")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { documents ->
                binding.progressBar.visibility = View.GONE
                val rooms = documents.map { doc ->
                    doc.toObject(Room::class.java).apply { id = doc.id }
                }
                adapter.updateList(rooms)
                showEmptyState(rooms.isEmpty())
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                showEmptyState(true)
            }
    }

    private fun showRoomDetails(room: Room) {
        Toast.makeText(requireContext(), "Đã chọn: ${room.title}", Toast.LENGTH_SHORT).show()
        // Có thể mở màn hình chi tiết phòng ở đây
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}