# StudioBook

StudioBook adalah aplikasi Android berbasis Kotlin dan Jetpack Compose untuk mempermudah penyewaan ruangan studio musik, penyewaan alat musik tambahan, pengelolaan profil band, pengarsipan struk lokal, serta pelacakan (*tracking*) slot jadwal sesi latihan antara **User** dan **Admin**.

Repository ini digunakan untuk **Project Akhir Mata Kuliah Pengembangan Aplikasi Mobile (PAM) 2026** oleh **Alfilla Deo Ramadanu** (NIM: `20240140210`, Kelas B — Teknologi Informasi, Universitas Muhammadiyah Yogyakarta).

## Dokumen SRS

- [SRS StudioBook (v1.0 Final) — Google Docs](https://docs.google.com/document/d/1cH5uK-r65YppjXJ3IA9fmv4UPfXlLdFj/edit?usp=sharing&ouid=103894771429013311323&rtpof=true&sd=true)

Dokumen Software Requirement Specification (SRS) telah difinalisasi pada versi `v1.0` sesuai template mata kuliah dan Pedoman Project Akhir PAM 2026, mencakup seluruh kebutuhan fungsional (`REQ-01` s.d. `REQ-22`), 32 diagram visual (Arsitektur Sistem, Use Case Diagram dengan Register & Login terpisah, 28 Activity Diagram terpisah per aksi Auth & CRUDS, ERD Notasi Chen 6 entitas, dan RAT Skema Relasional Fisik), 7 tabel Kamus Data lengkap, serta Requirements Traceability Matrix (RTM).

## Ringkasan Proyek & Aturan Bisnis

- **Peran Pengguna (`USER` & `ADMIN`):** Pemisahan hak akses dan *role-based UI* untuk penyewa studio (`USER`) dan pengelola studio (`ADMIN`). Registrasi publik membuat akun `USER`, sedangkan akun `ADMIN` dikelola terkontrol dari sisi server/database.
- **5 Fitur CRUDS Penuh:** (1) Ruang Studio, (2) Alat Musik Tambahan, (3) Booking & Tracking Slot Jadwal, (4) Profil Band, dan (5) Arsip Struk & File Bukti Transfer Lokal (Non-Room).
- **Booking & Anti-Bentrok Spesifik:** Pengguna memilih studio, tanggal (`YYYY-MM-DD`, kompatibel `minSdk 24+`), slot jam, serta mengisi Nama Band, Nama Pemesan, dan centang konfirmasi transfer. Validasi anti-bentrok memeriksa kombinasi spesifik **`Studio + Tanggal + Jam/Slot`**, sehingga studio berbeda pada jam yang sama tetap dapat dipesan bila slotnya tersedia.
- **Pembayaran Transfer Non-Refundable:** Pembayaran transfer ke Admin bersifat *non-refundable* (hanya status `Pending` dan `Confirmed`, tanpa tombol pembatalan/refund sepihak dari User).
- **ACC Transfer Admin & Auto-Purge:** Admin dapat meng-ACC transfer (`Pending -> Confirmed`) dan menghapus jadwal. Jadwal yang sudah melewati batas tanggal dan jam selesai dibersihkan secara otomatis (*auto-purge*).

## Teknologi dan Arsitektur

- **Bahasa & UI:** Kotlin, Jetpack Compose murni (tanpa XML layout), dan Jetpack Navigation Compose (`Screen.kt` + `NavHost`).
- **Arsitektur:** MVVM (`StudioViewModel` & `StudioRepository`) dengan pengelolaan *state* reaktif menggunakan `StateFlow` dan Kotlin Coroutines.
- **Backend & Jaringan:** REST API berbasis HTTP/HTTPS & JSON menggunakan Retrofit, OkHttp, dan Gson (`ApiService.kt`, `RetrofitClient.kt`) dengan autentikasi JWT (*Access Token* & *Refresh Token*).
- **Database & Penyimpanan Lokal:** Basis data relasional/cloud (MySQL / PostgreSQL / Supabase — 6 tabel) melalui REST API, penyimpanan sesi/token melalui Preferences DataStore (`TokenManager.kt`), serta pengelolaan arsip file lokal perangkat (`LocalFileManager.kt` + Coil) **tanpa Room Database**.
- **Target Lingkungan:** Android `minSdk 24+` (teruji pada emulator `HP NENEKKU API 37.2`).

## Struktur Proyek (`com.example.studiobook`)

    com.example.studiobook/
    ├── data/
    │   ├── local/        # TokenManager.kt (DataStore JWT), LocalFileManager.kt (File Storage Lokal Non-Room)
    │   ├── model/        # StudioModels.kt (User, Studio, Equipment, Band, Booking, LocalReceipt, AuthSession)
    │   ├── remote/       # ApiService.kt, RetrofitClient.kt (Retrofit + OkHttp)
    │   └── repository/   # StudioRepository.kt (Abstraksi akses data, validasi anti-bentrok & auto-purge)
    ├── ui/
    │   ├── component/    # StudioCard.kt (Komponen kartu UI reusable)
    │   ├── navigation/   # Screen.kt (Rute Navigation Compose)
    │   ├── screen/       # StudioScreen.kt (NavHost, Welcome, Login, Register, Home, Studios, Bookings, Profile)
    │   └── theme/        # Color.kt, Theme.kt, Type.kt
    ├── viewmodel/        # StudioViewModel.kt (StateFlow, register/login, booking & manajemen data)
    └── MainActivity.kt   # Entry point aplikasi Jetpack Compose

## Status Fitur (Sesuai SRS v1.0 & Pedoman PAM 2026)

| No | Kategori / Fitur Wajib | Status |
| :-: | :--- | :--- |
| 1 | Authentication (`Register` & `Login` terpisah, DataStore JWT, Auto-Refresh 401) | 🔄 In Progress (`RegisterScreen`, `LoginScreen`, `TokenManager` selesai; menunggu integrasi API & Refresh 401) |
| 2 | Authorization (Role-Based UI `USER` & `ADMIN`) | ✅ Berjalan di UI (akan disinkronkan dengan role JWT backend) |
| 3 | Navigasi & Routing (`Navigation Compose` + `NavHost` + `Screen.kt`) | ✅ Selesai |
| 4 | State Management (MVVM `StudioViewModel` + `StateFlow` + `StudioRepository`) | ✅ Selesai |
| 5 | CRUDS 1 — Manajemen Ruang Studio (`studios`) | 🔄 In Progress (Create, Read, Toggle, Delete, Search jalan; tambah Edit detail & koneksi API) |
| 6 | CRUDS 2 — Manajemen Alat Musik Tambahan (`equipment`) | 🔄 In Progress (Model & API siap; melengkapi form Create/Update/Delete/Search di UI) |
| 7 | CRUDS 3 — Manajemen Booking, Anti-Bentrok, ACC & Auto-Purge (`bookings`) | 🔄 In Progress (Form, anti-bentrok, ACC, hapus & auto-purge jalan; tambah Search & koneksi API) |
| 8 | CRUDS 4 — Manajemen Profil Band (`bands`) | 🔄 In Progress (Model `Band` & kontrak API `/bands` siap; melengkapi layar UI & backend) |
| 9 | CRUDS 5 — File Storage Lokal (`LocalFileManager.kt`, Non-Room) | 🔄 In Progress (`LocalFileManager` CRUDS JSON + salin gambar selesai; melengkapi layar Arsip & Coil) |
| 10 | Backend REST API (`0210_API_StudioBook`) + Database 6 Tabel | ⏳ Tahap Selanjutnya |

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
- **Migrasi Navigation Compose & Halaman Register** (`c2f3faf`, `c846587`, `b343ff6`): Penambahan rute `Welcome`, `Login`, `Register`, `Bands`, dan `Receipts` di `Screen.kt`, penambahan alur registrasi pengguna dan state `userName` di `StudioViewModel.kt`, serta migrasi penuh navigasi di `StudioScreen.kt` ke `NavHost` + `rememberNavController()` disertai `RegisterScreen`, default tanggal dinamis, dan scroll dialog booking.
