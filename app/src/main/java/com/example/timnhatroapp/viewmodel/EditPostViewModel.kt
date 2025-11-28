package com.example.timnhatroapp.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.timnhatroapp.model.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class EditPostViewModel : ViewModel() {

    private val _isEditing = MutableLiveData<Boolean>()
    val isEditing: LiveData<Boolean> get() = _isEditing

    private val _editResult = MutableLiveData<Boolean>()
    val editResult: LiveData<Boolean> get() = _editResult

    fun uploadImagesAndEditRoom(context: Context, imageUris: List<Uri>, roomId: String, updatedRoom: Room) {
        _isEditing.value = true
        val uploadedUrls = mutableListOf<String>()
        var uploadedCount = 0
        val totalCount = imageUris.size

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"

        imageUris.forEach { uri ->
            val publicId = "${userId}_room_${UUID.randomUUID()}"
            MediaManager.get().upload(uri)
                .option("public_id", publicId)
                .option("folder", "room_images/$userId")
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String?) {}

                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}

                    override fun onSuccess(requestId: String?, resultData: Map<*, *>) {
                        val url = resultData["secure_url"] as? String
                        if (url != null) {
                            uploadedUrls.add(url)
                        }
                        uploadedCount++
                        if (uploadedCount == totalCount) {
                            val roomWithUpdatedImages = updatedRoom.copy(images = uploadedUrls)
                            updateRoomInFirestore(roomId, roomWithUpdatedImages)
                        }
                    }

                    override fun onError(requestId: String?, error: ErrorInfo?) {
                        _isEditing.value = false
                        _editResult.value = false
                    }

                    override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
                })
                .dispatch(context)
        }
    }
    fun editRoomWithoutUploadingImages(roomId: String, room: Room) {
        _isEditing.value = true
        room.id = roomId
        FirebaseFirestore.getInstance().collection("rooms")
            .document(roomId)
            .set(room)
            .addOnSuccessListener {
                _isEditing.value = false
                _editResult.value = true
            }
            .addOnFailureListener {
                _isEditing.value = false
                _editResult.value = false
            }
    }


    private fun updateRoomInFirestore(roomId: String, room: Room) {
        room.id = roomId  // ✅ Gán lại ID trước khi cập nhật
        FirebaseFirestore.getInstance().collection("rooms")
            .document(roomId)
            .set(room)
            .addOnSuccessListener {
                _isEditing.value = false
                _editResult.value = true
            }
            .addOnFailureListener {
                _isEditing.value = false
                _editResult.value = false
            }
    }

}
