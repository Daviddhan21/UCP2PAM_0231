# TernakKU - Aplikasi Mobile Manajemen Peternakan (UCP 2 PAM 2026)

Aplikasi Android berbasis **Kotlin**, **Jetpack Compose**, **Navigation Compose**, dan arsitektur **MVVM** yang terintegrasi dengan RESTful API Node.js/Express + MySQL (`ternak-be`) menggunakan **JWT (Authentication & Authorization)**.

## Cara Menjalankan
1. Jalankan backend `ternak-be` secara lokal (pastikan MySQL aktif, dependencies terinstall via `npm install`, dan server berjalan misalnya di port `3000`).
2. Buka folder `TernakKU_Android` ini di **Android Studio**.
3. Sesuaikan `BASE_URL` dan nama *endpoint* / *field* JSON di:
   - `app/src/main/java/com/ternakku/app/data/remote/ApiConfig.kt` (`http://10.0.2.2:3000/` untuk Emulator Android)
   - `app/src/main/java/com/ternakku/app/data/remote/ApiService.kt`
   - `app/src/main/java/com/ternakku/app/data/model/AuthModels.kt`
   - `app/src/main/java/com/ternakku/app/data/model/KatalogModels.kt`
4. Sync Gradle lalu klik **Run** pada Emulator atau perangkat fisik.


## Setup & Run
- Base URL Emulator: http://10.0.2.2:3000/api/v1/
