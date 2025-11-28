package com.example.timnhatroapp.model

import java.util.Date

data class ViewingSchedule(
    var id: String = "",
    var tenantId: String = "",
    var tenantName: String = "",
    var tenantPhone: String = "",
    var landlordId: String = "",
    var roomId: String = "",
    var roomTitle: String = "",
    var scheduleTime: Date? = null,
    var status: String = "pending" // pending, confirmed, cancelled
)