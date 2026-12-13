package com.example.studiobook.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studiobook.data.local.LocalFileManager
import com.example.studiobook.data.model.Band
import com.example.studiobook.data.model.Booking
import com.example.studiobook.data.model.Equipment
import com.example.studiobook.data.model.LocalReceipt
import com.example.studiobook.data.model.Studio
import com.example.studiobook.data.repository.StudioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudioViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: StudioRepository = StudioRepository.getInstance()
    private val localFileManager: LocalFileManager = LocalFileManager(application.applicationContext)

    val studios: StateFlow<List<Studio>> = repository.studios
    val equipments: StateFlow<List<Equipment>> = repository.equipments
    val bookings: StateFlow<List<Booking>> = repository.bookings
    val bands: StateFlow<List<Band>> = repository.bands
    val currentUser = repository.demoUser

    // Search queries untuk 5 fitur CRUDS
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _equipmentSearchQuery = MutableStateFlow("")
    val equipmentSearchQuery: StateFlow<String> = _equipmentSearchQuery.asStateFlow()

    private val _bookingSearchQuery = MutableStateFlow("")
    val bookingSearchQuery: StateFlow<String> = _bookingSearchQuery.asStateFlow()

    private val _bandSearchQuery = MutableStateFlow("")
    val bandSearchQuery: StateFlow<String> = _bandSearchQuery.asStateFlow()

    private val _receiptSearchQuery = MutableStateFlow("")
    val receiptSearchQuery: StateFlow<String> = _receiptSearchQuery.asStateFlow()

    // StateFile Lokal (CRUDS 5 - Non-Room)
    private val _receipts = MutableStateFlow<List<LocalReceipt>>(emptyList())
    val receipts: StateFlow<List<LocalReceipt>> = _receipts.asStateFlow()

    private val _hasSeenWelcome = MutableStateFlow(false)
    val hasSeenWelcome: StateFlow<Boolean> = _hasSeenWelcome.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userName = MutableStateFlow(repository.demoUser.name)
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow(repository.demoUser.email)
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val adminCredentials = mapOf(
        "admin@studiobook.id" to "admindeo2026",
        "admin.studiobook@gmail.com" to "admindeo2026"
    )

    // Akun user lokal sementara sebelum backend API tersambung
    private val registeredUsers = mutableMapOf(
        repository.demoUser.email.lowercase() to Pair(repository.demoUser.name, "user123")
    )

    init {
        refreshAndPurgeExpiredBookings()
        reloadReceipts()
    }

    fun continueFromWelcome() {
        _hasSeenWelcome.value = true
    }

    fun backToWelcome() {
        _hasSeenWelcome.value = false
    }

    fun register(name: String, email: String, password: String): Result<Unit> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.isBlank() || cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama, email, dan password wajib diisi!"))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Format email tidak valid!"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password minimal 6 karakter!"))
        }
        if (adminCredentials.containsKey(cleanEmail) || registeredUsers.containsKey(cleanEmail)) {
            return Result.failure(IllegalStateException("Email sudah terdaftar! Silakan login."))
        }

        registeredUsers[cleanEmail] = Pair(cleanName, password)
        _userName.value = cleanName
        _userEmail.value = email.trim()
        _isAdmin.value = false
        _isLoggedIn.value = true
        refreshAndPurgeExpiredBookings()
        return Result.success(Unit)
    }

    fun login(email: String, password: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email dan password wajib diisi!"))
        }

        val expectedAdminPassword = adminCredentials[cleanEmail]
        if (expectedAdminPassword != null) {
            if (password != expectedAdminPassword) {
                return Result.failure(IllegalArgumentException("Password akun admin salah!"))
            }
            _userName.value = "Admin StudioBook"
            _userEmail.value = email.trim()
            _isAdmin.value = true
            _isLoggedIn.value = true
            refreshAndPurgeExpiredBookings()
            return Result.success(Unit)
        }

        val existingUser = registeredUsers[cleanEmail]
        if (existingUser != null && existingUser.second != password) {
            return Result.failure(IllegalArgumentException("Password akun salah!"))
        }

        _userName.value = existingUser?.first ?: email.substringBefore("@").ifBlank { repository.demoUser.name }
        _userEmail.value = email.trim()
        _isAdmin.value = false
        _isLoggedIn.value = true
        refreshAndPurgeExpiredBookings()
        return Result.success(Unit)
    }

    fun logout() {
        _isLoggedIn.value = false
        _isAdmin.value = false
    }

    // --- Search handlers ---
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onEquipmentSearchQueryChange(query: String) {
        _equipmentSearchQuery.value = query
    }

    fun onBookingSearchQueryChange(query: String) {
        _bookingSearchQuery.value = query
    }

    fun onBandSearchQueryChange(query: String) {
        _bandSearchQuery.value = query
    }

    fun onReceiptSearchQueryChange(query: String) {
        _receiptSearchQuery.value = query
    }

    fun refreshAndPurgeExpiredBookings() {
        repository.purgeExpiredBookings()
    }

    // --- CRUDS 1: STUDIOS ---
    fun addStudio(name: String, capacity: Int, pricePerHour: Int, facilities: String): Result<Studio> {
        return repository.addStudio(name, capacity, pricePerHour, facilities)
    }

    fun updateStudio(
        studioId: String,
        name: String,
        capacity: Int,
        pricePerHour: Int,
        facilities: String,
        isAvailable: Boolean
    ): Result<Studio> {
        return repository.updateStudio(studioId, name, capacity, pricePerHour, facilities, isAvailable)
    }

    fun toggleStudioAvailability(studioId: String) {
        repository.toggleStudioAvailability(studioId)
    }

    fun deleteStudio(studioId: String) {
        repository.deleteStudio(studioId)
    }

    // --- CRUDS 2: EQUIPMENT ---
    fun addEquipment(
        name: String,
        category: String,
        pricePerSession: Int,
        stock: Int
    ): Result<Equipment> {
        return repository.addEquipment(name, category, pricePerSession, stock)
    }

    fun updateEquipment(
        equipmentId: String,
        name: String,
        category: String,
        pricePerSession: Int,
        stock: Int
    ): Result<Equipment> {
        return repository.updateEquipment(equipmentId, name, category, pricePerSession, stock)
    }

    fun deleteEquipment(equipmentId: String) {
        repository.deleteEquipment(equipmentId)
    }

    // --- CRUDS 3: BOOKINGS ---
    fun createBooking(
        studio: Studio,
        equipment: Equipment?,
        bandName: String,
        bookerName: String,
        date: String,
        timeSlot: String,
        durationHours: Int = 2,
        bandId: String? = null
    ): Result<Booking> {
        return repository.createBooking(
            studio = studio,
            equipment = equipment,
            bandName = bandName,
            bookerName = bookerName,
            date = date,
            timeSlot = timeSlot,
            durationHours = durationHours,
            userEmail = _userEmail.value,
            bandId = bandId
        )
    }

    fun confirmBooking(bookingId: String) {
        repository.confirmBooking(bookingId)
    }

    fun deleteBooking(bookingId: String) {
        repository.deleteBooking(bookingId)
    }

    // --- CRUDS 4: BAND PROFILES ---
    fun addBand(
        bandName: String,
        genre: String,
        memberCount: Int,
        contactPhone: String
    ): Result<Band> {
        return repository.addBand(
            bandName = bandName,
            genre = genre,
            memberCount = memberCount,
            contactPhone = contactPhone,
            userId = _userEmail.value
        )
    }

    fun updateBand(
        bandId: String,
        bandName: String,
        genre: String,
        memberCount: Int,
        contactPhone: String
    ): Result<Band> {
        return repository.updateBand(bandId, bandName, genre, memberCount, contactPhone)
    }

    fun deleteBand(bandId: String) {
        repository.deleteBand(bandId)
    }

    // --- CRUDS 5: LOCAL RECEIPTS (FILE STORAGE NON-ROOM) ---
    fun reloadReceipts(onError: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            localFileManager.readAllReceipts()
                .onSuccess { list -> _receipts.value = list }
                .onFailure { err -> onError?.invoke(err.message ?: "Gagal membaca arsip lokal") }
        }
    }

    fun saveBookingAsReceipt(
        booking: Booking,
        note: String = "Struk booking StudioBook (${booking.status})",
        imageUri: Uri? = null,
        onResult: (Result<LocalReceipt>) -> Unit
    ) {
        viewModelScope.launch {
            val copiedPath = if (imageUri != null) {
                val copyRes = localFileManager.copyImageToLocal(imageUri)
                if (copyRes.isFailure) {
                    onResult(Result.failure(copyRes.exceptionOrNull() ?: IllegalStateException("Gagal menyalin gambar")))
                    return@launch
                }
                copyRes.getOrNull()
            } else {
                null
            }

            val receipt = LocalReceipt(
                bookingId = booking.id,
                bandName = booking.bandName,
                studioName = booking.studioName,
                bookingDate = booking.date,
                timeSlot = booking.timeSlot,
                totalPrice = booking.totalPrice,
                note = note.trim(),
                imageLocalPath = copiedPath
            )
            val saveRes = localFileManager.saveReceipt(receipt)
            if (saveRes.isSuccess) {
                reloadReceipts()
            }
            onResult(saveRes)
        }
    }

    fun createManualReceipt(
        bandName: String,
        studioName: String,
        bookingDate: String,
        timeSlot: String,
        totalPrice: Int,
        note: String,
        imageUri: Uri?,
        onResult: (Result<LocalReceipt>) -> Unit
    ) {
        if (bandName.isBlank() || studioName.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Nama band dan studio wajib diisi!")))
            return
        }
        viewModelScope.launch {
            val copiedPath = if (imageUri != null) {
                val copyRes = localFileManager.copyImageToLocal(imageUri)
                if (copyRes.isFailure) {
                    onResult(Result.failure(copyRes.exceptionOrNull() ?: IllegalStateException("Gagal menyalin gambar")))
                    return@launch
                }
                copyRes.getOrNull()
            } else {
                null
            }

            val receipt = LocalReceipt(
                bandName = bandName.trim(),
                studioName = studioName.trim(),
                bookingDate = bookingDate.trim(),
                timeSlot = timeSlot.trim().ifBlank { "19:00 - 21:00" },
                totalPrice = totalPrice.coerceAtLeast(0),
                note = note.trim(),
                imageLocalPath = copiedPath
            )
            val saveRes = localFileManager.saveReceipt(receipt)
            if (saveRes.isSuccess) {
                reloadReceipts()
            }
            onResult(saveRes)
        }
    }

    fun updateReceiptNote(
        receiptId: String,
        newNote: String,
        onResult: (Result<List<LocalReceipt>>) -> Unit
    ) {
        viewModelScope.launch {
            val res = localFileManager.updateReceiptNote(receiptId, newNote)
            res.onSuccess { updated -> _receipts.value = updated }
            onResult(res)
        }
    }

    fun deleteReceipt(
        receiptId: String,
        onResult: (Result<List<LocalReceipt>>) -> Unit
    ) {
        viewModelScope.launch {
            val res = localFileManager.deleteReceipt(receiptId)
            res.onSuccess { updated -> _receipts.value = updated }
            onResult(res)
        }
    }
}
