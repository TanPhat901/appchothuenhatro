package com.example.timnhatroapp.viewmodel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.timnhatroapp.model.User

class LoginViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val _loginResult = MutableLiveData<Result<User>>()
    val loginResult: LiveData<Result<User>> = _loginResult

    fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: return@addOnSuccessListener
                db.collection("users")  // Firestore collection name là "users"
                    .document(uid)
                    .get()
                    .addOnSuccessListener { document ->
                        if (document != null && document.exists()) {
                            val user = User(
                                uid = uid,
                                email = document.getString("email") ?: "",
                                username = document.getString("username") ?: "",
                                accountType = document.getString("accountType") ?: ""
                            )
                            _loginResult.value = Result.success(user)
                        } else {
                            _loginResult.value = Result.failure(Exception("Không tìm thấy thông tin người dùng"))
                        }
                    }
                    .addOnFailureListener { e ->
                        _loginResult.value = Result.failure(e)
                    }
            }
            .addOnFailureListener { e ->
                _loginResult.value = Result.failure(e)
            }
    }
}
