package com.example.studiobook.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.studiobook.data.model.Band
import com.example.studiobook.data.model.Booking
import com.example.studiobook.data.model.Equipment
import com.example.studiobook.data.model.LocalReceipt
import com.example.studiobook.data.model.Studio
import com.example.studiobook.ui.component.EquipmentItemCard
import com.example.studiobook.ui.component.StatSummaryCard
import com.example.studiobook.ui.component.StatusBadge
import com.example.studiobook.ui.component.StudioItemCard
import com.example.studiobook.ui.component.formatRupiah
import com.example.studiobook.ui.navigation.Screen
import com.example.studiobook.ui.theme.StageNavy
import com.example.studiobook.ui.theme.StageNavyDark
import com.example.studiobook.ui.theme.StudioGoldBright
import com.example.studiobook.ui.viewmodel.StudioViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioSimulationScreen(
    viewModel: StudioViewModel
) {
    val studios by viewModel.studios.collectAsStateWithLifecycle()
    val equipments by viewModel.equipments.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val bands by viewModel.bands.collectAsStateWithLifecycle()
    val receipts by viewModel.receipts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val equipmentSearchQuery by viewModel.equipmentSearchQuery.collectAsStateWithLifecycle()
    val bookingSearchQuery by viewModel.bookingSearchQuery.collectAsStateWithLifecycle()
    val bandSearchQuery by viewModel.bandSearchQuery.collectAsStateWithLifecycle()
    val receiptSearchQuery by viewModel.receiptSearchQuery.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val userEmail by viewModel.userEmail.collectAsStateWithLifecycle()

    val rootNavController = rememberNavController()

    // Otomatis pindah ke Home saat login/sesi DataStore dipulihkan, atau kembali ke Login saat logout/401
    LaunchedEffect(isLoggedIn) {
        val currentDest = rootNavController.currentDestination?.route
        if (isLoggedIn && currentDest != Screen.Home.route) {
            rootNavController.navigate(Screen.Home.route) {
                popUpTo(rootNavController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        } else if (!isLoggedIn && currentDest == Screen.Home.route) {
            rootNavController.navigate(Screen.Login.route) {
                popUpTo(rootNavController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = rootNavController,
        startDestination = Screen.Welcome.route
    ) {
        composable(Screen.Welcome.route) {
            Surface(modifier = Modifier.fillMaxSize()) {
                WelcomeScreen(
                    onGetStarted = {
                        viewModel.continueFromWelcome()
                        rootNavController.navigate(Screen.Login.route)
                    }
                )
            }
        }

        composable(Screen.Login.route) {
            Surface(modifier = Modifier.fillMaxSize()) {
                LoginScreen(
                    initialEmail = userEmail,
                    isLoading = isLoading,
                    onBackToWelcome = {
                        viewModel.backToWelcome()
                        if (!rootNavController.popBackStack()) {
                            rootNavController.navigate(Screen.Welcome.route) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onGoToRegister = {
                        rootNavController.navigate(Screen.Register.route)
                    },
                    onLoginSubmit = { inputEmail, inputPass, onResult ->
                        viewModel.login(inputEmail, inputPass, onResult)
                    }
                )
            }
        }

        composable(Screen.Register.route) {
            Surface(modifier = Modifier.fillMaxSize()) {
                RegisterScreen(
                    isLoading = isLoading,
                    onBackToLogin = { rootNavController.popBackStack() },
                    onRegisterSubmit = { inputName, inputEmail, inputPass, onResult ->
                        viewModel.register(inputName, inputEmail, inputPass, onResult)
                    }
                )
            }
        }

        composable(Screen.Home.route) {
            MainAppShell(
                viewModel = viewModel,
                studios = studios,
                equipments = equipments,
                bookings = bookings,
                bands = bands,
                receipts = receipts,
                searchQuery = searchQuery,
                equipmentSearchQuery = equipmentSearchQuery,
                bookingSearchQuery = bookingSearchQuery,
                bandSearchQuery = bandSearchQuery,
                receiptSearchQuery = receiptSearchQuery,
                isAdmin = isAdmin,
                isLoading = isLoading,
                userName = userName,
                userEmail = userEmail,
                onLogout = {
                    viewModel.logout()
                    rootNavController.navigate(Screen.Login.route) {
                        popUpTo(rootNavController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainAppShell(
    viewModel: StudioViewModel,
    studios: List<Studio>,
    equipments: List<Equipment>,
    bookings: List<Booking>,
    bands: List<Band>,
    receipts: List<LocalReceipt>,
    searchQuery: String,
    equipmentSearchQuery: String,
    bookingSearchQuery: String,
    bandSearchQuery: String,
    receiptSearchQuery: String,
    isAdmin: Boolean,
    isLoading: Boolean,
    userName: String,
    userEmail: String,
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Screen.Home.route

    // Dialog states untuk CRUDS Studio, Equipment, dan Booking
    var studioToBook by remember { mutableStateOf<Studio?>(null) }
    var showAddStudioDialog by remember { mutableStateOf(false) }
    var studioToEdit by remember { mutableStateOf<Studio?>(null) }
    var studioToDelete by remember { mutableStateOf<Studio?>(null) }

    var showAddEquipmentDialog by remember { mutableStateOf(false) }
    var equipmentToEdit by remember { mutableStateOf<Equipment?>(null) }
    var equipmentToDelete by remember { mutableStateOf<Equipment?>(null) }

    var bookingToDelete by remember { mutableStateOf<Booking?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showSnack(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            viewModel.refreshAndPurgeExpiredBookings()
        }
    }

    val filteredStudios = remember(studios, searchQuery) {
        val clean = searchQuery.trim()
        if (clean.isEmpty()) studios
        else studios.filter {
            it.name.contains(clean, ignoreCase = true) ||
                    it.facilities.contains(clean, ignoreCase = true)
        }
    }

    val filteredEquipments = remember(equipments, equipmentSearchQuery) {
        val clean = equipmentSearchQuery.trim()
        if (clean.isEmpty()) equipments
        else equipments.filter {
            it.name.contains(clean, ignoreCase = true) ||
                    it.category.contains(clean, ignoreCase = true)
        }
    }

    val filteredBookings = remember(bookings, bookingSearchQuery) {
        val clean = bookingSearchQuery.trim()
        if (clean.isEmpty()) bookings
        else bookings.filter {
            it.bandName.contains(clean, ignoreCase = true) ||
                    it.bookerName.contains(clean, ignoreCase = true) ||
                    it.studioName.contains(clean, ignoreCase = true) ||
                    it.date.contains(clean, ignoreCase = true) ||
                    it.status.contains(clean, ignoreCase = true)
        }
    }

    fun navigateTab(route: String) {
        tabNavController.navigate(route) {
            popUpTo(tabNavController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "StudioBook",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAdmin) "Mode Admin • ACC Transfer & Kelola Studio"
                                else "Rental Studio Musik & Tracking Slot Jadwal",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                viewModel.refreshAllData { res ->
                                    res.onSuccess {
                                        showSnack("Data disinkronkan dari server MySQL")
                                    }.onFailure { err ->
                                        showSnack(err.message ?: "Gagal menyinkronkan data server")
                                    }
                                }
                            },
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Sinkronkan Data Server"
                            )
                        }
                    }
                )
                if (isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == Screen.Home.route,
                    onClick = { navigateTab(Screen.Home.route) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = currentRoute == Screen.Studios.route,
                    onClick = { navigateTab(Screen.Studios.route) },
                    icon = { Icon(Icons.Default.LibraryMusic, contentDescription = "Studio & Alat") },
                    label = { Text("Studio & Alat") }
                )
                NavigationBarItem(
                    selected = currentRoute == Screen.Bookings.route,
                    onClick = { navigateTab(Screen.Bookings.route) },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Jadwal") },
                    label = { Text("Jadwal") }
                )
                NavigationBarItem(
                    selected = currentRoute == Screen.Profile.route ||
                            currentRoute == Screen.Bands.route ||
                            currentRoute == Screen.Receipts.route,
                    onClick = { navigateTab(Screen.Profile.route) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                    label = { Text("Profil") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeTab(
                    modifier = Modifier.fillMaxSize(),
                    userName = userName,
                    isAdmin = isAdmin,
                    studios = studios,
                    bookings = bookings,
                    bandsCount = bands.size,
                    receiptsCount = receipts.size,
                    onGoToStudios = { navigateTab(Screen.Studios.route) },
                    onGoToBookings = { navigateTab(Screen.Bookings.route) },
                    onGoToBands = { tabNavController.navigate(Screen.Bands.route) },
                    onGoToReceipts = { tabNavController.navigate(Screen.Receipts.route) }
                )
            }
            composable(Screen.Studios.route) {
                StudiosTab(
                    modifier = Modifier.fillMaxSize(),
                    studios = filteredStudios,
                    equipments = filteredEquipments,
                    searchQuery = searchQuery,
                    equipmentSearchQuery = equipmentSearchQuery,
                    isAdmin = isAdmin,
                    onSearchChange = viewModel::onSearchQueryChange,
                    onEquipmentSearchChange = viewModel::onEquipmentSearchQueryChange,
                    onOpenBookingDialog = { studio -> studioToBook = studio },
                    onOpenAddStudio = { showAddStudioDialog = true },
                    onEditStudio = { studio -> studioToEdit = studio },
                    onToggleStudio = { id ->
                        viewModel.toggleStudioAvailability(id) { res ->
                            res.onFailure { err ->
                                showSnack(err.message ?: "Gagal mengubah status studio")
                            }
                        }
                    },
                    onDeleteStudio = { studio -> studioToDelete = studio },
                    onOpenAddEquipment = { showAddEquipmentDialog = true },
                    onEditEquipment = { eq -> equipmentToEdit = eq },
                    onDeleteEquipment = { eq -> equipmentToDelete = eq }
                )
            }
            composable(Screen.Bookings.route) {
                BookingsTab(
                    modifier = Modifier.fillMaxSize(),
                    bookings = filteredBookings,
                    searchQuery = bookingSearchQuery,
                    isAdmin = isAdmin,
                    onSearchChange = viewModel::onBookingSearchQueryChange,
                    onConfirm = { id ->
                        viewModel.confirmBooking(id) { res ->
                            res.onSuccess {
                                showSnack("Transfer di-ACC admin (tidak bisa dibatalkan)")
                            }.onFailure { err ->
                                showSnack(err.message ?: "Gagal ACC transfer")
                            }
                        }
                    },
                    onDeleteBooking = { booking -> bookingToDelete = booking },
                    onSaveReceiptLocal = { booking ->
                        viewModel.saveBookingAsReceipt(booking = booking) { res ->
                            res.onSuccess {
                                showSnack("Struk booking tersimpan di Arsip Lokal!")
                            }.onFailure { err ->
                                showSnack(err.message ?: "Gagal menyimpan struk lokal")
                            }
                        }
                    }
                )
            }
            composable(Screen.Bands.route) {
                BandsScreen(
                    modifier = Modifier.fillMaxSize(),
                    bands = bands,
                    searchQuery = bandSearchQuery,
                    onSearchChange = viewModel::onBandSearchQueryChange,
                    onBack = { tabNavController.popBackStack() },
                    onAddBand = viewModel::addBand,
                    onUpdateBand = viewModel::updateBand,
                    onDeleteBand = viewModel::deleteBand,
                    onShowMessage = ::showSnack
                )
            }
            composable(Screen.Receipts.route) {
                ReceiptsScreen(
                    modifier = Modifier.fillMaxSize(),
                    receipts = receipts,
                    searchQuery = receiptSearchQuery,
                    onSearchChange = viewModel::onReceiptSearchQueryChange,
                    onBack = { tabNavController.popBackStack() },
                    onCreateReceipt = { band, studio, date, slot, total, note, uri ->
                        viewModel.createManualReceipt(band, studio, date, slot, total, note, uri) { res ->
                            res.onSuccess {
                                showSnack("Arsip struk & file lokal tersimpan")
                            }.onFailure { err ->
                                showSnack(err.message ?: "Gagal menyimpan arsip lokal")
                            }
                        }
                    },
                    onUpdateNote = { receiptId, newNote ->
                        viewModel.updateReceiptNote(receiptId, newNote) { res ->
                            res.onSuccess {
                                showSnack("Catatan arsip diperbarui")
                            }.onFailure { err ->
                                showSnack(err.message ?: "Gagal memperbarui catatan")
                            }
                        }
                    },
                    onDeleteReceipt = { receiptId ->
                        viewModel.deleteReceipt(receiptId) { res ->
                            res.onSuccess {
                                showSnack("Arsip struk lokal dihapus")
                            }.onFailure { err ->
                                showSnack(err.message ?: "Gagal menghapus arsip")
                            }
                        }
                    }
                )
            }
            composable(Screen.Profile.route) {
                ProfileTab(
                    modifier = Modifier.fillMaxSize(),
                    name = userName,
                    email = userEmail,
                    isAdmin = isAdmin,
                    bandsCount = bands.size,
                    receiptsCount = receipts.size,
                    onOpenBands = { tabNavController.navigate(Screen.Bands.route) },
                    onOpenReceipts = { tabNavController.navigate(Screen.Receipts.route) },
                    onLogout = onLogout
                )
            }
        }

        // --- Dialog Booking Studio (dengan pilih cepat Profil Band) ---
        studioToBook?.let { targetStudio ->
            BookingFormDialog(
                studio = targetStudio,
                equipments = equipments,
                bands = bands,
                onDismiss = { studioToBook = null },
                onConfirmBooking = { bandId, bandName, bookerName, date, slot, duration, selectedEquipment ->
                    viewModel.createBooking(
                        studio = targetStudio,
                        equipment = selectedEquipment,
                        bandName = bandName,
                        bookerName = bookerName,
                        date = date,
                        timeSlot = slot,
                        durationHours = duration,
                        bandId = bandId
                    ) { result ->
                        result.onSuccess {
                            studioToBook = null
                            navigateTab(Screen.Bookings.route)
                            showSnack("Booking tercatat di MySQL • Menunggu ACC transfer admin")
                        }.onFailure { error ->
                            showSnack(error.message ?: "Booking gagal!")
                        }
                    }
                }
            )
        }

        // --- Dialog Create & Edit Studio (CRUDS 1) ---
        if (showAddStudioDialog) {
            StudioFormDialog(
                title = "Tambah Ruang Studio (Admin)",
                initialStudio = null,
                onDismiss = { showAddStudioDialog = false },
                onSave = { name, capacity, price, facilities, _ ->
                    viewModel.addStudio(name, capacity, price, facilities) { res ->
                        res.onSuccess {
                            showAddStudioDialog = false
                            showSnack("Studio baru ditambahkan")
                        }.onFailure { err ->
                            showSnack(err.message ?: "Gagal menambahkan studio")
                        }
                    }
                }
            )
        }

        studioToEdit?.let { target ->
            StudioFormDialog(
                title = "Edit Ruang Studio (Admin)",
                initialStudio = target,
                onDismiss = { studioToEdit = null },
                onSave = { name, capacity, price, facilities, isAvailable ->
                    viewModel.updateStudio(target.id, name, capacity, price, facilities, isAvailable) { res ->
                        res.onSuccess {
                            studioToEdit = null
                            showSnack("Data studio diperbarui")
                        }.onFailure { err ->
                            showSnack(err.message ?: "Gagal memperbarui studio")
                        }
                    }
                }
            )
        }

        studioToDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { studioToDelete = null },
                title = { Text("Hapus Studio?", fontWeight = FontWeight.Bold) },
                text = { Text("Ruang studio \"${target.name}\" akan dihapus dari daftar.") },
                confirmButton = {
                    Button(onClick = {
                        viewModel.deleteStudio(target.id) { res ->
                            studioToDelete = null
                            res.onSuccess {
                                showSnack("Studio dihapus")
                            }.onFailure { err ->
                                showSnack(err.message ?: "Gagal menghapus studio")
                            }
                        }
                    }) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { studioToDelete = null }) { Text("Batal") }
                }
            )
        }

        // --- Dialog Create, Edit & Delete Equipment (CRUDS 2) ---
        if (showAddEquipmentDialog) {
            EquipmentFormDialog(
                title = "Tambah Alat Musik (Admin)",
                initialEquipment = null,
                onDismiss = { showAddEquipmentDialog = false },
                onSave = { name, category, price, stock ->
                    viewModel.addEquipment(name, category, price, stock) { res ->
                        res.onSuccess {
                            showAddEquipmentDialog = false
                            showSnack("Alat musik baru ditambahkan")
                        }.onFailure { err ->
                            showSnack(err.message ?: "Gagal menambahkan alat")
                        }
                    }
                }
            )
        }

        equipmentToEdit?.let { target ->
            EquipmentFormDialog(
                title = "Edit Alat Musik (Admin)",
                initialEquipment = target,
                onDismiss = { equipmentToEdit = null },
                onSave = { name, category, price, stock ->
                    viewModel.updateEquipment(target.id, name, category, price, stock) { res ->
                        res.onSuccess {
                            equipmentToEdit = null
                            showSnack("Data alat musik diperbarui")
                        }.onFailure { err ->
                            showSnack(err.message ?: "Gagal memperbarui alat")
                        }
                    }
                }
            )
        }

        equipmentToDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { equipmentToDelete = null },
                title = { Text("Hapus Alat Musik?", fontWeight = FontWeight.Bold) },
                text = { Text("Alat musik \"${target.name}\" akan dihapus dari katalog.") },
                confirmButton = {
                    Button(onClick = {
                        viewModel.deleteEquipment(target.id) { res ->
                            equipmentToDelete = null
                            res.onSuccess {
                                showSnack("Alat musik dihapus")
                            }.onFailure { err ->
                                showSnack(err.message ?: "Gagal menghapus alat")
                            }
                        }
                    }) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { equipmentToDelete = null }) { Text("Batal") }
                }
            )
        }

        // --- Konfirmasi Hapus Jadwal Booking oleh Admin ---
        bookingToDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { bookingToDelete = null },
                title = { Text("Hapus Jadwal Booking?", fontWeight = FontWeight.Bold) },
                text = { Text("Jadwal \"${target.bandName}\" (${target.date} • ${target.timeSlot}) akan dihapus oleh Admin.") },
                confirmButton = {
                    Button(onClick = {
                        viewModel.deleteBooking(target.id) { res ->
                            bookingToDelete = null
                            res.onSuccess {
                                showSnack("Jadwal dihapus oleh admin")
                            }.onFailure { err ->
                                showSnack(err.message ?: "Gagal menghapus jadwal")
                            }
                        }
                    }) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { bookingToDelete = null }) { Text("Batal") }
                }
            )
        }
    }
}

private fun todayDateString(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}

private fun isSlotAlreadyPassed(validDate: String, timeSlot: String): Boolean {
    val dateParts = validDate.split("-")
    if (dateParts.size != 3) return false
    val year = dateParts[0].toIntOrNull() ?: return false
    val month = dateParts[1].toIntOrNull() ?: return false
    val day = dateParts[2].toIntOrNull() ?: return false

    val startRaw = timeSlot.substringBefore("-").trim()
    val timeParts = startRaw.split(":")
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

@Composable
private fun StudioBookingCard(
    booking: Booking,
    isAdmin: Boolean,
    onConfirm: (String) -> Unit,
    onDelete: (Booking) -> Unit,
    onSaveReceiptLocal: (Booking) -> Unit
) {
    val isConfirmed = booking.status.equals("Confirmed", ignoreCase = true)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.studioName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(
                    text = if (isConfirmed) "Confirmed" else "Pending",
                    isPositive = isConfirmed,
                    isWarning = !isConfirmed
                )
            }

            Text(
                text = "Band: ${booking.bandName} • Pemesan: ${booking.bookerName}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = booking.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = booking.timeSlot,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!booking.equipmentName.isNullOrBlank()) {
                Text(
                    text = "Tambahan Alat: ${booking.equipmentName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "Transfer ke admin • Non-refundable",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total: ${formatRupiah(booking.totalPrice)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { onSaveReceiptLocal(booking) }) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Simpan Struk")
                    }

                    if (isAdmin) {
                        if (!isConfirmed) {
                            Button(
                                onClick = { onConfirm(booking.id) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ACC")
                            }
                        }
                        IconButton(onClick = { onDelete(booking) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Jadwal",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeScreen(
    onGetStarted: () -> Unit
) {
    val stageBg = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0D0E12),
            Color(0xFF161822),
            Color(0xFF0B0C10)
        )
    )
    val accentGold = Color(0xFFFFB703)
    val accentCoral = Color(0xFFFF5A5F)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(stageBg)
            .padding(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.08f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = accentGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "STUDIOBOOK • LIVE SLOT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val heights = listOf(10.dp, 20.dp, 14.dp, 24.dp, 12.dp)
                    heights.forEachIndexed { idx, h ->
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(h)
                                .background(
                                    color = if (idx == 3) accentCoral else accentGold.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(50)
                                )
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "NO CLASH.\nJUST PURE\nVOLUME.",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    lineHeight = MaterialTheme.typography.displaySmall.lineHeight
                )

                Text(
                    text = "Booking jadwal latihan band, sewa gear tambahan, dan pantau slot real-time tanpa tabrakan jadwal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.06f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ATURAN MAIN STUDIO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentGold
                        )
                        Text(
                            text = "✓ Transfer ke admin dulu lalu di-ACC (non-refundable)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            text = "✓ Jadwal yang lewat tanggal & jam otomatis terhapus",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            text = "✓ Konfirmasi slot & kelola studio terpusat oleh Admin",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioGoldBright,
                        contentColor = StageNavyDark
                    )
                ) {
                    Text(
                        text = "Masuk & Login",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = "Siap cek jadwal studio untuk sesi latihan berikutnya?",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun LoginScreen(
    initialEmail: String,
    isLoading: Boolean,
    onBackToWelcome: () -> Unit,
    onGoToRegister: () -> Unit,
    onLoginSubmit: (email: String, password: String, onResult: (Result<Unit>) -> Unit) -> Unit
) {
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackToWelcome) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali ke Welcome",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Kembali ke Welcome")
            }
        }

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StageNavyDark
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = StudioGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "STUDIOBOOK",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
                Text(
                    text = "Masuk ke StudioBook",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Masukkan email dan password akun kamu untuk melanjutkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    label = { Text("Email / Gmail") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        errorMessage = null
                        onLoginSubmit(email, password) { res ->
                            res.onFailure {
                                errorMessage = it.message ?: "Gagal login"
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isLoading) "Menghubungkan ke Server..." else "Login")
                }

                TextButton(
                    onClick = onGoToRegister,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Belum punya akun? Daftar (Register)")
                }
            }
        }
    }
}

@Composable
private fun RegisterScreen(
    isLoading: Boolean,
    onBackToLogin: () -> Unit,
    onRegisterSubmit: (name: String, email: String, password: String, onResult: (Result<Unit>) -> Unit) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackToLogin) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali ke Login",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Kembali ke Login")
            }
        }

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StageNavyDark
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = StudioGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "AKUN BARU • USER",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
                Text(
                    text = "Daftar Akun StudioBook",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Buat akun penyewa (USER) untuk memesan slot jadwal studio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    label = { Text("Email / Gmail") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text("Password (min. 6 karakter)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    label = { Text("Konfirmasi Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        if (password != confirmPassword) {
                            errorMessage = "Konfirmasi password tidak cocok!"
                            return@Button
                        }
                        errorMessage = null
                        onRegisterSubmit(name, email, password) { res ->
                            res.onFailure {
                                errorMessage = it.message ?: "Gagal mendaftar"
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isLoading) "Mendaftarkan Akun..." else "Daftar Sekarang")
                }
            }
        }
    }
}

@Composable
private fun BookingFormDialog(
    studio: Studio,
    equipments: List<Equipment>,
    bands: List<Band>,
    onDismiss: () -> Unit,
    onConfirmBooking: (
        bandId: String?,
        bandName: String,
        bookerName: String,
        date: String,
        slot: String,
        duration: Int,
        equipment: Equipment?
    ) -> Unit
) {
    val slots = listOf("10:00 - 12:00", "13:00 - 15:00", "16:00 - 18:00", "19:00 - 21:00")
    var selectedBandId by remember { mutableStateOf<String?>(null) }
    var bandName by remember { mutableStateOf("") }
    var bookerName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(todayDateString()) }
    var selectedSlot by remember { mutableStateOf<String?>(null) }
    var selectedEquipment by remember { mutableStateOf<Equipment?>(null) }
    var hasTransferred by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val estimatedTotal = (studio.pricePerHour * 2) + (selectedEquipment?.pricePerSession ?: 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Booking ${studio.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (bands.isNotEmpty()) {
                    Text(
                        text = "Pilih Cepat dari Profil Band (Opsional):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(bands, key = { it.id }) { band ->
                            FilterChip(
                                selected = selectedBandId == band.id,
                                onClick = {
                                    selectedBandId = band.id
                                    bandName = band.bandName
                                    formError = null
                                },
                                label = { Text(band.bandName, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = bandName,
                    onValueChange = {
                        bandName = it
                        selectedBandId = null
                        formError = null
                    },
                    label = { Text("Nama Band *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bookerName,
                    onValueChange = {
                        bookerName = it
                        formError = null
                    },
                    label = { Text("Nama Pemesan *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = {
                        date = it
                        formError = null
                    },
                    label = { Text("Tanggal Main (YYYY-MM-DD) *") },
                    placeholder = { Text(todayDateString()) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Pilih Jam / Slot (2 Jam) *:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                slots.chunked(2).forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowSlots.forEach { slot ->
                            FilterChip(
                                selected = selectedSlot == slot,
                                onClick = {
                                    selectedSlot = slot
                                    formError = null
                                },
                                label = { Text(slot, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Text(
                    text = "Tambahan Alat (Opsional):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FilterChip(
                    selected = selectedEquipment == null,
                    onClick = { selectedEquipment = null },
                    label = { Text("Tanpa Alat Tambahan", style = MaterialTheme.typography.labelSmall) }
                )
                equipments.filter { it.isAvailable && it.stock > 0 }.forEach { eq ->
                    FilterChip(
                        selected = selectedEquipment?.id == eq.id,
                        onClick = { selectedEquipment = eq },
                        label = {
                            Text(
                                "${eq.name} (+${formatRupiah(eq.pricePerSession)})",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }

                HorizontalDivider()
                Text(
                    text = "Total Transfer ke Admin: ${formatRupiah(estimatedTotal)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Transfer ke rekening Admin dulu, lalu tunggu ACC admin. Tidak bisa dibatalkan/refund.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = hasTransferred,
                        onCheckedChange = {
                            hasTransferred = it
                            formError = null
                        }
                    )
                    Text(
                        text = "Saya sudah transfer & setuju non-refundable",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (formError != null) {
                    Text(
                        text = formError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (bandName.isBlank()) {
                        formError = "Nama band wajib diisi!"
                        return@Button
                    }
                    if (bookerName.isBlank()) {
                        formError = "Nama pemesan wajib diisi!"
                        return@Button
                    }
                    val cleanDate = normalizeValidDate(date)
                    if (cleanDate == null) {
                        formError = "Tanggal wajib diisi dengan format YYYY-MM-DD (misal: ${todayDateString()})!"
                        return@Button
                    }
                    val chosenSlot = selectedSlot
                    if (chosenSlot == null) {
                        formError = "Jam / slot waktu wajib dipilih!"
                        return@Button
                    }
                    if (isSlotAlreadyPassed(cleanDate, chosenSlot)) {
                        formError = "Tanggal atau jam slot sudah lewat! Pilih jadwal yang akan datang."
                        return@Button
                    }
                    if (!hasTransferred) {
                        formError = "Centang konfirmasi transfer ke admin dulu!"
                        return@Button
                    }

                    onConfirmBooking(
                        selectedBandId,
                        bandName.trim(),
                        bookerName.trim(),
                        cleanDate,
                        chosenSlot,
                        2,
                        selectedEquipment
                    )
                }
            ) {
                Text("Kirim Booking")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun StudioFormDialog(
    title: String,
    initialStudio: Studio?,
    onDismiss: () -> Unit,
    onSave: (name: String, capacity: Int, price: Int, facilities: String, isAvailable: Boolean) -> Unit
) {
    var name by remember { mutableStateOf(initialStudio?.name ?: "") }
    var capacityText by remember { mutableStateOf((initialStudio?.capacity ?: 5).toString()) }
    var priceText by remember { mutableStateOf((initialStudio?.pricePerHour ?: 75000).toString()) }
    var facilities by remember { mutableStateOf(initialStudio?.facilities ?: "Drum Set, Amp Gitar & Bass, Mixer") }
    var isAvailable by remember { mutableStateOf(initialStudio?.isAvailable ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; formError = null },
                    label = { Text("Nama Studio *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { input ->
                        capacityText = input.filter { it.isDigit() }.take(3)
                        formError = null
                    },
                    label = { Text("Kapasitas (Orang) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input ->
                        priceText = input.filter { it.isDigit() }.take(9)
                        formError = null
                    },
                    label = { Text("Harga per Jam (Rp) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = facilities,
                    onValueChange = { facilities = it },
                    label = { Text("Fasilitas") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (initialStudio != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(checked = isAvailable, onCheckedChange = { isAvailable = it })
                        Text("Status Studio Tersedia", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (formError != null) {
                    Text(
                        text = formError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cap = capacityText.toIntOrNull() ?: 0
                    val prc = priceText.toIntOrNull() ?: -1
                    if (name.isBlank()) {
                        formError = "Nama studio wajib diisi!"
                        return@Button
                    }
                    if (cap <= 0) {
                        formError = "Kapasitas minimal 1 orang!"
                        return@Button
                    }
                    if (prc < 0) {
                        formError = "Harga tidak valid!"
                        return@Button
                    }
                    onSave(name.trim(), cap, prc, facilities.trim(), isAvailable)
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun EquipmentFormDialog(
    title: String,
    initialEquipment: Equipment?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, price: Int, stock: Int) -> Unit
) {
    var name by remember { mutableStateOf(initialEquipment?.name ?: "") }
    var category by remember { mutableStateOf(initialEquipment?.category ?: "Gitar") }
    var priceText by remember { mutableStateOf((initialEquipment?.pricePerSession ?: 20000).toString()) }
    var stockText by remember { mutableStateOf((initialEquipment?.stock ?: 2).toString()) }
    var formError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; formError = null },
                    label = { Text("Nama Alat Musik *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it; formError = null },
                    label = { Text("Kategori (Gitar, Drum, Vokal...) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input ->
                        priceText = input.filter { it.isDigit() }.take(9)
                        formError = null
                    },
                    label = { Text("Tarif per Sesi (Rp) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { input ->
                        stockText = input.filter { it.isDigit() }.take(4)
                        formError = null
                    },
                    label = { Text("Stok Unit *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (formError != null) {
                    Text(
                        text = formError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val prc = priceText.toIntOrNull() ?: -1
                val stk = stockText.toIntOrNull() ?: -1
                if (name.isBlank()) {
                    formError = "Nama alat wajib diisi!"
                    return@Button
                }
                if (prc < 0) {
                    formError = "Tarif tidak boleh negatif!"
                    return@Button
                }
                if (stk < 0) {
                    formError = "Stok tidak boleh negatif!"
                    return@Button
                }
                onSave(name.trim(), category.trim().ifBlank { "Umum" }, prc, stk)
            }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun HomeTab(
    modifier: Modifier,
    userName: String,
    isAdmin: Boolean,
    studios: List<Studio>,
    bookings: List<Booking>,
    bandsCount: Int,
    receiptsCount: Int,
    onGoToStudios: () -> Unit,
    onGoToBookings: () -> Unit,
    onGoToBands: () -> Unit,
    onGoToReceipts: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(StageNavyDark, StageNavy, Color(0xFF2B3B55))
                            )
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StudioGoldBright.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = if (isAdmin) "MODE ADMIN • LIVE MYSQL" else "PENYEWA STUDIO • LIVE MYSQL",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StudioGoldBright
                        )
                    }
                    Text(
                        text = if (isAdmin) "Halo Admin, $userName!" else "Halo, $userName!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = if (isAdmin)
                            "Verifikasi transfer masuk, ACC jadwal band, dan kelola ketersediaan studio & alat secara real-time."
                        else
                            "Pilih ruang studio favorit, hindari bentrok slot jadwal, kelola profil band, dan simpan struk lokal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatSummaryCard(
                    title = "Ruang Studio",
                    value = "${studios.size} Room",
                    subtitle = "${studios.count { it.isAvailable }} tersedia",
                    icon = Icons.Default.LibraryMusic,
                    modifier = Modifier.weight(1f),
                    onClick = onGoToStudios
                )
                StatSummaryCard(
                    title = "Jadwal Aktif",
                    value = "${bookings.size} Slot",
                    subtitle = "${bookings.count { it.status == "Confirmed" }} ter-ACC",
                    icon = Icons.Default.EventAvailable,
                    modifier = Modifier.weight(1f),
                    onClick = onGoToBookings
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatSummaryCard(
                    title = "Profil Band",
                    value = "$bandsCount Band",
                    subtitle = "Siap pilih booking",
                    icon = Icons.Default.Groups,
                    modifier = Modifier.weight(1f),
                    onClick = onGoToBands
                )
                StatSummaryCard(
                    title = "Arsip Lokal",
                    value = "$receiptsCount File",
                    subtitle = "JSON & Bukti Foto",
                    icon = Icons.Default.ReceiptLong,
                    modifier = Modifier.weight(1f),
                    onClick = onGoToReceipts
                )
            }
        }

        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Akses Cepat",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = onGoToStudios,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Pilih Studio & Booking Sekarang")
                    }
                    OutlinedButton(
                        onClick = onGoToBookings,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Lihat Tracking Slot Jadwal")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onGoToBands,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Profil Band")
                        }
                        OutlinedButton(
                            onClick = onGoToReceipts,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Arsip Lokal")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudiosTab(
    modifier: Modifier,
    studios: List<Studio>,
    equipments: List<Equipment>,
    searchQuery: String,
    equipmentSearchQuery: String,
    isAdmin: Boolean,
    onSearchChange: (String) -> Unit,
    onEquipmentSearchChange: (String) -> Unit,
    onOpenBookingDialog: (Studio) -> Unit,
    onOpenAddStudio: () -> Unit,
    onEditStudio: (Studio) -> Unit,
    onToggleStudio: (String) -> Unit,
    onDeleteStudio: (Studio) -> Unit,
    onOpenAddEquipment: () -> Unit,
    onEditEquipment: (Equipment) -> Unit,
    onDeleteEquipment: (Equipment) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari studio atau fasilitas (drum, amp...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Ruang Studio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (isAdmin) {
                    Button(
                        onClick = onOpenAddStudio,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Tambah")
                    }
                }
            }
        }
        items(studios, key = { it.id }) { studio ->
            Column {
                StudioItemCard(
                    studio = studio,
                    onBookClick = onOpenBookingDialog
                )
                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { onEditStudio(studio) }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit")
                        }
                        TextButton(onClick = { onToggleStudio(studio.id) }) {
                            Text(if (studio.isAvailable) "Set Perawatan" else "Set Tersedia")
                        }
                        IconButton(onClick = { onDeleteStudio(studio) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Studio",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sewa Tambahan Alat Musik",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (isAdmin) {
                    Button(
                        onClick = onOpenAddEquipment,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Alat")
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = equipmentSearchQuery,
                onValueChange = onEquipmentSearchChange,
                placeholder = { Text("Cari alat musik atau kategori (gitar, drum...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(equipments, key = { it.id }) { equipment ->
            EquipmentItemCard(
                equipment = equipment,
                isAdmin = isAdmin,
                onEdit = { onEditEquipment(equipment) },
                onDelete = { onDeleteEquipment(equipment) }
            )
        }
    }
}

@Composable
private fun BookingsTab(
    modifier: Modifier,
    bookings: List<Booking>,
    searchQuery: String,
    isAdmin: Boolean,
    onSearchChange: (String) -> Unit,
    onConfirm: (String) -> Unit,
    onDeleteBooking: (Booking) -> Unit,
    onSaveReceiptLocal: (Booking) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Tracking Slot & Status Booking",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Jadwal yang sudah melewati batas tanggal & jam otomatis terhapus.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari band, pemesan, studio, tanggal, atau status...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (bookings.isEmpty()) {
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "Belum ada jadwal aktif saat ini."
                        else "Jadwal \"$searchQuery\" tidak ditemukan.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(bookings, key = { it.id }) { booking ->
                StudioBookingCard(
                    booking = booking,
                    isAdmin = isAdmin,
                    onConfirm = onConfirm,
                    onDelete = onDeleteBooking,
                    onSaveReceiptLocal = onSaveReceiptLocal
                )
            }
        }
    }
}

@Composable
private fun ProfileTab(
    modifier: Modifier,
    name: String,
    email: String,
    isAdmin: Boolean,
    bandsCount: Int,
    receiptsCount: Int,
    onOpenBands: () -> Unit,
    onOpenReceipts: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Peran Akun",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isAdmin) StageNavyDark else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = if (isAdmin) "ADMIN" else "USER",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isAdmin) StudioGoldBright else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                HorizontalDivider()
                OutlinedButton(
                    onClick = onOpenBands,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kelola Profil Band ($bandsCount)")
                }
                OutlinedButton(
                    onClick = onOpenReceipts,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Arsip Struk & Bukti Lokal ($receiptsCount)")
                }
                HorizontalDivider()
                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Logout", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
