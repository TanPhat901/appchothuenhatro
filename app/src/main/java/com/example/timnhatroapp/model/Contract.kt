package com.example.timnhatroapp.model

data class Contract(
    var id: String = "",
    var tenantName: String = "",
    var tenantEmail: String = "",
    var roomCode: String = "",

    var startDate: String = "",
    var endDate: String = "",
    var fileName: String = "",
    var pdfBase64: String = "",

    var  status: String= ""
)
