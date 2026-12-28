# Widget Cuaca

Widget cuaca Android (Kotlin, Glance). Lokasi dari GPS, data dari [Open-Meteo](https://open-meteo.com/).
Warna latar mengikuti cuaca dan waktu (fajar, siang, senja, malam), dengan animasi ringan.

## Pasang dari HP

1. Buka tab **Releases** di repo ini, unduh `widget-cuaca.apk`.
2. Buka file itu, izinkan pemasangan dari sumber tidak dikenal jika diminta.
3. Buka aplikasi **Widget Cuaca**, ikuti tombol putih (izin lokasi, "Izinkan sepanjang waktu", pasang widget).
4. Tekan lama layar utama → **Widget** → **Widget Cuaca**.

## Catatan

- Data diperbarui sekitar tiap 15 menit; penghemat baterai bisa menundanya. Tombol segarkan memperbarui manual.
- Aplikasi menampilkan tombol **Unduh pembaruan** jika ada rilis baru.
- APK hanya diterbitkan jika secret `KEYSTORE_B64` (kunci tanda tangan) sudah diisi di **Settings → Secrets and variables → Actions**.
