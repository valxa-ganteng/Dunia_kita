# Dunia Kita

Dunia Kita adalah aplikasi Android native untuk membuat ruang privat bersama teman atau keluarga. Tahap awal menggunakan Kotlin dan Jetpack Compose.

## Fitur awal
- Beranda dengan ringkasan ruang bersama.
- Tab Kenangan, Pet Virtual, dan Tanggal Spesial (tampilan awal).
- Desain sederhana dengan Material 3.
- Struktur siap dikembangkan untuk autentikasi dan backend.

## Teknologi
- Kotlin
- Android Gradle Plugin 8.7.3
- Jetpack Compose
- Material 3
- JDK 17
- Gradle 8.9

## Build APK
Workflow GitHub Actions berjalan setiap push ke branch `main` atau melalui **Actions → Build Dunia Kita APK → Run workflow**.

Setelah workflow berhasil:
1. Buka tab **Actions**.
2. Pilih workflow **Build Dunia Kita APK**.
3. Buka run yang berhasil.
4. Unduh artifact **Dunia-Kita-debug-apk**.

Build lokal (dengan Gradle 8.9 dan Android SDK 35):
```bash
gradle assembleDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

## Google Maps Embed API
Tab Peta memakai Google Maps Embed API di dalam iframe saat API key tersedia. Aktifkan **Maps Embed API** pada project Google Cloud, buat API key khusus untuk API tersebut, lalu tambahkan repository Actions secret bernama `GOOGLE_MAPS_EMBED_API_KEY`. Batasi key hanya untuk Maps Embed API. Tanpa key, aplikasi sementara menampilkan OpenStreetMap supaya tab Peta tidak kosong.

Untuk build lokal, set environment variable `GOOGLE_MAPS_EMBED_API_KEY` atau gunakan `-PGOOGLE_MAPS_EMBED_API_KEY=...`. Jangan commit API key ke source code.

## Catatan
Versi ini adalah fondasi UI. Data masih contoh lokal dan belum tersambung ke server, akun, sinkronisasi, chat real-time, upload foto, atau pet bersama lintas perangkat. Fitur berbagi apa pun yang sensitif harus bersifat opsional, transparan, dan berdasarkan persetujuan semua pihak.
