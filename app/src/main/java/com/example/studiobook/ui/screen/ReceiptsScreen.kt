package com.example.studiobook.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studiobook.data.model.LocalReceipt
import com.example.studiobook.ui.component.formatRupiah
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReceiptsScreen(
    modifier: Modifier = Modifier,
    receipts: List<LocalReceipt>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onBack: () -> Unit,
    onCreateReceipt: (
        bandName: String,
        studioName: String,
        bookingDate: String,
        timeSlot: String,
        totalPrice: Int,
        note: String,
        imageUri: Uri?
    ) -> Unit,
    onUpdateNote: (receiptId: String, newNote: String) -> Unit,
    onDeleteReceipt: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var receiptToEdit by remember { mutableStateOf<LocalReceipt?>(null) }
    var receiptToDelete by remember { mutableStateOf<LocalReceipt?>(null) }

    val filteredReceipts = remember(receipts, searchQuery) {
        val clean = searchQuery.trim()
        if (clean.isEmpty()) receipts
        else receipts.filter { item ->
            item.bandName.contains(clean, ignoreCase = true) ||
                    item.studioName.contains(clean, ignoreCase = true) ||
                    item.bookingDate.contains(clean, ignoreCase = true) ||
                    item.note.contains(clean, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kembali")
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Simpan Bukti")
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Arsip Struk & File Lokal (CRUDS)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Disimpan lokal di perangkat (local_receipts.json & gambar bukti, non-Room).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari band, studio, tanggal, atau catatan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filteredReceipts.isEmpty()) {
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (searchQuery.isBlank()) "Belum ada arsip struk lokal."
                            else "Arsip \"$searchQuery\" tidak ditemukan.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Kamu bisa klik \"Simpan Bukti\" di atas atau tombol \"Simpan Struk Lokal\" pada kartu jadwal booking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredReceipts, key = { it.receiptId }) { receipt ->
                LocalReceiptCard(
                    receipt = receipt,
                    onEditNote = { receiptToEdit = receipt },
                    onDelete = { receiptToDelete = receipt }
                )
            }
        }
    }

    if (showAddDialog) {
        AddReceiptDialog(
            onDismiss = { showAddDialog = false },
            onSave = { bandName, studioName, date, slot, total, note, uri ->
                onCreateReceipt(bandName, studioName, date, slot, total, note, uri)
                showAddDialog = false
            }
        )
    }

    receiptToEdit?.let { target ->
        EditReceiptNoteDialog(
            receipt = target,
            onDismiss = { receiptToEdit = null },
            onSave = { newNote ->
                onUpdateNote(target.receiptId, newNote)
                receiptToEdit = null
            }
        )
    }

    receiptToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { receiptToDelete = null },
            title = { Text("Hapus Arsip Lokal?", fontWeight = FontWeight.Bold) },
            text = { Text("File struk dan salinan gambar bukti untuk \"${target.bandName}\" akan dihapus dari perangkat.") },
            confirmButton = {
                Button(onClick = {
                    onDeleteReceipt(target.receiptId)
                    receiptToDelete = null
                }) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { receiptToDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun LocalReceiptCard(
    receipt: LocalReceipt,
    onEditNote: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = receipt.bandName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = receipt.studioName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = formatRupiah(receipt.totalPrice),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                text = "Jadwal: ${receipt.bookingDate} • ${receipt.timeSlot}",
                style = MaterialTheme.typography.bodySmall
            )

            if (receipt.note.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Catatan: ${receipt.note}",
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Pratinjau file gambar lokal via Coil dengan fallback aman jika file hilang
            val imgPath = receipt.imageLocalPath
            if (!imgPath.isNullOrBlank()) {
                val imgFile = remember(imgPath) { File(imgPath) }
                if (imgFile.exists()) {
                    AsyncImage(
                        model = imgFile,
                        contentDescription = "Bukti Transfer Lokal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BrokenImage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "File gambar lokal tidak ditemukan (aman tanpa crash).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            Text(
                text = "Disimpan lokal: ${receipt.savedAt.ifBlank { "-" }}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onEditNote) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit Catatan")
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Hapus Arsip",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AddReceiptDialog(
    onDismiss: () -> Unit,
    onSave: (
        bandName: String,
        studioName: String,
        bookingDate: String,
        timeSlot: String,
        totalPrice: Int,
        note: String,
        imageUri: Uri?
    ) -> Unit
) {
    val defaultToday = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var bandName by remember { mutableStateOf("") }
    var studioName by remember { mutableStateOf("Studio A - Live Band") }
    var bookingDate by remember { mutableStateOf(defaultToday) }
    var timeSlot by remember { mutableStateOf("19:00 - 21:00") }
    var totalText by remember { mutableStateOf("170000") }
    var note by remember { mutableStateOf("") }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Simpan Struk & Bukti Lokal", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = bandName,
                    onValueChange = { bandName = it; formError = null },
                    label = { Text("Nama Band *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = studioName,
                    onValueChange = { studioName = it; formError = null },
                    label = { Text("Nama Studio *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bookingDate,
                    onValueChange = { bookingDate = it; formError = null },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = timeSlot,
                    onValueChange = { timeSlot = it },
                    label = { Text("Jam / Slot") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = totalText,
                    onValueChange = { input -> totalText = input.filter { it.isDigit() }.take(9) },
                    label = { Text("Total Transfer (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan (Opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (pickedImageUri == null) "Pilih Foto Bukti Transfer (Galeri)" else "Ganti Foto Bukti Transfer")
                }

                if (pickedImageUri != null) {
                    AsyncImage(
                        model = pickedImageUri,
                        contentDescription = "Preview Foto Dipilih",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(10.dp))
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
            Button(onClick = {
                if (bandName.isBlank()) {
                    formError = "Nama band wajib diisi!"
                    return@Button
                }
                if (studioName.isBlank()) {
                    formError = "Nama studio wajib diisi!"
                    return@Button
                }
                onSave(
                    bandName.trim(),
                    studioName.trim(),
                    bookingDate.trim().ifBlank { defaultToday },
                    timeSlot.trim().ifBlank { "19:00 - 21:00" },
                    totalText.toIntOrNull() ?: 0,
                    note.trim(),
                    pickedImageUri
                )
            }) {
                Text("Simpan Lokal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun EditReceiptNoteDialog(
    receipt: LocalReceipt,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var note by remember { mutableStateOf(receipt.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Catatan Struk Lokal", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(note.trim()) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
