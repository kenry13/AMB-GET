# Peran dan Alur
| Peran | Hak akses | Diimplementasikan |
|---|---|---|
| Pembeli | Seluruh fitur belanja dan data miliknya | Ya |
| Admin | Kelola produk dan pesanan | Tidak (konsep saja) |

## Alur utama
```mermaid
flowchart TD
  S[Splash] --> C{Ada sesi?}
  C -- Tidak --> L[Login] <--> R[Registrasi]
  C -- Ya --> H[Beranda]
  L --> H
  H --> K[Kategori] --> P[Katalog]
  H --> Q[Pencarian] --> P
  P <--> F[Filter & Urutkan]
  P --> D[Detail Produk]
  H --> D
  D --> CT[Keranjang] --> CO[Checkout] --> OK[Konfirmasi] --> O[Riwayat]
```
Bottom navigation: Beranda, Kategori, Favorit, Keranjang, Profil.
