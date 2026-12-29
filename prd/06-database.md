# Database (Room)
```mermaid
erDiagram
  users ||--o{ favorites : punya
  users ||--o{ cart_items : punya
  users ||--o{ orders : membuat
  users ||--o{ search_history : mencari
  categories ||--o{ products : berisi
  products ||--o{ product_images : punya
  products ||--o{ product_specs : punya
  products ||--o{ product_compatibilities : cocok
  compatibilities ||--o{ product_compatibilities : dipakai
  products ||--o{ favorites : disimpan
  products ||--o{ cart_items : dipilih
  orders ||--o{ order_items : berisi
```

| Tabel | Kolom |
|---|---|
| users | id PK, name, email UNIQUE, phone, passwordHash, passwordSalt, createdAt |
| categories | id PK, name, iconName |
| products | id PK, categoryId FK, name, brand, description, price, stock, createdAt, isRecommended |
| product_images | id PK, productId FK, assetName, sortOrder |
| product_specs | id PK, productId FK, label, value |
| compatibilities | id PK, name, type (CONNECTOR / DEVICE) |
| product_compatibilities | productId + compatibilityId (PK gabungan) |
| favorites | userId + productId (PK gabungan), createdAt |
| cart_items | userId + productId (PK gabungan), quantity |
| search_history | userId + keyword (PK gabungan), searchedAt |
| orders | id PK, userId FK, orderNumber UNIQUE, recipientName, recipientPhone, address, paymentMethod, status, total, createdAt |
| order_items | id PK, orderId FK, productId, productName, unitPrice, quantity |

## Aturan
- Uang disimpan sebagai `Long` rupiah.
- `order_items` menyimpan salinan nama dan harga agar riwayat tidak berubah.
- Status: DIPROSES, DIKIRIM, SELESAI, DIBATALKAN. Tanpa admin, pesanan baru tetap DIPROSES.
- Nomor pesanan: `AMB-YYYY-NNNN`.
- Kata sandi: PBKDF2WithHmacSHA1 dengan salt acak (tersedia sejak API 24). Jangan simpan teks asli.
- Sesi (`userId`) ada di DataStore, bukan di Room.
- Data contoh (7 kategori, sekitar 24 produk) diisi saat database pertama dibuat.
