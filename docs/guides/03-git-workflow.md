# Alur Git
- `main`: versi stabil. `dev`: gabungan fitur. `feature/nama-fitur`: pekerjaan harian.

```bash
git checkout dev
git pull
git checkout -b feature/cart
git add .
git commit -m "feat(cart): tambah ubah jumlah"
git push -u origin feature/cart
```
Buat Pull Request ke `dev`; minimal satu anggota mereview. Awalan commit: `feat`, `fix`, `docs`, `chore`, `test`.
