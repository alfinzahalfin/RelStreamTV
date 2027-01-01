# RelStreamTV

RelStreamTV adalah aplikasi Android TV berbasis [Streamlah](https://github.com/Latrixz/streamlah). Gunakan remote untuk menjelajahi film dan serial, membaca sinopsis, serta melanjutkan tontonan.

**[Unduh APK terbaru](https://github.com/alfinzahalfin/RelStreamTV/releases/latest)**

## Instalasi

1. Pilih **universal** untuk TV dengan prosesor ARM jika Anda belum tahu apakah sistemnya 32-bit atau 64-bit. Untuk unduhan lebih kecil, pilih **armeabi-v7a** untuk ARM 32-bit atau **arm64-v8a** untuk ARM 64-bit.
2. Buka berkas APK dari pengelola berkas di Android TV. Jika diminta, izinkan instalasi untuk pengelola berkas yang Anda gunakan.
3. Buka RelStreamTV dan tambahkan sumber tepercaya melalui **Extensions**. Aplikasi tidak menyertakan media.

Mulai versi 1.5.3, paket Android memakai `com.relstream.tv`. Versi ini dipasang sebagai aplikasi terpisah dari Streamlah dan RelStreamTV 1.5.2. Data aplikasi lama tidak berpindah otomatis.

## Navigasi dan beranda

- Di **Settings → Appearance → Home → Navigation bar**, aktifkan **Top center navigation** untuk memindahkan menu ke tengah atas. Matikan opsi ini untuk memakai menu samping.
- Saat banner beranda aktif, sorot poster sebentar untuk membaca sinopsis jika sumber menyediakannya.

## Pengembangan

Gunakan JDK 21 dan Android SDK 37. Jalankan `./gradlew :androidApp:assembleTv` untuk membuat APK Android TV. Hasil build tersedia di `androidApp/build/outputs/apk/tv/`.

Lihat [panduan kontribusi](CONTRIBUTING.md), [kebijakan privasi](PRIVACY.md), dan [lisensi GPL-3.0](LICENSE). Terima kasih kepada pengembang Streamlah dan para kontributornya.
