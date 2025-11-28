// ChatSession.kt
package com.example.timnhatroapp.model

import java.io.Serializable

data class ChatSession(
    val sessionId: String = "",
    val tenantId: String = "",
    val landlordId: String = "",
    val propertyId: String = ""
) : Serializable
