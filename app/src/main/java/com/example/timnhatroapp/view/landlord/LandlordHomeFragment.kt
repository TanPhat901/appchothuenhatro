package com.example.timnhatroapp.view.landlord

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.example.timnhatroapp.R
import androidx.appcompat.app.AppCompatActivity
import com.example.timnhatroapp.view.ContractManagementActivity
import com.example.timnhatroapp.view.landlord.RoomActivity
import com.example.timnhatroapp.view.RoomManagementActivity

class  LandlordHomeFragment : Fragment() {

    private lateinit var txtUserName: TextView
    private lateinit var editTextSearch: EditText
    private lateinit var imgNotification: ImageView
    private lateinit var cardPostNew: CardView
    private lateinit var cardViewRooms: CardView
    private lateinit var cardRoomInventory: CardView
    private lateinit var cardContractManagement: CardView
    private lateinit var cardViewingSchedule: CardView
    private lateinit var cardthongke: CardView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_landlord_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize Views
        cardthongke = view.findViewById(R.id.cardthongke)
        txtUserName = view.findViewById(R.id.txtUserName)
        editTextSearch = view.findViewById(R.id.editTextSearch)
        imgNotification = view.findViewById(R.id.imgNotification)
        cardPostNew = view.findViewById(R.id.cardPostNew)
        cardRoomInventory = view.findViewById(R.id.cardRoomInventory)
        cardContractManagement = view.findViewById(R.id.cardContractManagement)
        cardViewingSchedule = view.findViewById(R.id.cardViewingSchedule)

        // Set username (you can modify this logic as needed)
        val sharedPref = activity?.getSharedPreferences("UserPrefs", AppCompatActivity.MODE_PRIVATE)
        val userName = sharedPref?.getString("username", "Người dùng")
        txtUserName.text = userName

        // Search functionality
        editTextSearch.setOnEditorActionListener { v, actionId, event ->
            val query = editTextSearch.text.toString()
            searchRooms(query)
            true
        }
        cardthongke.setOnClickListener {
            startActivity(Intent(activity, OwnerStatsActivity::class.java))
        }
        // Handle notification icon click
        imgNotification.setOnClickListener {
            showNotifications()
        }

        // Handle card clicks
        cardPostNew.setOnClickListener {
            startActivity(Intent(activity, CreatePostActivity::class.java))
        }

        cardRoomInventory.setOnClickListener {
            startActivity(Intent(activity, RoomActivity::class.java))
        }

        cardContractManagement.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ContractLandlord())
                .addToBackStack(null)
                .commit()
        }

        cardViewingSchedule.setOnClickListener {
            startActivity(Intent(activity, ViewingScheduleManagementActivity::class.java))
        }
    }

    // Example function to handle search action
    private fun searchRooms(query: String) {
        // Implement search logic here
    }

    // Example function to show notifications
    private fun showNotifications() {
        // Implement notification display logic
    }
}
