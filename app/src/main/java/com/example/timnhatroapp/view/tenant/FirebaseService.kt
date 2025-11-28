package com.example.timnhatroapp.view.tenant


import com.example.timnhatroapp.model.ContractOnl
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseService {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getContractByTenantEmail(email: String): ContractOnl? {
        return try {
            val querySnapshot = db.collection("contracts")
                .whereEqualTo("tenantEmail", email)
                .get()
                .await()

            if (querySnapshot.isEmpty) null
            else querySnapshot.documents.first().toObject(ContractOnl::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateContractStatus(contractId: String, status: String): Boolean {
        return try {
            db.collection("contracts").document(contractId)
                .update("contractStatus", status)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
}