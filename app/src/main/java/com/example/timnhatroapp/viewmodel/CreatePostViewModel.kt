package com.example.timnhatroapp.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.UploadCallback
import com.cloudinary.android.callback.ErrorInfo
import com.example.timnhatroapp.model.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class CreatePostViewModel : ViewModel() {

    private val _isPosting = MutableLiveData<Boolean>()
    val isPosting: LiveData<Boolean> get() = _isPosting

    private val _postResult = MutableLiveData<Boolean>()
    val postResult: LiveData<Boolean> get() = _postResult

    fun uploadImagesAndAddRoom(context: Context, imageUris: List<Uri>, room: Room) {
        _isPosting.value = true
        val uploadedUrls = mutableListOf<String>()
        var uploadedCount = 0

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"

        // Cập nhật ownerId trong room
        val updatedRoom = room.copy(ownerId = userId)

        imageUris.forEach { uri ->
            val publicId = "${userId}_room_${UUID.randomUUID()}"
            MediaManager.get().upload(uri)
                .option("public_id", publicId)
                .option("folder", "room_images/$userId") // Folder riêng của user
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String?) {}

                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}

                    override fun onSuccess(requestId: String?, resultData: Map<*, *>) {
                        val url = resultData["secure_url"] as? String
                        url?.let { uploadedUrls.add(it) }
                        uploadedCount++
                        if (uploadedCount == imageUris.size) {
                            addRoomToFirestore(updatedRoom.copy(images = uploadedUrls))
                        }
                    }

                    override fun onError(requestId: String?, error: ErrorInfo?) {
                        _isPosting.value = false
                        _postResult.value = false
                    }

                    override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
                })
                .dispatch(context)
        }
    }


    private fun addRoomToFirestore(room: Room) {
        val db = FirebaseFirestore.getInstance()
        db.collection("rooms")
            .add(room)
            .addOnSuccessListener { docRef ->  // ✅ docRef là DocumentReference
                // ✅ Cập nhật lại chính document đó để có trường id
                docRef.update("id", docRef.id)

                _isPosting.value = false
                _postResult.value = true
            }
            .addOnFailureListener {
                _isPosting.value = false
                _postResult.value = false
            }
    }

}
