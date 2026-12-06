package com.example.studiobook.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "USER" // "USER" atau "ADMIN"
)

data class Studio(
    val id: String = "",
    val name: String = "",
    val capacity: Int = 4,
    val pricePerHour: Int = 0,
    val facilities: String = "",
    val isAvailable: Boolean = true
)

data class Equipment(
    val id: String = "",
    val name: String = "",
    val category: String = "Umum",
    val pricePerSession: Int = 0,
    val stock: Int = 1,
    val isAvailable: Boolean = true
)

data class Band(
    val id: String = "",
    val userId: String = "",
    val bandName: String = "",
    val genre: String = "",
    val memberCount: Int = 4,
    val contactPhone: String = ""
)

data class Booking(
    val id: String = "",
    val userId: String = "",
    val bandId: String? = null,
    val bandName: String = "",
    val bookerName: String = "",
    val studioId: String = "",
    val studioName: String = "",
    val equipmentId: String? = null,
    val equipmentName: String? = null,
    val date: String = "",
    val timeSlot: String = "",
    val durationHours: Int = 2,
    val totalPrice: Int = 0,
    val transferConfirmed: Boolean = true,
    val status: String = "Pending" // Hanya "Pending" atau "Confirmed" (non-refundable)
)

data class LocalReceipt(
    val receiptId: String = "",
    val bookingId: String = "",
    val bandName: String = "",
    val studioName: String = "",
    val bookingDate: String = "",
    val timeSlot: String = "",
    val totalPrice: Int = 0,
    val note: String = "",
    val imageLocalPath: String? = null,
    val savedAt: String = ""
)

data class AuthSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val user: User = User()
)