package com.example.timnhatroapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.timnhatroapp.model.User
import com.google.firebase.firestore.FirebaseFirestore

class ProfileViewModel : ViewModel() {
    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user

    private val db = FirebaseFirestore.getInstance()

    fun loadUser(uid: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                doc.toObject(User::class.java)?.let { _user.value = it }
            }
    }
}
