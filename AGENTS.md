# AMB`GET - Panduan Agen / Pengembang

Ringkasan arsitektur, aturan kode, dan alur Git untuk proyek **AMB`GET** (Aplikasi Belanja Aksesori HP).

## 1. Arsitektur & Tech Stack
- **Pola Arsitektur:** MVVM (Model-View-ViewModel) dengan Repository Pattern.
- **Alur Data:** 
  `Screen (Jetpack Compose) -> ViewModel (StateFlow) -> Repository -> DAO (Room) / DataStore`
- **Tech Stack:**
  - Bahasa: Kotlin
  - UI: Jetpack Compose + Material 3
  - Navigasi: Navigation Compose
  - Database: Room 2.8.x dengan KSP
  - Sesi: DataStore Preferences
  - Async: Coroutines + Flow
  - Dependensi: Manual Dependency Injection melalui `AppContainer` (tanpa Hilt)

## 2. Aturan Kode & Pengembangan
- **UI & State:** Screen hanya menampilkan state dan mengirim event. ViewModel tidak mengakses DAO secara langsung. State perubahan dibaca sebagai `Flow`.
- **Database & Transaksi:** 
  - Operasi multi-tabel (seperti proses checkout) wajib dijalankan dalam satu transaksi database.
  - Semua query untuk data privat (favorit, keranjang, riwayat pesanan) wajib difilter menggunakan `userId` dari sesi aktif.
- **Komponen Bersama:** Gunakan kembali komponen standar seperti `ProductCard`, `EmptyState`, dan `ErrorState`. Gambar produk disimpan secara lokal di `drawable`.

## 3. Alur Git (Git Workflow)
- **Branch Strategy:**
  - `main`: Versi stabil / production.
  - `dev`: Cabang integrasi pengembangan fitur.
  - `feature/nama-fitur`: Cabang pengerjaan tugas/fitur harian (contoh: `feature/cart`, `feature/auth`).
- **Commit Message Conventions:**
  Gunakan awalan commit yang konsisten:
  - `feat`: Penambahan fitur baru
  - `fix`: Perbaikan bug
  - `docs`: Perubahan dokumentasi
  - `chore`: Konfigurasi, setup, atau tugas pemeliharaan
  - `test`: Penambahan atau perbaikan pengujian
- **Pull Request:** 
  - Buat PR dari `feature/*` ke `dev`.
  - Minimal memerlukan 1 review dari anggota tim sebelum merge.

## 4. Prioritas Dokumen & Desain
- Baca `prd/` dan `design-system.md` sebelum coding.
- Jika skill atau mockup bertentangan dengan `prd/` atau `design-system.md`, ikuti dokumen proyek.
