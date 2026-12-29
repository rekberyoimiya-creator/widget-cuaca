# Handoff: Widget Cuaca

Kondisi per 29 Desember 2026, rilis **v1.0.15** (build hijau).

## Pengguna dan cara kerja

- Berbahasa Indonesia, hanya memakai HP. Semua build lewat GitHub Actions, APK diunduh dari Releases.
- Kirim tautan APK setelah setiap perubahan. Jawaban singkat lebih disukai.
- Repo **publik**: kode, gambar mascot, dan APK bisa diunduh siapa saja.

## Yang ada sekarang

| Bagian | Isi |
|---|---|
| Aplikasi | Langit WebGL (`assets/sky.html`) di WebView, mascot bergerak naik-turun, suhu, detail, tombol izin, pasang widget, dan unduh pembaruan |
| Widget (Glance) | Latar putih, ikon cuaca bergerak di samping suhu (kiri), mascot (kanan), tombol segarkan |
| Lokasi | GPS akurasi tinggi bila diizinkan; nama "Desa, Kecamatan" dari Geocoder Android |
| Data | Open-Meteo, diperbarui tiap ±15 menit lewat WorkManager |

Semua kode Kotlin ada di `app/src/main/java/com/rekberyoimiya/widgetcuaca/`:

- `Sky.kt`: logika murni (kondisi, fase waktu, pilihan mascot, nama desa, kunci langit), diuji di `SkyTest.kt`
- `MainActivity.kt`: layar aplikasi (dibangun dengan kode, tanpa XML layout)
- `WeatherWidget.kt`: widget dan receiver
- `WeatherWorker.kt`, `Locator.kt`, `OpenMeteo.kt`, `Store.kt`: ambil, cari lokasi, simpan
- `Looks.kt`: animasi ikon widget; `Scene.kt`: gambar mascot

## Build dan rilis

- Setiap push ke `main` menjalankan tes, `assembleRelease` (R8, tanpa pengacakan nama), lalu membuat Release `v1.0.<nomor run>`.
- Tanda tangan memakai secret `KEYSTORE_B64` (PKCS12, alias `app`). Tanpa secret itu APK tidak diterbitkan.
- **Jangan ganti kuncinya**: APK baru tidak akan bisa menimpa yang lama. Berkasnya disimpan pengguna, tidak ada di repo.
- APK sebelum v1.0.5 ditandatangani kunci lain dan harus dihapus dulu sebelum memasang versi baru.
- Di sesi Claude, Android SDK tidak bisa diunduh, jadi kompilasi hanya bisa dicek lewat Actions.

## Belum diverifikasi di HP

- Kelancaran dan panas shader langit (30 fps, resolusi 0,55). Baru dirender di komputer.
- Tata letak widget setelah ikon dipindah ke kiri, terutama di ukuran kecil.
- R8: buka aplikasi, tombol segarkan di widget, dan widget tetap tampil.
- Nama desa di lokasi pengguna, tombol unduh pembaruan, pembaruan lokasi latar belakang.

## Batasan yang perlu diingat

- Widget tidak bisa menjalankan WebView atau shader; animasinya hanya AnimatedVectorDrawable di `ProgressBar`.
- Angka cuaca Open-Meteo berlaku untuk area beberapa kilometer, bukan per desa.

## Langkah berikutnya

1. Tunggu screenshot dan laporan pengguna untuk v1.0.15.
2. Jika shader berat: turunkan `STEPS` atau skala di `sky.html`, atau ganti dengan gambar diam.
3. Pernah ditawarkan, belum diminta: potongan langit sebagai latar widget, ramalan per jam.
4. `README.md` masih menyebut warna latar lama; perlu diperbarui.
