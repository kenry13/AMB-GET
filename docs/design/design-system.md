# Desain Sistem AMB`GET

Dokumen ini mendefinisikan palet warna resmi dan acuan desain antarmuka untuk aplikasi AMB`GET.

## Palet Warna
- **Primary:** `#14213D`
- **Accent:** `#FCA311` *(Catatan: Teks di atas warna accent wajib menggunakan warna Primary `#14213D` untuk kontras yang baik)*
- **Background:** `#F7F8FA`
- **Surface:** `#FFFFFF`
- **Text:** `#1A1A1A`
- **Text Secondary:** `#5F6673`
- **Error:** `#B3261E`
- **Success:** `#2E7D32`

## Acuan Desain (Mockup)
| Mockup | Folder | Dipakai untuk |
|---|---|---|
| Hi-fi (P-01 s.d. P-16) | `docs/design/mockup/hi-fi/` | Acuan utama tampilan: tata letak, hierarki, jarak, ukuran relatif, ikon, dan gaya komponen |
| Low-fi (P-01 s.d. P-15) | `docs/design/mockup/low-fi/` | Hanya struktur halaman dan alur navigasi, **bukan** warna atau styling |

Jika terjadi pertentangan, urutan yang diikuti: `prd/` dan dokumen ini, lalu hi-fi, lalu low-fi.

Warna selalu mengikuti palet di atas (lewat `ui/theme`) dan standar Material 3. Sebelum mengerjakan sebuah halaman, buka mockup hi-fi halaman tersebut.

## Responsif
- Mockup bukan ukuran piksel tetap. Gunakan `dp` untuk ukuran dan `sp` untuk teks; hindari lebar tetap untuk teks dan tombol.
- Teks memakai `MaterialTheme.typography`. Jangan mengunci atau mengabaikan pengaturan ukuran font perangkat.
- Judul app bar maksimal 1 baris. Jika ruang tidak cukup, pindahkan aksi ke baris di bawahnya.
- Uji di layar kecil (lebar 360dp) dan besar, dengan skala font 1.0 dan 1.3.

## Transisi Navigasi
- Maju: halaman baru masuk dari kanan, halaman lama keluar ke kiri.
- Kembali (tombol maupun gestur): halaman aktif keluar ke kanan, halaman sebelumnya masuk dari kiri. Tanpa efek mengecil.
- Perpindahan antar tab bottom navigation cukup fade.