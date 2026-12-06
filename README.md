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

## Panduan Struktur Commit GitHub (Minimal 15 Commit di `main` & 1 Commit di `backend`)
- Repo: `UCP2PAM_4NIMBELAKANG` (Public)
- Branch `backend`: Push source code `ternak-be` (minimal 1 commit).
- Branch `main`: Push source code `TernakKU_Android` secara bertahap (minimal 15 commit), contoh urutan:
  1. `chore: initial android project and gradle setup`
  2. `chore: add network and compose dependencies`
  3. `feat(theme): setup Material 3 color palette and typography`
  4. `feat(data): add TokenManager for JWT persistence`
  5. `feat(network): add AuthInterceptor and Retrofit ApiConfig`
  6. `feat(model): add Auth and Katalog DTO models`
  7. `feat(network): define ApiService endpoints for auth and CRUDS`
  8. `feat(repo): implement AuthRepository with error handling`
  9. `feat(repo): implement KatalogRepository for CRUDS operations`
  10. `feat(ui): add UiState sealed interface and common components`
  11. `feat(auth): implement AuthViewModel for login and register`
  12. `feat(auth): build LoginScreen and RegisterScreen UI`
  13. `feat(katalog): implement KatalogViewModel for CRUDS and search`
  14. `feat(katalog): build KatalogListScreen, DetailScreen, and FormScreen`
  15. `feat(nav): wire Navigation Compose graph and MainActivity`

## Setup & Run
- Base URL Emulator: http://10.0.2.2:3000/api/v1/
