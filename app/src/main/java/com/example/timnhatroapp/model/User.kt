package com.example.timnhatroapp.model

data class User(
    val uid: String = "",
    val username: String = "",
    val email: String = "",
    val accountType: String = "Người thuê",// hoặc "Chủ trọ",
    val isLocked: Boolean = false
)
