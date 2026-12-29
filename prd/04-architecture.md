# Arsitektur
MVVM dengan satu modul `app`.

```
Screen (Compose) -> ViewModel (StateFlow) -> Repository -> DAO (Room) / DataStore
```

## Aturan
- Screen hanya menampilkan state dan mengirim event.
- ViewModel tidak mengakses DAO langsung.
- Data yang berubah dibaca sebagai `Flow`.
- Dependency dibuat di `AppContainer` (injeksi manual, tanpa Hilt).
- Operasi multi-tabel (checkout) wajib dalam satu transaksi.
- Semua query favorit, keranjang, dan pesanan difilter dengan `userId` dari sesi.
