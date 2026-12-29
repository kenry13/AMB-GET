# Setup Proyek sampai Push ke GitHub

## 1. Siapkan alat
- Android Studio stable terbaru (saat panduan ini dibuat: Rabbit 3, 2026.2.3)
- Git: cek dengan `git --version`
- Akun GitHub

## 2. Buat proyek
New Project > Phone and Tablet > **Empty Activity** (yang berlogo Compose).

| Isian | Nilai |
|---|---|
| Name | AmbGet |
| Package name | com.ambget.app |
| Minimum SDK | API 24 |
| Build configuration language | Kotlin DSL |

Tunggu Gradle sync selesai, lalu Run sekali sebelum mengubah apa pun.
Di `res/values/strings.xml` ubah `app_name` menjadi `AMB`GET`.

## 3. Tambah library
Di `gradle/libs.versions.toml`, **tambahkan** ke bagian yang sudah ada (jangan menimpa isi bawaan):

```toml
[versions]
ksp = "2.3.16"
room = "2.8.5"
navigation = "2.10.2"
lifecycle = "2.11.1"   # jika sudah ada lifecycle..., pakai satu versi saja
datastore = "1.3.0"

[libraries]
androidx-navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigation" }
androidx-lifecycle-viewmodel-compose = { module = "androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-lifecycle-runtime-compose = { module = "androidx.lifecycle:lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-room-runtime = { module = "androidx.room:room-runtime", version.ref = "room" }
androidx-room-ktx = { module = "androidx.room:room-ktx", version.ref = "room" }
androidx-room-compiler = { module = "androidx.room:room-compiler", version.ref = "room" }
androidx-datastore = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
androidx-material-icons = { module = "androidx.compose.material:material-icons-core" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

`build.gradle.kts` (root), di dalam `plugins`:
```kotlin
alias(libs.plugins.ksp) apply false
```

`app/build.gradle.kts`:
```kotlin
plugins {
    // biarkan plugin bawaan
    alias(libs.plugins.ksp)
}

dependencies {
    // biarkan dependency bawaan
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.material.icons)
}
```
Klik **Sync Now**, lalu Build.

Catatan:
- AGP 9 sudah punya Kotlin bawaan. Jangan menambahkan plugin `org.jetbrains.kotlin.android`.
- Jika error meminta `compileSdk` lebih tinggi, naikkan sesuai pesan dan unduh SDK-nya lewat SDK Manager.

## 4. Buat package
Klik kanan `com.ambget.app` > New > Package: `data.local`, `data.repository`, `data.session`, `di`, `ui.navigation`, `ui.components`, `ui.feature`.
Package kosong tidak ikut ter-commit; ini normal.

## 5. Masukkan docs dan prd
Ekstrak `ambget-docs.zip` ke folder root proyek (sejajar dengan `settings.gradle.kts`).
Di Android Studio, ganti tampilan **Android** menjadi **Project** agar folder terlihat.

## 6. Cek .gitignore
Pastikan ada:
```
.gradle/
build/
local.properties
.idea/
*.jks
*.keystore
```

## 7. Push ke GitHub
Di github.com buat repository `ambget` **tanpa** README, .gitignore, atau license.
Di Terminal Android Studio:

```bash
git init
git add .
git update-index --chmod=+x gradlew
git status        # pastikan local.properties dan build/ tidak ikut
git commit -m "chore: inisialisasi proyek AMBGET beserta docs dan prd"
git branch -M main
git remote add origin https://github.com/USERNAME/ambget.git
git push -u origin main
git checkout -b dev
git push -u origin dev
```
Jika diminta nama/email: `git config --global user.name "Nama"` dan `git config --global user.email "email@anda"`, lalu ulangi commit.

## 8. Undang anggota
Repository > Settings > Collaborators > Add people. Anggota lain:
```bash
git clone https://github.com/USERNAME/ambget.git
cd ambget
git checkout dev
```
