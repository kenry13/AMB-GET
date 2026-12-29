# Pengujian
| Skenario | Hasil diharapkan |
|---|---|
| Daftar dengan email yang sama | Ditolak |
| Login sandi salah | Pesan error |
| Tambah melebihi stok | Dibatasi |
| Filter tanpa hasil | Empty state dan reset |
| Checkout data kosong | Tetap di halaman, ada pesan |
| Checkout berhasil | Keranjang kosong, stok berkurang, riwayat bertambah |
| Login akun lain | Data akun sebelumnya tidak terlihat |

Unit test untuk validasi dan hitung total; instrumented test untuk DAO checkout.
