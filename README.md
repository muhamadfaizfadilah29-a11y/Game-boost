# Game Boost

Starter project Android native menggunakan Kotlin + Jetpack Compose.

## Fitur versi 1.0
- Dashboard tema gelap dan hijau neon.
- Gaming Mode: menjaga layar tetap menyala selama mode aktif.
- Informasi RAM tersedia dan ruang penyimpanan tersedia.
- Daftar aplikasi yang dapat diluncurkan dan tombol untuk membukanya.
- Quick Refresh untuk memperbarui informasi.

## Batasan
Aplikasi Android biasa tidak dapat secara sah mengosongkan RAM aplikasi lain, menaikkan kemampuan hardware, atau menjamin FPS lebih tinggi. Game Boost tidak menggunakan akses root, tidak membunuh proses aplikasi lain, dan tidak menjanjikan peningkatan FPS.

## Cara membuka dan membuat APK
1. Ekstrak ZIP ini.
2. Buka Android Studio.
3. Pilih **Open** lalu pilih folder `GameBoost`.
4. Tunggu Gradle Sync selesai. Gunakan JDK 17 dan Android SDK 35.
5. Pilih **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. APK debug akan muncul di `app/build/outputs/apk/debug/app-debug.apk`.

## Upload ke GitHub
1. Buat repository baru bernama `Game-Boost`.
2. Upload seluruh isi folder project ini ke repository.
3. Jangan mengunggah file rahasia atau signing key.
