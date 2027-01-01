# Dunia Kita

Dunia Kita adalah aplikasi Android native untuk membuat ruang privat bersama teman atau keluarga. Tahap awal menggunakan Kotlin dan Jetpack Compose.

## Fitur awal
- Beranda dengan ringkasan ruang, akses cepat, dan check-in suasana hati harian yang disimpan lokal.
- Navigasi bawah dengan status tab yang dapat diakses dan tombol Kembali Android menuju Beranda.
- Tab Peta OpenStreetMap, Ruang, Kenangan, Profil, catatan harian, agenda, serta tanggal spesial.
- Desain sederhana dengan Material 3.
- Struktur siap dikembangkan untuk autentikasi dan backend.

Check-in suasana hati, profil, catatan, agenda, dan kenangan pada fondasi ini disimpan di perangkat. Belum ada akun atau sinkronisasi cloud antarperangkat.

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

## Peta OpenStreetMap
Peta memakai halaman embed OpenStreetMap langsung di WebView, tanpa Google Maps API key atau library peta pihak ketiga. Peta mendukung geser dan zoom, serta menampilkan penanda ketika lokasi perangkat diizinkan. Atribusi © OpenStreetMap contributors ditampilkan pada peta. WebView menggunakan cache standar dan User-Agent aplikasi; tidak mengirim Referer dari halaman native, tidak mengunduh tile massal, serta tidak menyediakan mode offline. Layanan tile publik gratis ini best-effort dan memiliki kapasitas serta kebijakan penggunaan.

## Antarmuka
Tampilan menggunakan palet putih, abu-abu, dan arang dengan ukuran teks yang diperbesar, navigasi bawah tetap, serta halaman Kenangan yang menampilkan satu keadaan kosong yang jelas sebelum foto ditambahkan.

## Catatan
Versi ini adalah fondasi UI. Data masih contoh lokal dan belum tersambung ke server, akun, sinkronisasi, chat real-time, upload foto, atau pet bersama lintas perangkat. Fitur berbagi apa pun yang sensitif harus bersifat opsional, transparan, dan berdasarkan persetujuan semua pihak.
