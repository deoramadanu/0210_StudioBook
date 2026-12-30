package com.example.studiobook.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studiobook.data.model.Band

@Composable
fun BandsScreen(
    modifier: Modifier = Modifier,
    bands: List<Band>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onBack: () -> Unit,
    onAddBand: (bandName: String, genre: String, memberCount: Int, contactPhone: String, onResult: (Result<Band>) -> Unit) -> Unit,
    onUpdateBand: (bandId: String, bandName: String, genre: String, memberCount: Int, contactPhone: String, onResult: (Result<Band>) -> Unit) -> Unit,
    onDeleteBand: (bandId: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var bandToEdit by remember { mutableStateOf<Band?>(null) }
    var bandToDelete by remember { mutableStateOf<Band?>(null) }

    val filteredBands = remember(bands, searchQuery) {
        val clean = searchQuery.trim()
        if (clean.isEmpty()) bands
        else bands.filter { band ->
            band.bandName.contains(clean, ignoreCase = true) ||
                    band.genre.contains(clean, ignoreCase = true) ||
                    band.contactPhone.contains(clean, ignoreCase = true)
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
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah Band")
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Profil Band (CRUDS)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Simpan daftar band kamu agar bisa dipilih cepat saat mengisi form booking studio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari nama band atau genre (rock, folk...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filteredBands.isEmpty()) {
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "Belum ada profil band tersimpan."
                        else "Profil band \"$searchQuery\" tidak ditemukan.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filteredBands, key = { it.id }) { band ->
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
                            Text(
                                text = band.bandName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = band.genre,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${band.memberCount} personel",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (band.contactPhone.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = band.contactPhone,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { bandToEdit = band }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit")
                            }
                            IconButton(onClick = { bandToDelete = band }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Hapus Band",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        BandFormDialog(
            title = "Tambah Profil Band",
            initialBand = null,
            onDismiss = { showCreateDialog = false },
            onSave = { name, genre, members, phone ->
                onAddBand(name, genre, members, phone) { res ->
                    res.onSuccess {
                        showCreateDialog = false
                        onShowMessage("Profil band \"${it.bandName}\" ditambahkan")
                    }.onFailure { err ->
                        onShowMessage(err.message ?: "Gagal menambahkan band")
                    }
                }
            }
        )
    }

    bandToEdit?.let { target ->
        BandFormDialog(
            title = "Edit Profil Band",
            initialBand = target,
            onDismiss = { bandToEdit = null },
            onSave = { name, genre, members, phone ->
                onUpdateBand(target.id, name, genre, members, phone) { res ->
                    res.onSuccess {
                        bandToEdit = null
                        onShowMessage("Profil band \"${it.bandName}\" diperbarui")
                    }.onFailure { err ->
                        onShowMessage(err.message ?: "Gagal memperbarui band")
                    }
                }
            }
        )
    }

    bandToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { bandToDelete = null },
            title = { Text("Hapus Profil Band?", fontWeight = FontWeight.Bold) },
            text = { Text("Profil band \"${target.bandName}\" akan dihapus dari daftar.") },
            confirmButton = {
                Button(onClick = {
                    onDeleteBand(target.id) { res ->
                        res.onSuccess {
                            bandToDelete = null
                            onShowMessage("Profil band dihapus")
                        }.onFailure { err ->
                            bandToDelete = null
                            onShowMessage(err.message ?: "Gagal menghapus profil band")
                        }
                    }
                }) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { bandToDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun BandFormDialog(
    title: String,
    initialBand: Band?,
    onDismiss: () -> Unit,
    onSave: (name: String, genre: String, memberCount: Int, contactPhone: String) -> Unit
) {
    var bandName by remember { mutableStateOf(initialBand?.bandName ?: "") }
    var genre by remember { mutableStateOf(initialBand?.genre ?: "") }
    var membersText by remember { mutableStateOf((initialBand?.memberCount ?: 4).toString()) }
    var contactPhone by remember { mutableStateOf(initialBand?.contactPhone ?: "") }
    var formError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = bandName,
                    onValueChange = { bandName = it; formError = null },
                    label = { Text("Nama Band *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it; formError = null },
                    label = { Text("Genre Musik *") },
                    placeholder = { Text("Mis. Pop Rock, Jazz, Metal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = membersText,
                    onValueChange = { input ->
                        membersText = input.filter { it.isDigit() }.take(2)
                        formError = null
                    },
                    label = { Text("Jumlah Personel *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { input ->
                        contactPhone = input.filter { it.isDigit() }.take(15)
                        formError = null
                    },
                    label = { Text("Kontak Ketua (Opsional, angka)") },
                    placeholder = { Text("0812xxxxxxxx") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                val parsedMembers = membersText.toIntOrNull() ?: 0
                if (bandName.isBlank()) {
                    formError = "Nama band wajib diisi!"
                    return@Button
                }
                if (genre.isBlank()) {
                    formError = "Genre musik wajib diisi!"
                    return@Button
                }
                if (parsedMembers < 1) {
                    formError = "Jumlah personel minimal 1 orang!"
                    return@Button
                }
                val cleanPhone = contactPhone.trim()
                if (cleanPhone.isNotEmpty() && !cleanPhone.matches(Regex("""^\d{9,15}$"""))) {
                    formError = "Nomor kontak wajib berupa angka (9-15 digit)!"
                    return@Button
                }
                onSave(bandName.trim(), genre.trim(), parsedMembers, cleanPhone)
            }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
