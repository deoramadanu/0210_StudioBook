package com.example.studiobook.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studiobook.data.local.LocalFileManager
import com.example.studiobook.data.local.TokenManager
import com.example.studiobook.data.model.Band
import com.example.studiobook.data.model.Booking
import com.example.studiobook.data.model.Equipment
import com.example.studiobook.data.model.LocalReceipt
import com.example.studiobook.data.model.Studio
import com.example.studiobook.data.remote.RetrofitClient
import com.example.studiobook.data.repository.StudioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudioViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application.applicationContext)
    private val localFileManager = LocalFileManager(application.applicationContext)
    private val apiService = RetrofitClient.createApiService(tokenManager) {
        // Callback otomatis saat refresh token gagal/expired (HTTP 401)
        _isLoggedIn.value = false
        _isAdmin.value = false
        _hasSeenWelcome.value = true
    }
    private val repository = StudioRepository(apiService, tokenManager)

    val studios: StateFlow<List<Studio>> = repository.studios
    val equipments: StateFlow<List<Equipment>> = repository.equipments
    val bookings: StateFlow<List<Booking>> = repository.bookings
    val bands: StateFlow<List<Band>> = repository.bands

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

    // State File Lokal (CRUDS 5 - Non-Room)
    private val _receipts = MutableStateFlow<List<LocalReceipt>>(emptyList())
    val receipts: StateFlow<List<LocalReceipt>> = _receipts.asStateFlow()

    private val _hasSeenWelcome = MutableStateFlow(false)
    val hasSeenWelcome: StateFlow<Boolean> = _hasSeenWelcome.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow("alfilla@studiobook.id")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    init {
        reloadReceipts()
        restoreSavedSession()
    }

    private fun restoreSavedSession() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.restoreSession()
                .onSuccess { user ->
                    if (user != null) {
                        _userName.value = user.name
                        _userEmail.value = user.email
                        _isAdmin.value = user.role.equals("ADMIN", ignoreCase = true)
                        _hasSeenWelcome.value = true
                        _isLoggedIn.value = true
                    }
                }
            _isLoading.value = false
        }
    }

    fun continueFromWelcome() {
        _hasSeenWelcome.value = true
    }

    fun backToWelcome() {
        _hasSeenWelcome.value = false
    }

    // --- AUTH (Register & Login ke MySQL REST API + Simpan JWT di DataStore) ---
    fun register(
        name: String,
        email: String,
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.register(name, email, password)
            _isLoading.value = false
            res.onSuccess { user ->
                _userName.value = user.name
                _userEmail.value = user.email
                _isAdmin.value = user.role.equals("ADMIN", ignoreCase = true)
                _hasSeenWelcome.value = true
                _isLoggedIn.value = true
                onResult(Result.success(Unit))
            }.onFailure { err ->
                onResult(Result.failure(err))
            }
        }
    }

    fun login(
        email: String,
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.login(email, password)
            _isLoading.value = false
            res.onSuccess { user ->
                _userName.value = user.name
                _userEmail.value = user.email
                _isAdmin.value = user.role.equals("ADMIN", ignoreCase = true)
                _hasSeenWelcome.value = true
                _isLoggedIn.value = true
                onResult(Result.success(Unit))
            }.onFailure { err ->
                onResult(Result.failure(err))
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _isLoggedIn.value = false
            _isAdmin.value = false
            _userName.value = ""
        }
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
        if (!_isLoggedIn.value) return
        viewModelScope.launch {
            repository.refreshBookings()
        }
    }

    fun refreshAllData(onResult: ((Result<Unit>) -> Unit)? = null) {
        if (!_isLoggedIn.value) {
            onResult?.invoke(Result.failure(IllegalStateException("Sesi belum aktif.")))
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.refreshAllData()
            _isLoading.value = false
            onResult?.invoke(res)
        }
    }

    // --- CRUDS 1: STUDIOS ---
    fun addStudio(
        name: String,
        capacity: Int,
        pricePerHour: Int,
        facilities: String,
        onResult: (Result<Studio>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.addStudio(name, capacity, pricePerHour, facilities))
        }
    }

    fun updateStudio(
        studioId: String,
        name: String,
        capacity: Int,
        pricePerHour: Int,
        facilities: String,
        isAvailable: Boolean,
        onResult: (Result<Studio>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.updateStudio(studioId, name, capacity, pricePerHour, facilities, isAvailable))
        }
    }

    fun toggleStudioAvailability(
        studioId: String,
        onResult: ((Result<Studio>) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val res = repository.toggleStudioAvailability(studioId)
            onResult?.invoke(res)
        }
    }

    fun deleteStudio(
        studioId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.deleteStudio(studioId))
        }
    }

    // --- CRUDS 2: EQUIPMENT ---
    fun addEquipment(
        name: String,
        category: String,
        pricePerSession: Int,
        stock: Int,
        onResult: (Result<Equipment>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.addEquipment(name, category, pricePerSession, stock))
        }
    }

    fun updateEquipment(
        equipmentId: String,
        name: String,
        category: String,
        pricePerSession: Int,
        stock: Int,
        onResult: (Result<Equipment>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.updateEquipment(equipmentId, name, category, pricePerSession, stock))
        }
    }

    fun deleteEquipment(
        equipmentId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.deleteEquipment(equipmentId))
        }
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
        bandId: String? = null,
        onResult: (Result<Booking>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.createBooking(
                studio = studio,
                equipment = equipment,
                bandName = bandName,
                bookerName = bookerName,
                date = date,
                timeSlot = timeSlot,
                durationHours = durationHours,
                bandId = bandId
            )
            onResult(res)
        }
    }

    fun confirmBooking(
        bookingId: String,
        onResult: (Result<Booking>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.confirmBooking(bookingId))
        }
    }

    fun deleteBooking(
        bookingId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.deleteBooking(bookingId))
        }
    }

    // --- CRUDS 4: BAND PROFILES ---
    fun addBand(
        bandName: String,
        genre: String,
        memberCount: Int,
        contactPhone: String,
        onResult: (Result<Band>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.addBand(bandName, genre, memberCount, contactPhone))
        }
    }

    fun updateBand(
        bandId: String,
        bandName: String,
        genre: String,
        memberCount: Int,
        contactPhone: String,
        onResult: (Result<Band>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.updateBand(bandId, bandName, genre, memberCount, contactPhone))
        }
    }

    fun deleteBand(
        bandId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.deleteBand(bandId))
        }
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
