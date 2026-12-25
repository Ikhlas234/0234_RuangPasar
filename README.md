# RuangPasar

Mobile Repository Project Akhir PAM 2026, NIM 0234.

RuangPasar adalah aplikasi mobile Android bertema Keuangan yang berfokus pada literasi pasar modal dan aset digital bagi mahasiswa dan investor pemula di Indonesia. Aplikasi dibangun dengan Kotlin dan Jetpack Compose.

- Dokumen SRS: [docs/RuangPasar_SRS_0234.pdf](docs/RuangPasar_SRS_0234.pdf) (versi 0.2)
- API Repository (backend Express.js): https://github.com/Ikhlas234/0234_API_RuangPasar

## Konfigurasi

- **BASE_URL** diatur di `app/build.gradle.kts` (`buildConfigField "BASE_URL"`). Nilai bawaan `http://10.0.2.2:3000/api/` untuk emulator, karena `10.0.2.2` adalah alamat laptop yang menjalankan backend.
- Untuk HP fisik di jaringan lokal yang sama, ganti BASE_URL dengan alamat IP laptop (misalnya `http://192.168.1.10:3000/api/`) dan tambahkan alamat itu di `app/src/main/res/xml/network_security_config.xml`.
- Backend harus menyala lebih dulu (lihat README API Repository).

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

## Progress Mingguan

### Minggu 1 (30 November – 6 Desember 2026)

| Pekerjaan | Commit |
|---|---|
| Menambahkan dokumen SRS RuangPasar versi 0.2 | [7d2568a](https://github.com/Ikhlas234/0234_RuangPasar/commit/7d2568a) |
| Menambahkan README berisi deskripsi proyek dan status fitur | [7195b76](https://github.com/Ikhlas234/0234_RuangPasar/commit/7195b76) |

### Minggu 3 (14 – 20 Desember 2026)

| Pekerjaan | Commit |
|---|---|
| Tambah kerangka aplikasi Android (Kotlin, Jetpack Compose) dan login Google lewat Credential Manager | [fc1f906](https://github.com/Ikhlas234/0234_RuangPasar/commit/fc1f906) |
| Tambah layar Login, akun tersimpan, dan penyimpanan token terenkripsi (AES-GCM, Android Keystore) | [f6a58c9](https://github.com/Ikhlas234/0234_RuangPasar/commit/f6a58c9) |
| Tambah layar Daftar Akun dua langkah dan Pilih Minat | [dde3aee](https://github.com/Ikhlas234/0234_RuangPasar/commit/dde3aee) |
| Tambah masuk otomatis, pembaruan token (Authenticator dan Mutex), dan penanganan sesi berakhir | [f940653](https://github.com/Ikhlas234/0234_RuangPasar/commit/f940653) |
| Tambah layar Beranda, Bottom Navigation 5 tab, dan Logout | [278d700](https://github.com/Ikhlas234/0234_RuangPasar/commit/278d700) |

### Minggu 4 (21 – 27 Desember 2026)

| Pekerjaan | Commit |
|---|---|
| Tambah layar Jelajahi (kartu unggulan, paging 20 item) dan Detail Berita, dengan hapus berita khusus ADMIN | [aa3940e](https://github.com/Ikhlas234/0234_RuangPasar/commit/aa3940e) |
| Tambah layar Jurnal (label edisi, jurnal unggulan, Koleksi Jurnal Terkurasi) dan Detail Jurnal | [0442198](https://github.com/Ikhlas234/0234_RuangPasar/commit/0442198) |
| Tambah bookmark dengan catatan belajar dan layar Koleksi Tersimpan | [85397d4](https://github.com/Ikhlas234/0234_RuangPasar/commit/85397d4) |
| Tambah Form Berita dan Form Jurnal (tulis dan edit) untuk ADMIN | [db3c1d0](https://github.com/Ikhlas234/0234_RuangPasar/commit/db3c1d0) |
| Tambah layar Alya AI (Claude API lewat backend) dan Riwayat AI | [f291621](https://github.com/Ikhlas234/0234_RuangPasar/commit/f291621) |
| Tambah ekspor jawaban Alya dan koleksi ke file PDF dan TXT | [a64d667](https://github.com/Ikhlas234/0234_RuangPasar/commit/a64d667) |
| Tambah tab File Lokal (cari, ganti nama, hapus) dan pembaca PDF dan TXT tanpa internet | [45bea35](https://github.com/Ikhlas234/0234_RuangPasar/commit/45bea35) |
| Tambah Profil, Edit Profil, Keamanan Akun (ubah kata sandi, kunci biometrik, hapus akun), dan gaya jawaban Alya | [3dc70d6](https://github.com/Ikhlas234/0234_RuangPasar/commit/3dc70d6) |
| Samakan opsi login Google, waktu tunggu jaringan, Retrofit 2, dan orientasi portrait dengan SRS | [90ede83](https://github.com/Ikhlas234/0234_RuangPasar/commit/90ede83) |
| Tambah tema Terang dan Ikuti Sistem, bahasa English, serta Pusat Bantuan tanpa internet | [29a3b90](https://github.com/Ikhlas234/0234_RuangPasar/commit/29a3b90) |
| Tambah Alert Berita (WorkManager, notifikasi HP) dan riwayat Notifikasi dari ikon lonceng | [74764f2](https://github.com/Ikhlas234/0234_RuangPasar/commit/74764f2) |
| Tambah pembaruan real-time berita dan jurnal lewat WebSocket, dengan sambung ulang otomatis | [8975ea6](https://github.com/Ikhlas234/0234_RuangPasar/commit/8975ea6) |
