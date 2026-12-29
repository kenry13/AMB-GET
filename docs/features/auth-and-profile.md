# Auth dan Profil
Referensi: UC-01, UC-02, UC-15 | Halaman: P-01, P-02, P-03, P-15

## Tujuan
Pengguna bisa daftar, masuk, melihat akun, dan keluar.

## Alur
1. Splash memeriksa sesi
2. Registrasi lalu kembali ke login
3. Login menyimpan userId
4. Profil menampilkan data; Keluar memakai dialog konfirmasi

## Aturan dan kondisi khusus
- Semua kolom wajib; format email valid; konfirmasi sandi sama
- Email duplikat ditolak
- Lupa sandi dan Pengaturan Akun tidak ditampilkan

## Data
- users
- DataStore: userId

## Selesai jika
- [ ] Sesi bertahan setelah aplikasi ditutup
- [ ] Setelah keluar, tombol back tidak kembali ke Beranda
