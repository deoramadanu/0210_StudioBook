package com.example.studiobook.data.local

import android.content.Context
import android.net.Uri
import com.example.studiobook.data.model.LocalReceipt
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalFileManager(private val context: Context) {

    private val gson = Gson()
    private val receiptsFile: File
        get() = File(context.filesDir, "local_receipts.json")

    private val imagesDir: File
        get() = File(context.filesDir, "receipt_images").apply {
            if (!exists()) mkdirs()
        }

    private fun nowIso(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())
    }

    // READ: Baca seluruh arsip struk lokal dengan penanganan error aman
    suspend fun readAllReceipts(): Result<List<LocalReceipt>> = withContext(Dispatchers.IO) {
        try {
            if (!receiptsFile.exists()) {
                return@withContext Result.success(emptyList())
            }
            val json = receiptsFile.readText(Charsets.UTF_8)
            if (json.isBlank()) {
                return@withContext Result.success(emptyList())
            }
            val type = object : TypeToken<List<LocalReceipt>>() {}.type
            val list: List<LocalReceipt> = gson.fromJson(json, type) ?: emptyList()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Gagal membaca file arsip lokal: ${e.message}"))
        }
    }

    // CREATE: Simpan arsip struk baru ke local_receipts.json
    suspend fun saveReceipt(receipt: LocalReceipt): Result<LocalReceipt> = withContext(Dispatchers.IO) {
        try {
            val current = readAllReceipts().getOrElse { emptyList() }.toMutableList()
            val finalReceipt = receipt.copy(
                receiptId = receipt.receiptId.ifBlank { "rcp-${System.currentTimeMillis()}" },
                savedAt = nowIso()
            )
            current.add(0, finalReceipt)
            writeReceiptsAtomic(current)
            Result.success(finalReceipt)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Gagal menyimpan struk lokal: ${e.message}"))
        }
    }

    // UPDATE: Ubah catatan pada arsip struk lokal
    suspend fun updateReceiptNote(receiptId: String, newNote: String): Result<List<LocalReceipt>> =
        withContext(Dispatchers.IO) {
            try {
                val current = readAllReceipts().getOrElse { emptyList() }
                val updated = current.map { item ->
                    if (item.receiptId == receiptId) {
                        item.copy(note = newNote.trim(), savedAt = nowIso())
                    } else {
                        item
                    }
                }
                writeReceiptsAtomic(updated)
                Result.success(updated)
            } catch (e: Exception) {
                Result.failure(IllegalStateException("Gagal memperbarui catatan struk: ${e.message}"))
            }
        }

    // DELETE: Hapus arsip struk & file gambar lokal terkait
    suspend fun deleteReceipt(receiptId: String): Result<List<LocalReceipt>> =
        withContext(Dispatchers.IO) {
            try {
                val current = readAllReceipts().getOrElse { emptyList() }
                val target = current.find { it.receiptId == receiptId }
                target?.imageLocalPath?.let { path ->
                    val imgFile = File(path)
                    if (imgFile.exists()) imgFile.delete()
                }
                val updated = current.filterNot { it.receiptId == receiptId }
                writeReceiptsAtomic(updated)
                Result.success(updated)
            } catch (e: Exception) {
                Result.failure(IllegalStateException("Gagal menghapus arsip lokal: ${e.message}"))
            }
        }

    // SEARCH: Cari arsip struk lokal berdasarkan nama band, studio, tanggal, atau catatan
    suspend fun searchReceipts(query: String): Result<List<LocalReceipt>> =
        withContext(Dispatchers.IO) {
            val clean = query.trim()
            readAllReceipts().map { list ->
                if (clean.isEmpty()) list
                else list.filter { item ->
                    item.bandName.contains(clean, ignoreCase = true) ||
                            item.studioName.contains(clean, ignoreCase = true) ||
                            item.bookingDate.contains(clean, ignoreCase = true) ||
                            item.note.contains(clean, ignoreCase = true)
                }
            }
        }

    // Salin gambar bukti transfer dari Photo Picker / SAF ke penyimpanan internal aman
    suspend fun copyImageToLocal(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val mime = context.contentResolver.getType(uri) ?: ""
            if (mime.isNotBlank() && !mime.startsWith("image/")) {
                return@withContext Result.failure(
                    IllegalArgumentException("Format file tidak didukung. Pilih file gambar (JPG/PNG).")
                )
            }
            val destFile = File(imagesDir, "proof_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(
                IllegalStateException("File gambar tidak dapat dibuka atau izin akses ditolak.")
            )
            Result.success(destFile.absolutePath)
        } catch (e: SecurityException) {
            Result.failure(IllegalStateException("Izin akses file ditolak oleh sistem."))
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Gagal menyalin gambar lokal: ${e.message}"))
        }
    }

    private fun writeReceiptsAtomic(list: List<LocalReceipt>) {
        val tempFile = File(context.filesDir, "local_receipts.tmp")
        tempFile.writeText(gson.toJson(list), Charsets.UTF_8)
        if (receiptsFile.exists()) receiptsFile.delete()
        tempFile.renameTo(receiptsFile)
    }
}