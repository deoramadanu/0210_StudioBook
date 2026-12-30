package com.example.studiobook.data.repository

import com.example.studiobook.data.local.TokenManager
import com.example.studiobook.data.model.Band
import com.example.studiobook.data.model.Booking
import com.example.studiobook.data.model.Equipment
import com.example.studiobook.data.model.Studio
import com.example.studiobook.data.model.User
import com.example.studiobook.data.remote.ApiService
import com.example.studiobook.data.remote.LoginRequest
import com.example.studiobook.data.remote.LogoutRequest
import com.example.studiobook.data.remote.RegisterRequest
import com.example.studiobook.data.remote.UpdateStatusRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StudioRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    private val _studios = MutableStateFlow<List<Studio>>(emptyList())
    val studios: StateFlow<List<Studio>> = _studios.asStateFlow()

    private val _equipments = MutableStateFlow<List<Equipment>>(emptyList())
    val equipments: StateFlow<List<Equipment>> = _equipments.asStateFlow()

    private val _bands = MutableStateFlow<List<Band>>(emptyList())
    val bands: StateFlow<List<Band>> = _bands.asStateFlow()

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private fun extractErrorMessage(response: Response<*>, fallback: String): String {
        return try {
            val raw = response.errorBody()?.string().orEmpty()
            if (raw.isNotBlank()) {
                val json = JSONObject(raw)
                val msg = json.optString("message", "").trim()
                if (msg.isNotEmpty()) msg else fallback
            } else {
                fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }

    private fun friendlyException(e: Throwable, fallback: String): Exception {
        return when (e) {
            is IOException -> IOException(
                "Tidak dapat terhubung ke server API. Pastikan XAMPP MySQL & 'npm start' aktif."
            )
            else -> IllegalStateException(e.message ?: fallback)
        }
    }

    private fun normalizeValidDate(rawDate: String): String? {
        val trimmed = rawDate.trim()
        if (!trimmed.matches(Regex("""\d{4}-\d{2}-\d{2}"""))) return null
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            val parsed = sdf.parse(trimmed) ?: return null
            sdf.format(parsed)
        } catch (_: Exception) {
            null
        }
    }

    // --- AUTH & SESSION (JWT + Preferences DataStore) ---
    suspend fun register(name: String, email: String, password: String): Result<User> =
        withContext(Dispatchers.IO) {
            val cleanName = name.trim()
            val cleanEmail = email.trim().lowercase()
            if (cleanName.isBlank() || cleanEmail.isBlank() || password.isBlank()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Nama, email, dan password wajib diisi!")
                )
            }
            if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                return@withContext Result.failure(
                    IllegalArgumentException("Format email tidak valid!")
                )
            }
            if (password.length < 6) {
                return@withContext Result.failure(
                    IllegalArgumentException("Password minimal 6 karakter!")
                )
            }

            try {
                val res = apiService.register(RegisterRequest(cleanName, cleanEmail, password))
                val session = res.body()
                if (res.isSuccessful && session != null) {
                    tokenManager.saveSession(
                        accessToken = session.accessToken,
                        refreshToken = session.refreshToken,
                        name = session.user.name,
                        email = session.user.email,
                        role = session.user.role,
                        userId = session.user.id
                    )
                    refreshAllData()
                    Result.success(session.user)
                } else {
                    Result.failure(
                        IllegalStateException(extractErrorMessage(res, "Registrasi gagal."))
                    )
                }
            } catch (e: Exception) {
                Result.failure(friendlyException(e, "Gagal mendaftar akun."))
            }
        }

    suspend fun login(email: String, password: String): Result<User> =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim().lowercase()
            if (cleanEmail.isBlank() || password.isBlank()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Email dan password wajib diisi!")
                )
            }

            try {
                val res = apiService.login(LoginRequest(cleanEmail, password))
                val session = res.body()
                if (res.isSuccessful && session != null) {
                    tokenManager.saveSession(
                        accessToken = session.accessToken,
                        refreshToken = session.refreshToken,
                        name = session.user.name,
                        email = session.user.email,
                        role = session.user.role,
                        userId = session.user.id
                    )
                    refreshAllData()
                    Result.success(session.user)
                } else {
                    Result.failure(
                        IllegalStateException(extractErrorMessage(res, "Email atau password salah."))
                    )
                }
            } catch (e: Exception) {
                Result.failure(friendlyException(e, "Gagal login ke server."))
            }
        }

    suspend fun restoreSession(): Result<User?> = withContext(Dispatchers.IO) {
        val savedAccessToken = tokenManager.accessTokenFlow.firstOrNull()
        if (savedAccessToken.isNullOrBlank()) {
            return@withContext Result.success(null)
        }

        try {
            val res = apiService.getCurrentUser()
            val user = res.body()
            if (res.isSuccessful && user != null) {
                refreshAllData()
                Result.success(user)
            } else {
                tokenManager.clearSession()
                clearCachedLists()
                Result.success(null)
            }
        } catch (e: Exception) {
            // Jika server sedang mati saat app dibuka, kembalikan error tanpa crash
            Result.failure(friendlyException(e, "Gagal memulihkan sesi."))
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        val refreshToken = tokenManager.refreshTokenFlow.firstOrNull()
        if (!refreshToken.isNullOrBlank()) {
            try {
                apiService.logout(LogoutRequest(refreshToken))
            } catch (_: Exception) {
                // Tetap bersihkan sesi lokal walau server sedang tidak terjangkau
            }
        }
        tokenManager.clearSession()
        clearCachedLists()
    }

    fun clearCachedLists() {
        _studios.value = emptyList()
        _equipments.value = emptyList()
        _bookings.value = emptyList()
        _bands.value = emptyList()
    }

    // --- SYNC SEMUA DATA DARI MYSQL REST API ---
    suspend fun refreshAllData(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            var firstError: String? = null

            val studiosRes = apiService.getStudios()
            if (studiosRes.isSuccessful) {
                _studios.value = studiosRes.body().orEmpty()
            } else if (firstError == null) {
                firstError = extractErrorMessage(studiosRes, "Gagal memuat daftar studio.")
            }

            val eqRes = apiService.getEquipment()
            if (eqRes.isSuccessful) {
                _equipments.value = eqRes.body().orEmpty()
            } else if (firstError == null) {
                firstError = extractErrorMessage(eqRes, "Gagal memuat daftar alat musik.")
            }

            val bookingsRes = apiService.getBookings()
            if (bookingsRes.isSuccessful) {
                _bookings.value = bookingsRes.body().orEmpty()
            } else if (firstError == null) {
                firstError = extractErrorMessage(bookingsRes, "Gagal memuat jadwal booking.")
            }

            val bandsRes = apiService.getBands()
            if (bandsRes.isSuccessful) {
                _bands.value = bandsRes.body().orEmpty()
            } else if (firstError == null) {
                firstError = extractErrorMessage(bandsRes, "Gagal memuat profil band.")
            }

            if (firstError != null) {
                Result.failure(IllegalStateException(firstError))
            } else {
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal memuat data dari server."))
        }
    }

    suspend fun refreshBookings(): Result<List<Booking>> = withContext(Dispatchers.IO) {
        try {
            val res = apiService.getBookings()
            if (res.isSuccessful) {
                val list = res.body().orEmpty()
                _bookings.value = list
                Result.success(list)
            } else {
                Result.failure(
                    IllegalStateException(extractErrorMessage(res, "Gagal memuat jadwal booking."))
                )
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal memuat jadwal booking."))
        }
    }

    // --- CRUDS 1: STUDIOS ---
    suspend fun addStudio(
        name: String,
        capacity: Int,
        pricePerHour: Int,
        facilities: String
    ): Result<Studio> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nama studio wajib diisi!"))
        if (capacity <= 0) return@withContext Result.failure(IllegalArgumentException("Kapasitas minimal 1 orang!"))
        if (pricePerHour < 0) return@withContext Result.failure(IllegalArgumentException("Harga tidak boleh negatif!"))

        try {
            val payload = Studio(
                name = cleanName,
                capacity = capacity,
                pricePerHour = pricePerHour,
                facilities = facilities.trim().ifBlank { "Standar Studio Musik" },
                isAvailable = true
            )
            val res = apiService.createStudio(payload)
            val created = res.body()
            if (res.isSuccessful && created != null) {
                _studios.value = listOf(created) + _studios.value
                Result.success(created)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal menambahkan studio.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal menambahkan studio."))
        }
    }

    suspend fun updateStudio(
        studioId: String,
        name: String,
        capacity: Int,
        pricePerHour: Int,
        facilities: String,
        isAvailable: Boolean
    ): Result<Studio> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nama studio wajib diisi!"))
        if (capacity <= 0) return@withContext Result.failure(IllegalArgumentException("Kapasitas minimal 1 orang!"))
        if (pricePerHour < 0) return@withContext Result.failure(IllegalArgumentException("Harga tidak boleh negatif!"))

        try {
            val payload = Studio(
                id = studioId,
                name = cleanName,
                capacity = capacity,
                pricePerHour = pricePerHour,
                facilities = facilities.trim(),
                isAvailable = isAvailable
            )
            val res = apiService.updateStudio(studioId, payload)
            val updated = res.body()
            if (res.isSuccessful && updated != null) {
                _studios.value = _studios.value.map { if (it.id == studioId) updated else it }
                Result.success(updated)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal memperbarui studio.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal memperbarui studio."))
        }
    }

    suspend fun toggleStudioAvailability(studioId: String): Result<Studio> {
        val target = _studios.value.firstOrNull { it.id == studioId }
            ?: return Result.failure(IllegalStateException("Studio tidak ditemukan."))
        return updateStudio(
            studioId = target.id,
            name = target.name,
            capacity = target.capacity,
            pricePerHour = target.pricePerHour,
            facilities = target.facilities,
            isAvailable = !target.isAvailable
        )
    }

    suspend fun deleteStudio(studioId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val res = apiService.deleteStudio(studioId)
            if (res.isSuccessful) {
                _studios.value = _studios.value.filterNot { it.id == studioId }
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal menghapus studio.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal menghapus studio."))
        }
    }

    // --- CRUDS 2: EQUIPMENT ---
    suspend fun addEquipment(
        name: String,
        category: String = "Umum",
        pricePerSession: Int,
        stock: Int
    ): Result<Equipment> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nama alat musik wajib diisi!"))
        if (pricePerSession < 0) return@withContext Result.failure(IllegalArgumentException("Tarif alat tidak boleh negatif!"))
        if (stock < 0) return@withContext Result.failure(IllegalArgumentException("Stok alat tidak boleh negatif!"))

        try {
            val payload = Equipment(
                name = cleanName,
                category = category.trim().ifBlank { "Umum" },
                pricePerSession = pricePerSession,
                stock = stock,
                isAvailable = stock > 0
            )
            val res = apiService.createEquipment(payload)
            val created = res.body()
            if (res.isSuccessful && created != null) {
                _equipments.value = listOf(created) + _equipments.value
                Result.success(created)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal menambahkan alat musik.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal menambahkan alat musik."))
        }
    }

    suspend fun updateEquipment(
        equipmentId: String,
        name: String,
        category: String,
        pricePerSession: Int,
        stock: Int
    ): Result<Equipment> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nama alat musik wajib diisi!"))
        if (pricePerSession < 0) return@withContext Result.failure(IllegalArgumentException("Tarif alat tidak boleh negatif!"))
        if (stock < 0) return@withContext Result.failure(IllegalArgumentException("Stok alat tidak boleh negatif!"))

        try {
            val payload = Equipment(
                id = equipmentId,
                name = cleanName,
                category = category.trim().ifBlank { "Umum" },
                pricePerSession = pricePerSession,
                stock = stock,
                isAvailable = stock > 0
            )
            val res = apiService.updateEquipment(equipmentId, payload)
            val updated = res.body()
            if (res.isSuccessful && updated != null) {
                _equipments.value = _equipments.value.map { if (it.id == equipmentId) updated else it }
                Result.success(updated)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal memperbarui alat musik.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal memperbarui alat musik."))
        }
    }

    suspend fun deleteEquipment(equipmentId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val res = apiService.deleteEquipment(equipmentId)
            if (res.isSuccessful) {
                _equipments.value = _equipments.value.filterNot { it.id == equipmentId }
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal menghapus alat musik.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal menghapus alat musik."))
        }
    }

    private fun isSlotInPast(validDate: String, timeSlot: String): Boolean {
        val dateParts = validDate.split("-")
        if (dateParts.size != 3) return false
        val year = dateParts[0].toIntOrNull() ?: return false
        val month = dateParts[1].toIntOrNull() ?: return false
        val day = dateParts[2].toIntOrNull() ?: return false

        val startTimeRaw = timeSlot.substringBefore("-").trim()
        val timeParts = startTimeRaw.split(":")
        if (timeParts.size != 2) return false
        val hour = timeParts[0].toIntOrNull() ?: return false
        val minute = timeParts[1].toIntOrNull() ?: return false

        val slotCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return System.currentTimeMillis() > slotCal.timeInMillis
    }

    // --- CRUDS 3: BOOKINGS (Anti-Bentrok Server, Non-Refundable, ACC & Auto-Purge) ---
    suspend fun createBooking(
        studio: Studio,
        equipment: Equipment?,
        bandName: String,
        bookerName: String,
        date: String,
        timeSlot: String,
        durationHours: Int = 2,
        bandId: String? = null
    ): Result<Booking> = withContext(Dispatchers.IO) {
        val cleanBand = bandName.trim()
        val cleanBooker = bookerName.trim()
        val cleanSlot = timeSlot.trim()

        if (cleanBand.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nama band wajib diisi!"))
        if (cleanBooker.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nama pemesan wajib diisi!"))
        if (cleanSlot.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Jam / slot waktu wajib dipilih!"))
        val normalizedDate = normalizeValidDate(date)
            ?: return@withContext Result.failure(
                IllegalArgumentException("Format tanggal harus YYYY-MM-DD (contoh: 2026-12-31)!")
            )
        if (isSlotInPast(normalizedDate, cleanSlot)) {
            return@withContext Result.failure(
                IllegalArgumentException("Tanggal atau jam slot sudah lewat! Pilih jadwal yang akan datang.")
            )
        }

        try {
            val payload = Booking(
                bandId = bandId,
                bandName = cleanBand,
                bookerName = cleanBooker,
                studioId = studio.id,
                studioName = studio.name,
                equipmentId = equipment?.id,
                equipmentName = equipment?.name,
                date = normalizedDate,
                timeSlot = cleanSlot,
                durationHours = durationHours,
                transferConfirmed = true,
                status = "Pending"
            )
            val res = apiService.createBooking(payload)
            val created = res.body()
            if (res.isSuccessful && created != null) {
                _bookings.value = listOf(created) + _bookings.value
                Result.success(created)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Booking gagal!")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal membuat booking."))
        }
    }

    suspend fun confirmBooking(bookingId: String): Result<Booking> = withContext(Dispatchers.IO) {
        try {
            val res = apiService.updateBookingStatus(bookingId, UpdateStatusRequest("Confirmed"))
            val updated = res.body()
            if (res.isSuccessful && updated != null) {
                _bookings.value = _bookings.value.map { if (it.id == bookingId) updated else it }
                Result.success(updated)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal ACC transfer.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal ACC transfer."))
        }
    }

    suspend fun deleteBooking(bookingId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val res = apiService.deleteBooking(bookingId)
            if (res.isSuccessful) {
                _bookings.value = _bookings.value.filterNot { it.id == bookingId }
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal menghapus jadwal.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal menghapus jadwal."))
        }
    }

    // --- CRUDS 4: BAND PROFILES ---
    suspend fun addBand(
        bandName: String,
        genre: String,
        memberCount: Int,
        contactPhone: String
    ): Result<Band> = withContext(Dispatchers.IO) {
        val cleanName = bandName.trim()
        val cleanGenre = genre.trim()
        if (cleanName.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nama band wajib diisi!"))
        if (cleanGenre.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Genre band wajib diisi!"))
        if (memberCount < 1) return@withContext Result.failure(IllegalArgumentException("Jumlah personel minimal 1 orang!"))

        try {
            val payload = Band(
                bandName = cleanName,
                genre = cleanGenre,
                memberCount = memberCount,
                contactPhone = contactPhone.trim()
            )
            val res = apiService.createBand(payload)
            val created = res.body()
            if (res.isSuccessful && created != null) {
                _bands.value = listOf(created) + _bands.value
                Result.success(created)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal menambahkan profil band.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal menambahkan profil band."))
        }
    }

    suspend fun updateBand(
        bandId: String,
        bandName: String,
        genre: String,
        memberCount: Int,
        contactPhone: String
    ): Result<Band> = withContext(Dispatchers.IO) {
        val cleanName = bandName.trim()
        val cleanGenre = genre.trim()
        if (cleanName.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nama band wajib diisi!"))
        if (cleanGenre.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Genre band wajib diisi!"))
        if (memberCount < 1) return@withContext Result.failure(IllegalArgumentException("Jumlah personel minimal 1 orang!"))

        try {
            val payload = Band(
                id = bandId,
                bandName = cleanName,
                genre = cleanGenre,
                memberCount = memberCount,
                contactPhone = contactPhone.trim()
            )
            val res = apiService.updateBand(bandId, payload)
            val updated = res.body()
            if (res.isSuccessful && updated != null) {
                _bands.value = _bands.value.map { if (it.id == bandId) updated else it }
                Result.success(updated)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal memperbarui profil band.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal memperbarui profil band."))
        }
    }

    suspend fun deleteBand(bandId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val res = apiService.deleteBand(bandId)
            if (res.isSuccessful) {
                _bands.value = _bands.value.filterNot { it.id == bandId }
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(extractErrorMessage(res, "Gagal menghapus profil band.")))
            }
        } catch (e: Exception) {
            Result.failure(friendlyException(e, "Gagal menghapus profil band."))
        }
    }
}
