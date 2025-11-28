package com.example.timnhatroapp.viewmodel


import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.timnhatroapp.model.Contract
import com.google.firebase.database.*

class TenantContractViewModel : ViewModel() {

    private val _contracts = MutableLiveData<List<Contract>>()
    val contracts: LiveData<List<Contract>> get() = _contracts

    private val databaseReference: DatabaseReference =
        FirebaseDatabase.getInstance().getReference("Contracts")

    fun fetchContracts(tenantEmail: String) {
        databaseReference.orderByChild("tenantEmail").equalTo(tenantEmail)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val contractList = mutableListOf<Contract>()
                    snapshot.children.forEach { child ->
                        val contract = child.getValue(Contract::class.java)
                        contract?.let { contractList.add(it) }
                    }
                    _contracts.value = contractList
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("TenantContractVM", "Failed to fetch contracts: ${error.message}")
                }
            })
    }
}
