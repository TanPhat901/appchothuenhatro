package com.example.timnhatroapp.model
import java.io.Serializable
data class Room(
    var id: String = "",
    var title: String = "",
    var roomNumber: String = "",
    var address: String = "",
    var area: Int = 0,
    var floor: Int = 0,
    var capacity: Int = 0,
    var roomType: String = "",
    var amenities: List<String> = emptyList(),
    var price: Int = 0,
    var deposit: Int = 0,
    var discountPrice: Int = 0,
    var images: List<String> = listOf(),
    var createdAt: Long = System.currentTimeMillis(),
    var available: Boolean = true,
    var ownerId: String = "",
): Serializable

