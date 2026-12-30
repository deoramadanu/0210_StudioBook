# StudioBook

StudioBook adalah aplikasi Android berbasis Kotlin dan Jetpack Compose untuk mempermudah penyewaan ruangan studio musik, penyewaan alat musik tambahan, pengelolaan profil band, pengarsipan struk lokal, serta pelacakan (*tracking*) slot jadwal sesi latihan antara **User** dan **Admin**.

Repository ini digunakan untuk **Project Akhir Mata Kuliah Pengembangan Aplikasi Mobile (PAM) 2026** oleh **Alfilla Deo Ramadanu** (NIM: `20240140210`, Kelas B — Teknologi Informasi, Universitas Muhammadiyah Yogyakarta).

## Dokumen SRS & Repository Backend

- [SRS StudioBook (v1.0 Final) — Google Docs](https://docs.google.com/document/d/1cH5uK-r65YppjXJ3IA9fmv4UPfXlLdFj/edit?usp=sharing&ouid=103894771429013311323&rtpof=true&sd=true)
- [Backend REST API (`0210_API_StudioBook`) — GitHub](https://github.com/deoramadanu/0210_API_StudioBook)

Dokumen Software Requirement Specification (SRS) telah difinalisasi pada versi `v1.0` sesuai template mata kuliah dan Pedoman Project Akhir PAM 2026, mencakup seluruh kebutuhan fungsional (`REQ-01` s.d. `REQ-22`), 32 diagram visual (Arsitektur Sistem, Use Case Diagram dengan Register & Login terpisah, 28 Activity Diagram terpisah per aksi Auth & CRUDS, ERD Notasi Chen 6 entitas, dan RAT Skema Relasional Fisik), 7 tabel Kamus Data lengkap, serta Requirements Traceability Matrix (RTM).

## Ringkasan Proyek & Aturan Bisnis

- **Peran Pengguna (`USER` & `ADMIN`):** Pemisahan hak akses dan *role-based UI* untuk penyewa studio (`USER`) dan pengelola studio (`ADMIN`). Registrasi publik membuat akun `USER`, sedangkan akun `ADMIN` dikelola terkontrol dari sisi server/database.
- **5 Fitur CRUDS Penuh:** (1) Ruang Studio, (2) Alat Musik Tambahan, (3) Booking & Tracking Slot Jadwal, (4) Profil Band, dan (5) Arsip Struk & File Bukti Transfer Lokal (Non-Room).
- **Booking & Anti-Bentrok Spesifik:** Pengguna memilih studio, tanggal (`YYYY-MM-DD`, kompatibel `minSdk 24+`), slot jam, serta mengisi Nama Band (atau pilih cepat dari Profil Band), Nama Pemesan, dan centang konfirmasi transfer. Validasi anti-bentrok memeriksa kombinasi spesifik **`Studio + Tanggal + Jam/Slot`**, sehingga studio berbeda pada jam yang sama tetap dapat dipesan bila slotnya tersedia.
- **Pembayaran Transfer Non-Refundable:** Pembayaran transfer ke Admin bersifat *non-refundable* (hanya status `Pending` dan `Confirmed`, tanpa tombol pembatalan/refund sepihak dari User).
- **ACC Transfer Admin & Auto-Purge:** Admin dapat meng-ACC transfer (`Pending -> Confirmed`) dan menghapus jadwal. Jadwal yang sudah melewati batas tanggal dan jam selesai dibersihkan secara otomatis (*auto-purge*).

## Teknologi dan Arsitektur

- **Bahasa & UI:** Kotlin, Jetpack Compose murni (tanpa XML layout), dan Jetpack Navigation Compose (`Screen.kt` + `NavHost`).
- **Arsitektur:** MVVM (`StudioViewModel` & `StudioRepository`) dengan pengelolaan *state* reaktif menggunakan `StateFlow` dan Kotlin Coroutines.
- **Backend & Jaringan:** REST API berbasis HTTP/HTTPS & JSON menggunakan Retrofit, OkHttp, dan Gson (`ApiService.kt`, `RetrofitClient.kt`) dengan autentikasi JWT (*Access Token* & *Refresh Token*).
- **Database & Penyimpanan Lokal:** Basis data relasional/cloud (MySQL / PostgreSQL / Supabase — 6 tabel) melalui REST API, penyimpanan sesi/token melalui Preferences DataStore (`TokenManager.kt`), serta pengelolaan arsip file lokal perangkat (`LocalFileManager.kt` + Photo Picker + Coil) **tanpa Room Database**.
- **Target Lingkungan:** Android `minSdk 24+` (teruji pada emulator `HP NENEKKU API 37.2`).

## Struktur Proyek (`com.example.studiobook`)

    com.example.studiobook/
    ├── data/
    │   ├── local/        # TokenManager.kt (DataStore JWT), LocalFileManager.kt (File Storage Lokal Non-Room)
    │   ├── model/        # StudioModels.kt (User, Studio, Equipment, Band, Booking, LocalReceipt, AuthSession)
    │   ├── remote/       # ApiService.kt, RetrofitClient.kt (Retrofit + OkHttp)
    │   └── repository/   # StudioRepository.kt (Abstraksi akses data, 5 CRUDS, validasi anti-bentrok & auto-purge)
    ├── ui/
    │   ├── component/    # StudioCard.kt (Komponen kartu UI reusable: Stat, Studio, Equipment, Booking, Badge)
    │   ├── navigation/   # Screen.kt (Rute Navigation Compose)
    │   ├── screen/       # StudioScreen.kt, BandsScreen.kt (CRUDS 4), ReceiptsScreen.kt (CRUDS 5 File Lokal + Coil)
    │   └── theme/        # Color.kt, Theme.kt, Type.kt
    ├── viewmodel/        # StudioViewModel.kt (AndroidViewModel, StateFlow, 5 CRUDS & LocalFileManager)
    └── MainActivity.kt   # Entry point aplikasi Jetpack Compose

## Status Fitur (Sesuai SRS v1.0 & Pedoman PAM 2026)

| No | Kategori / Fitur Wajib | Status |
| :-: | :--- | :--- |
| 1 | Authentication (`Register` & `Login` terpisah, DataStore JWT, Auto-Refresh 401) | ✅ Selesai Penuh (Terhubung REST API MySQL, JWT Access/Refresh di DataStore, OkHttp 401 `TokenRefreshAuthenticator`, auto-login sesi) |
| 2 | Authorization (Role-Based UI `USER` & `ADMIN`) | ✅ Selesai Penuh (Sinkron dengan role JWT backend & middleware `requireAdmin`) |
| 3 | Navigasi & Routing (`Navigation Compose` + `NavHost` + `Screen.kt`) | ✅ Selesai Penuh (6 layar utama + 3 layar autentikasi + redirect otomatis sesi DataStore) |
| 4 | State Management (MVVM `StudioViewModel` + `StateFlow` + `StudioRepository`) | ✅ Selesai Penuh (Coroutines `Dispatchers.IO` & `viewModelScope` async penuh) |
| 5 | CRUDS 1 — Manajemen Ruang Studio (`studios`) | ✅ Selesai Penuh (Create, Read, Edit Detail/Toggle, Delete, Search terhubung MySQL) |
| 6 | CRUDS 2 — Manajemen Alat Musik Tambahan (`equipment`) | ✅ Selesai Penuh (Create, Read, Edit Tarif/Stok/Kategori, Delete, Search terhubung MySQL) |
| 7 | CRUDS 3 — Manajemen Booking, Anti-Bentrok, ACC & Auto-Purge (`bookings`) | ✅ Selesai Penuh (Create + pilih cepat Band, anti-bentrok 409, ACC Admin, Delete, Search, Auto-Purge server) |
| 8 | CRUDS 4 — Manajemen Profil Band (`bands`) | ✅ Selesai Penuh (`BandsScreen.kt` + integrasi form booking terhubung MySQL) |
| 9 | CRUDS 5 — File Storage Lokal (`LocalFileManager.kt` + `ReceiptsScreen.kt`, Non-Room) | ✅ Selesai Penuh (Simpan & baca `local_receipts.json`, salin foto Photo Picker, preview Coil, Edit catatan, Delete, Search) |
| 10 | Backend REST API (`0210_API_StudioBook`) + Database 6 Tabel | ✅ Selesai Penuh (Node.js Express + MySQL XAMPP 6 tabel + JWT + Seed di repo `0210_API_StudioBook`) |

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **StudioBook** yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 📅 Minggu 1 (22 November 2026 - 26 November 2026)
- **Inisialisasi & Setup Lingkungan Proyek** (`a6e65fc`, `35cf0bd`, `a084f2f`, `39804f4`, `29aaa6d`, `4eafbe1`, `f4e2898`, `d3c22b3`): Setup proyek Android Jetpack Compose murni, penyusunan struktur paket MVVM, penambahan izin `INTERNET` dan `ACCESS_NETWORK_STATE`, serta registrasi dependensi Navigation Compose, Lifecycle ViewModel, Retrofit, OkHttp, DataStore Preferences, Coil, dan Material Icons Extended.
- **Lapisan Model, Kontrak API & Penyimpanan Sesi** (`e0262a3`, `489b723`, `bce21ee`, `f31e882`): Implementasi data class utama (`User`, `Studio`, `Equipment`, `Booking`, `AuthSession`), antarmuka `ApiService`, konfigurasi `RetrofitClient` dengan auth & logging interceptor, serta `TokenManager` berbasis Preferences DataStore (non-Room).
- **UI Jetpack Compose & Logika Bisnis Inti** (`d249eb0`, `071e433`, `2d974f3`, `3754296`, `34d2a7c`, `283335b`, `ab34706`): Pembuatan komponen reusable `StudioCard`, `StudioRepository`, `StudioViewModel`, dan `StudioScreen` (Welcome, Login, Home, Studios, Bookings, Profile) lengkap dengan validasi anti-bentrok spesifik `Studio + Tanggal + Jam/Slot`, aturan transfer non-refundable, ACC Admin, dan auto-purge jadwal kadaluarsa.

### 📅 Minggu 2 (4 Desember 2026 - 6 Desember 2026)
- **Finalisasi SRS v1.0**: Penyelesaian 32 diagram visual (Arsitektur Sistem, Use Case Diagram dengan Register & Login terpisah, 28 Activity Diagram terpisah per aksi Auth & CRUDS, ERD Notasi Chen, RAT Skema Relasional Fisik), 7 tabel Kamus Data lengkap, dan RTM `REQ-01` s.d. `REQ-22`.
- **Penyelarasan Model, Kontrak API & DataStore** (`5024135`, `914df8a`, `129a7b5`): Penambahan model `Band` dan `LocalReceipt`, field `Equipment.category` dan detail booking di `StudioModels.kt`, penambahan endpoint CRUDS `/bands` dan `/auth/logout` di `ApiService.kt`, serta penyimpanan `userId` pada `TokenManager.kt`.
- **Implementasi File Storage Lokal Non-Room** (`fc191b8`): Pembuatan `LocalFileManager.kt` untuk operasi CRUDS arsip struk lokal (`local_receipts.json`) serta penyalinan gambar bukti transfer ke direktori internal `filesDir/receipt_images/` dengan penanganan error dan izin aman tanpa crash.
- **Migrasi Navigation Compose, Halaman Register & Dokumentasi** (`c2f3faf`, `c846587`, `b343ff6`, `b88a977`): Penambahan rute `Welcome`, `Login`, `Register`, `Bands`, dan `Receipts` di `Screen.kt`, penambahan alur registrasi pengguna dan state `userName` di `StudioViewModel.kt`, migrasi penuh navigasi di `StudioScreen.kt` ke `NavHost` + `rememberNavController()` disertai `RegisterScreen`, serta pembaruan `README.md` Weekly Progress.

### 📅 Minggu 3 (13 Desember 2026)
- **Logika 5 Fitur CRUDS & Integrasi File Lokal** (`24c56a3`, `e3ebf36`): Penambahan `updateStudio`, `updateEquipment` dengan kategori/stok, serta operasi CRUDS penuh `Band` di `StudioRepository.kt`; migrasi `StudioViewModel.kt` ke `AndroidViewModel` yang terhubung langsung ke `LocalFileManager` dan seluruh state pencarian 5 fitur CRUDS.
- **Peningkatan Komponen & 2 Layar CRUDS Baru** (`fd25b76`, `61f99d2`, `b5c3c22`): Peningkatan `EquipmentItemCard` di `StudioCard.kt` dengan kategori, status stok, dan aksi Edit/Hapus Admin; pembuatan `BandsScreen.kt` (CRUDS 4 Profil Band); serta pembuatan `ReceiptsScreen.kt` (CRUDS 5 File Storage Lokal dengan Photo Picker `PickVisualMedia`, pratinjau gambar lokal via Coil `AsyncImage`, dan fallback aman tanpa crash).
- **Integrasi Penuh 5 CRUDS & Rute `NavHost`** (`3698d73`, `0347a2e`): Penyambungan rute `Bands` dan `Receipts` ke `NavHost` di `StudioScreen.kt`, penambahan dialog Edit Studio, CRUDS Alat Musik lengkap, Search Booking, tombol `Simpan Struk` lokal pada kartu jadwal, chip pilih cepat Profil Band pada `BookingFormDialog`, serta pembaruan `README.md` Minggu 3.

### 📅 Minggu 4 (20 Desember 2026)
- **Pembangunan Backend REST API & Database MySQL 6 Tabel (`0210_API_StudioBook`)**: Penyelesaian repository backend Node.js Express + MySQL (XAMPP) sesuai Kamus Data & RAT SRS v1.0 lengkap dengan JWT Access/Refresh Token Rotation, seed akun Admin/User, anti-bentrok composite unique key (`409 Conflict`), dan server-side Auto-Purge.
- **Konfigurasi HTTP Lokal & Auto-Refresh Token JWT 401** (`f5b5d5c`, `5a86830`): Penambahan `android:usesCleartextTraffic="true"` pada `AndroidManifest.xml`, pengaturan `BASE_URL` emulator (`http://10.0.2.2:3000/api/`), serta implementasi OkHttp `TokenRefreshAuthenticator` pada `RetrofitClient.kt` untuk rotasi otomatis token saat HTTP `401 Unauthorized`.
- **Integrasi Penuh REST API & Sesi DataStore di Repository & ViewModel** (`abbcd46`, `bf787cd`): Migrasi `StudioRepository.kt` dari data simulasi ke panggilan Retrofit nyata (`Dispatchers.IO`) untuk Auth dan 4 CRUDS server + parser pesan error JSON; pembaruan `StudioViewModel.kt` untuk pemulihan sesi otomatis DataStore (`restoreSession`) dan callback async non-blocking.
- **Adaptasi UI Async, Indikator Loading & Auto-Login** (`2b189c6`, `e1e33ff`, `5880e33`): Penyesuaian callback async pada `BandsScreen.kt` dan `StudioScreen.kt`, penambahan status tombol loading pada Login/Register, `LaunchedEffect(isLoggedIn)` untuk navigasi otomatis saat sesi DataStore dipulihkan atau kedaluwarsa, serta pembaruan `README.md` Minggu 4.

### 📅 Minggu 5 (27 Desember 2026)
- **Sinkronisasi Manual Server MySQL & Penanganan Error API** (`1184901`, `6f5ed3f`, `45c147e`): Perbaikan propagasi pesan error REST API pada `StudioRepository.refreshAllData()`, penambahan state loading dan callback hasil sinkronisasi di `StudioViewModel.kt`, serta penambahan tombol **Refresh** di `TopAppBar` dan indikator `LinearProgressIndicator` pada `StudioScreen.kt`.
- **Pengujian Otomatis End-to-End Backend (`0210_API_StudioBook`)** (`6eba6c8`): Penambahan suite uji otomatis 17 skenario (`npm test` -> `scripts/test-api.js`) untuk verifikasi menyeluruh koneksi MySQL, Auth JWT, rotasi Refresh Token, 4 CRUDS server, anti-bentrok `409`, otorisasi Admin `403`, serta pembaruan `README.md` Minggu 5.

### 📅 Minggu 6 (30 Desember 2026) — Final UI Polish & Persiapan Demo
- **Tema Brand StudioBook (Midnight Stage Indigo & Amber Gold)** (`cbc6529`, `d7fc41e`): Penggantian palet default Material menjadi tema brand khusus StudioBook (mode terang kontras tinggi untuk presentasi proyektor dan mode gelap serasi) pada `Color.kt` dan `Theme.kt`.
- **Format Rupiah, Badge Status Semantik & Poles Layar Utama** (`4bfc9da`, `7f28192`, `9cd600a`, `914a682`): Penambahan helper `formatRupiah` (`Rp85.000`) dan warna badge status semantik (Hijau `Confirmed`/`Tersedia`, Amber `Pending`, Merah `Perawatan`/`Habis`) di `StudioCard.kt` & `ReceiptsScreen.kt`, peningkatan Hero Banner gradien di `HomeTab`, header branded pada `LoginScreen`/`RegisterScreen`, badge peran di `ProfileTab`, serta tombol CTA emas kontras tinggi pada `WelcomeScreen`.
- **Verifikasi Live Emulator, Interaktivitas & Validasi Ketat** (`89fc39a`, `8324c6c`, `07e0c39`, `38672ac`, `e5f9b9e`, `cc4eac7`, `f4f0ae5`, `ef4b303`): Pengaturan `BASE_URL` loopback (`http://127.0.0.1:3000/api/` via `adb reverse tcp:3000 tcp:3000`), penambahan klik langsung pada 4 kartu statistik Beranda, validasi input khusus angka untuk nomor telepon/kapasitas/harga/stok/total transfer, serta pemblokiran pemesanan untuk tanggal atau jam slot yang sudah lewat.
