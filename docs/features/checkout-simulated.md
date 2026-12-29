# Checkout Simulasi
Referensi: UC-13 | Halaman: P-11, P-12

## Tujuan
Membuat pesanan tanpa pembayaran nyata.

## Alur
1. Tampilkan semua item dan total
2. Isi penerima, ponsel, alamat
3. Pilih Transfer Bank, COD, atau E-Wallet (simulasi)
4. Buat pesanan dan tampilkan konfirmasi

## Aturan dan kondisi khusus
- Data wajib lengkap
- Dalam satu transaksi: cek stok, buat order dan item, kurangi stok, kosongkan keranjang
- Tombol dinonaktifkan saat diproses agar tidak ganda

## Data
- orders
- order_items
- cart_items
- products

## Selesai jika
- [ ] Gagal di tengah proses tidak meninggalkan data setengah jadi
- [ ] Back dari konfirmasi tidak kembali ke checkout
