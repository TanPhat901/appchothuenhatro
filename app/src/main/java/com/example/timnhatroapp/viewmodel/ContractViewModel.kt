package com.example.timnhatroapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.timnhatroapp.model.Contract
import com.example.timnhatroapp.model.ContractOnl
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class ContractViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val _contracts = MutableLiveData<List<ContractOnl>>()
    val contracts: LiveData<List<ContractOnl>> get() = _contracts

    fun fetchContracts() {
        db.collection("contracts").get().addOnSuccessListener { result ->
            val list = result.documents.mapNotNull { doc ->
                doc.toObject(ContractOnl::class.java)?.copy(id = doc.id)
            }
            _contracts.value = list
        }
    }

    fun deleteContract(id: String, onSuccess: () -> Unit) {
        db.collection("contracts").document(id).delete().addOnSuccessListener {
            onSuccess()
            fetchContracts()
        }
    }

    fun addContract(contract: Contract, onSuccess: () -> Unit) {
        db.collection("contracts")
            .add(contract.copy(id = UUID.randomUUID().toString()))
            .addOnSuccessListener { onSuccess(); fetchContracts() }
    }
}
