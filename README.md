# RuangPasar

Mobile Repository Project Akhir PAM 2026, NIM 0234.

RuangPasar adalah aplikasi mobile Android bertema Keuangan yang berfokus pada literasi pasar modal dan aset digital bagi mahasiswa dan investor pemula di Indonesia. Aplikasi dibangun dengan Kotlin dan Jetpack Compose.

- Dokumen SRS: [docs/RuangPasar_SRS_0234.pdf](docs/RuangPasar_SRS_0234.pdf) (versi 0.2)
- API Repository (backend Express.js): https://github.com/Ikhlas234/0234_API_RuangPasar

## Cara Menjalankan

Kebutuhan: Android Studio dan emulator atau HP dengan Android 8.0 (API 26) ke atas.

1. Jalankan backend lebih dulu (lihat README [API Repository](https://github.com/Ikhlas234/0234_API_RuangPasar)).
2. Buka folder proyek ini di Android Studio, lalu tunggu Gradle Sync selesai.
3. Pilih emulator, lalu tekan Run.
4. Masuk dengan salah satu akun demo di bawah.

## Konfigurasi

- **BASE_URL** diatur di `app/build.gradle.kts` (`buildConfigField "BASE_URL"`). Nilai bawaan `http://10.0.2.2:3000/api/` untuk emulator, karena `10.0.2.2` adalah alamat laptop yang menjalankan backend.
- Untuk HP fisik di jaringan lokal yang sama, ganti BASE_URL dengan alamat IP laptop (misalnya `http://192.168.1.10:3000/api/`) dan tambahkan alamat itu di `app/src/main/res/xml/network_security_config.xml`.

## Akun Demo

| Peran | Email | Kata sandi |
|---|---|---|
| ADMIN | nadia.redaksi@mail.com | Redaksi2026 |
| USER | dimas.pratama@mail.com | Pembaca2026 |
| USER | rina.lestari@mail.com | Pembaca2026 |

Akun di atas berasal dari `seed.sql` di API Repository. Masuk dengan Google memakai akun Gmail pengguna sendiri (khusus USER).

## Status Fitur

| No | Fitur (SRS) | Status |
|---|---|---|
| 3.1 | Autentikasi JWT, Google Sign-In & Otorisasi Peran | Selesai: Splash, Login, Daftar Akun, Pilih Minat, Masuk dengan Google, token terenkripsi, masuk otomatis, pembaruan token, sesi berakhir, dan Logout |
| 3.2 | Manajemen Berita Pasar (Beranda & Jelajahi) | Selesai: Beranda, Jelajahi, Detail Berita, serta tulis, edit, dan hapus berita oleh ADMIN |
| 3.3 | Manajemen Jurnal Analisis & Intel Pasar | Selesai: tab Jurnal, Detail Jurnal, serta tulis, edit, dan hapus jurnal oleh ADMIN |
| 3.4 | Koleksi Bookmark & Catatan Belajar | Selesai: bookmark dengan catatan, Koleksi Tersimpan, pencarian, edit catatan, ekspor, dan hapus |
| 3.5 | Asisten Alya AI & Riwayat Analisis | Selesai: layar Alya AI (sudah diuji dengan Claude asli), gaya jawaban Ringkas atau Detail, Riwayat AI, edit, ekspor, dan hapus |
| 3.6 | Ringkasan File Lokal (.pdf / .txt) | Selesai: ekspor PDF dan TXT, tab File Lokal (cari, ganti nama, hapus), dan pembaca file tanpa internet |
| 3.7 | Profil Pengguna, Keamanan & Preferensi | Selesai: Profil, Edit Profil, Ubah Kata Sandi, Kunci Aplikasi Biometrik, Hapus Akun, Alert Berita dan riwayat Notifikasi, Tema (Gelap, Terang, Ikuti Sistem), Bahasa (Indonesia, English), gaya jawaban Alya, dan Pusat Bantuan |
| 3.8 | Pembaruan Konten Real-Time (WebSocket) | Selesai: berita dan jurnal yang ditulis, disunting, atau dihapus ADMIN langsung tampil di Beranda, Jelajahi, Jurnal, dan Detail, dengan sambung ulang otomatis dan cadangan REST API |

## Hasil Pengujian

Kinerja (SRS 5.1) diukur di emulator Pixel 10 Pro Fold dengan backend di laptop dan database cloud, saat jaringan normal.

| Kode | Yang diukur | Batas SRS | Hasil |
|---|---|---|---|
| PERF-1 | Memuat daftar 20 berita atau jurnal | 2 detik | 1,1–1,4 detik |
| PERF-2 | Memuat detail berita, jurnal, atau koleksi | 1,5 detik | 0,25–0,90 detik |
| PERF-4 | Ekspor PDF dan TXT | 3 detik dan 1 detik | 0,15 detik |
| PERF-5 | Membuka file lokal | 1 detik | 0,25–0,27 detik |
| PERF-6 | Membuka aplikasi sampai layar pertama tampil | 3 detik | 0,82–0,93 detik |
| PERF-9 | Perubahan oleh ADMIN tampil di aplikasi lain | 2 detik | 0,44–0,73 detik |

- Target sentuh minimal 48 dp (SRS 5.4) terpenuhi di 38 layar dan dialog yang diperiksa.
- 80 unit test lulus. Jalankan dengan `./gradlew testDebugUnitTest`.

## Sumber Gambar

Foto berita dan sampul jurnal pada data demo berasal dari [Unsplash](https://unsplash.com/license). Nama fotografernya tercatat di `seed.sql` pada API Repository.

## Progress Mingguan (Weekly Progress)

Berikut linimasa pengembangan RuangPasar berdasarkan riwayat commit repository ini. Progres pasangannya ada di [0234_API_RuangPasar](https://github.com/Ikhlas234/0234_API_RuangPasar#progress-mingguan-weekly-progress).

### 📅 Minggu 1 / Pertemuan 12 (30 November – 6 Desember 2026)

- **Dokumen SRS** ([`7d2568a`](https://github.com/Ikhlas234/0234_RuangPasar/commit/7d2568a)): SRS RuangPasar versi 0.2 di folder `docs`.
- **Inisialisasi Repository** ([`7195b76`](https://github.com/Ikhlas234/0234_RuangPasar/commit/7195b76)): README berisi deskripsi proyek dan status fitur.
- **Pembaruan README** ([`0b9c981`](https://github.com/Ikhlas234/0234_RuangPasar/commit/0b9c981)): progres minggu 1.

### 📅 Minggu 2 / Pertemuan 13 (7 – 13 Desember 2026)

Pekerjaan minggu ini ada di [API Repository](https://github.com/Ikhlas234/0234_API_RuangPasar), karena aplikasi membutuhkan backend lebih dulu:

- **Skema Database** ([`e6815e4`](https://github.com/Ikhlas234/0234_API_RuangPasar/commit/e6815e4)): tabel PostgreSQL dan data awal.
- **Kerangka Backend** ([`205509b`](https://github.com/Ikhlas234/0234_API_RuangPasar/commit/205509b)): server Express dan koneksi ke database cloud.
- **Autentikasi & Otorisasi** ([`39a625b`](https://github.com/Ikhlas234/0234_API_RuangPasar/commit/39a625b)): register, login, login Google, dan pembatasan peran yang dipakai aplikasi mulai minggu 3.

### 📅 Minggu 3 / Pertemuan 14 (14 – 20 Desember 2026)

- **Kerangka Aplikasi & Login Google** ([`fc1f906`](https://github.com/Ikhlas234/0234_RuangPasar/commit/fc1f906)): proyek Android dengan Kotlin dan Jetpack Compose, serta login Google lewat Credential Manager.
- **Login & Penyimpanan Token** ([`f6a58c9`](https://github.com/Ikhlas234/0234_RuangPasar/commit/f6a58c9)): layar Login, akun tersimpan, dan token terenkripsi dengan Android Keystore.
- **Daftar Akun & Pilih Minat** ([`dde3aee`](https://github.com/Ikhlas234/0234_RuangPasar/commit/dde3aee)): pendaftaran dua langkah beserta pilihan topik minat.
- **Pengelolaan Sesi** ([`f940653`](https://github.com/Ikhlas234/0234_RuangPasar/commit/f940653)): masuk otomatis, pembaruan token, dan penanganan sesi berakhir.
- **Beranda & Navigasi** ([`278d700`](https://github.com/Ikhlas234/0234_RuangPasar/commit/278d700)): layar Beranda, Bottom Navigation 5 tab, dan Logout.
- **Pembaruan README** ([`dc08240`](https://github.com/Ikhlas234/0234_RuangPasar/commit/dc08240), [`b914e07`](https://github.com/Ikhlas234/0234_RuangPasar/commit/b914e07), [`9bd0e37`](https://github.com/Ikhlas234/0234_RuangPasar/commit/9bd0e37)): konfigurasi, akun demo, status fitur, dan progres minggu 3.

### 📅 Minggu 4 / Pertemuan 15 (21 – 27 Desember 2026)

- **Jelajahi & Detail Berita** ([`aa3940e`](https://github.com/Ikhlas234/0234_RuangPasar/commit/aa3940e)): kartu unggulan, daftar 20 berita per halaman, dan hapus berita khusus ADMIN.
- **Jurnal & Detail Jurnal** ([`0442198`](https://github.com/Ikhlas234/0234_RuangPasar/commit/0442198)): label edisi, jurnal unggulan, dan Koleksi Jurnal Terkurasi.
- **Bookmark & Koleksi** ([`85397d4`](https://github.com/Ikhlas234/0234_RuangPasar/commit/85397d4)): menyimpan konten dengan catatan belajar dan layar Koleksi Tersimpan.
- **Form Berita & Jurnal (ADMIN)** ([`db3c1d0`](https://github.com/Ikhlas234/0234_RuangPasar/commit/db3c1d0)): menulis dan mengedit berita serta jurnal.
- **Alya AI & Riwayat AI** ([`f291621`](https://github.com/Ikhlas234/0234_RuangPasar/commit/f291621)): tanya jawab dengan Claude API lewat backend beserta riwayatnya.
- **Ekspor & File Lokal** ([`a64d667`](https://github.com/Ikhlas234/0234_RuangPasar/commit/a64d667), [`45bea35`](https://github.com/Ikhlas234/0234_RuangPasar/commit/45bea35)): ekspor ke PDF dan TXT, lalu buka, cari, ganti nama, dan hapus file tanpa internet.
- **Profil & Keamanan Akun** ([`3dc70d6`](https://github.com/Ikhlas234/0234_RuangPasar/commit/3dc70d6)): Edit Profil, ubah kata sandi, kunci biometrik, hapus akun, dan gaya jawaban Alya.
- **Penyesuaian dengan SRS** ([`90ede83`](https://github.com/Ikhlas234/0234_RuangPasar/commit/90ede83)): opsi login Google, waktu tunggu jaringan, Retrofit 2, dan orientasi portrait.
- **Tema, Bahasa & Pusat Bantuan** ([`29a3b90`](https://github.com/Ikhlas234/0234_RuangPasar/commit/29a3b90)): tema Terang dan Ikuti Sistem, bahasa English, serta bantuan tanpa internet.
- **Alert Berita & Notifikasi** ([`74764f2`](https://github.com/Ikhlas234/0234_RuangPasar/commit/74764f2)): pengecekan berita dengan WorkManager dan riwayat notifikasi.
- **Pembaruan Real-Time** ([`8975ea6`](https://github.com/Ikhlas234/0234_RuangPasar/commit/8975ea6)): berita dan jurnal berubah langsung lewat WebSocket, dengan sambung ulang otomatis.
- **Ikon & Penyempurnaan** ([`86ecc21`](https://github.com/Ikhlas234/0234_RuangPasar/commit/86ecc21), [`0800eb5`](https://github.com/Ikhlas234/0234_RuangPasar/commit/0800eb5)): ikon aplikasi berlogo RuangPasar, cadangan otomatis dimatikan, dan perpindahan layar lebih cepat.
- **Pembaruan README** ([`baec1fb`](https://github.com/Ikhlas234/0234_RuangPasar/commit/baec1fb), [`3246796`](https://github.com/Ikhlas234/0234_RuangPasar/commit/3246796), [`fa3eff8`](https://github.com/Ikhlas234/0234_RuangPasar/commit/fa3eff8), [`0c41048`](https://github.com/Ikhlas234/0234_RuangPasar/commit/0c41048), [`9ffe092`](https://github.com/Ikhlas234/0234_RuangPasar/commit/9ffe092), [`08e8919`](https://github.com/Ikhlas234/0234_RuangPasar/commit/08e8919)): status fitur, cara menjalankan, hasil pengujian, dan progres minggu 4.
