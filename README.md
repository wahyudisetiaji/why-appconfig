# WHY AppConfig

Library Android untuk mempermudah manajemen Base URL dan pencatatan Exception (crash) secara lokal selama fase pengembangan. Library ini menggunakan pendekatan **No-Op** untuk build Release, sehingga kode debug tidak akan masuk ke produksi.

## Preview

| Menu Utama | Ganti Base URL | Log Exception |
| :---: | :---: | :---: |
| ![Home](art/why_home.png) | ![Base URL](art/why_base_url.png) | ![Exceptions](art/why_exception.png) |

| Detail Exception | Share Exception | Contoh Integrasi |
| :---: | :---: | :---: |
| ![Detail](art/why_exception_detail.png) | ![Share](art/why_exception_share.png) | ![Sample](art/why_sample.png) |

## Fitur Utama

- **Dynamic Base URL Switching**: Ganti Base URL aplikasi secara runtime tanpa perlu re-build.
- **Custom URL**: Masukkan URL kustom secara manual jika diperlukan.
- **Exception Logging**: Catat crash aplikasi secara lokal dan lihat stacktrace-nya langsung di dalam aplikasi.
- **Quick Access Notification**: Akses menu konfigurasi dengan cepat melalui notifikasi tray.
- **Production Safe (No-Op)**: Menggunakan modul kosong untuk build Release guna menjaga keamanan.
- **Android 8.0+ Support**: Mendukung API Level 26 hingga versi Android terbaru (Android 15 / API 35).

## Persyaratan
- `minSdk`: 26 (Android 8.0 Oreo)
- `compileSdk`: 35 (Android 15)
- `targetSdk`: 35 (Rekomendasi)

## Instalasi

### 1. Tambahkan JitPack ke Project Anda

Tambahkan repository JitPack di `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

### 2. Tambahkan Dependensi

Tambahkan dependensi di `build.gradle.kts` modul aplikasi Anda:

```kotlin
dependencies {
    // Gunakan SDK asli untuk build debug
    debugImplementation("com.github.wahyudisetiaji.why-appconfig:why-appconfig:1.0.0")
    
    // Gunakan SDK kosong (No-Op) untuk build release
    releaseImplementation("com.github.wahyudisetiaji.why-appconfig:why-appconfig-no-op:1.0.0")
}
```

## Penggunaan

### 1. Inisialisasi di Application Class

Panggil `AppConfig.init` dan `AppConfig.exceptionLog` di dalam method `onCreate()`:

```kotlin
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Daftar environment yang tersedia
        val envs = listOf(
            ModelDropdown("dev", "Development", "https://api-dev.why.co.id/"),
            ModelDropdown("uat", "Staging/UAT", "https://api-uat.why.co.id/"),
            ModelDropdown("prod", "Production", "https://api.why.co.id/")
        )
        
        // Inisialisasi SDK
        AppConfig.init(this, envs)
        
        // Aktifkan pencatatan crash (opsional)
        AppConfig.exceptionLog(this)
    }
}
```

### 2. Integrasi dengan Retrofit/OkHttp

Gunakan `AppConfig.baseURL` untuk mengambil URL yang aktif:

```kotlin
val retrofit = Retrofit.Builder()
    .baseUrl(AppConfig.baseURL(context, "https://api.why.co.id/"))
    .addConverterFactory(GsonConverterFactory.create())
    .build()
```

### 3. Membuka Menu SDK (Manual)

Selain melalui notifikasi, Anda juga bisa membuka menu SDK secara manual melalui Intent:

```kotlin
// Gunakan extension function atau AppConfig.launch
AppConfig.launch(context)
```

> **Catatan**: Untuk menampilkan notifikasi di Android 13+ (API 33+), pastikan aplikasi Anda sudah meminta izin `POST_NOTIFICATIONS`.

## Struktur Proyek

- `:why-appconfig`: Modul utama berisi semua logika dan UI.
- `:why-appconfig-no-op`: Modul stub untuk build release.
- `:why-sample`: Aplikasi contoh implementasi.

## Lisensi
MIT License
