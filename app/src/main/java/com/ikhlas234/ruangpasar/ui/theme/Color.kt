package com.ikhlas234.ruangpasar.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Warna tetap di kedua tema (SRS 4.1).
val HijauLime = Color(0xFFB5F25A)       // tombol primer, logo, tombol Alya AI
val DiAtasLime = Color(0xFF1B2A00)
val MerahDestruktif = Color(0xFFB3261E) // Logout, Hapus

// Warna yang berbeda antara tema Gelap dan Terang (REQ-70).
@Immutable
data class Palet(
    val latar: Color,
    val permukaanKartu: Color,
    val latarDialog: Color,
    val teksTerang: Color,
    val teksAbuTerang: Color,
    val teksRedup: Color,
    val aksen: Color,           // teks dan ikon sorotan
    val galatField: Color,      // garis dan pesan galat di bawah field
    val kuningSedang: Color,    // kekuatan kata sandi Sedang
    val chipAktif: Color,
    val diAtasChipAktif: Color,
    val latarSambutan: Color,
    val teksSambutan: Color,
    val latarPeringatan: Color, // banner Disclaimer Edukasi
    val teksPeringatan: Color,
    val latarBadge: Color,
    val jalurProgres: Color,
    val garisField: Color,
    val garisTombol: Color,
    val garisChip: Color,
    val garisPemisah: Color,
)

// Sesuai mockup dan SRS 4.1: latar #0D0E12, kartu #18191D, aksen lime, banner #3A3000 dengan teks #FDE68A.
val PaletGelap = Palet(
    latar = Color(0xFF0D0E12),
    permukaanKartu = Color(0xFF18191D),
    latarDialog = Color(0xFF1F251F),
    teksTerang = Color(0xFFE4E8E1),
    teksAbuTerang = Color(0xFFBFC6BB),
    teksRedup = Color(0xFF9AA397),
    aksen = HijauLime,
    galatField = Color(0xFFFF8A80),
    kuningSedang = Color(0xFFFFCF7A),
    chipAktif = Color(0xFF34401F),
    diAtasChipAktif = Color(0xFFDDF7B0),
    latarSambutan = Color(0xFF2C3624),
    teksSambutan = Color(0xFFC9D9B0),
    latarPeringatan = Color(0xFF3A3000),
    teksPeringatan = Color(0xFFFDE68A),
    latarBadge = Color(0xFF2A302B),
    jalurProgres = Color(0xFF2A302B),
    garisField = Color(0xFF6E776C),
    garisTombol = Color(0xFF737C71),
    garisChip = Color(0xFF535B51),
    garisPemisah = Color(0xFF2E352E),
)

// Tema Terang tidak ada di mockup. Lime terlalu pucat untuk teks di latar putih, jadi teks dan ikon
// sorotan memakai hijau tua, dengan kontras minimal 4,5 banding 1.
val PaletTerang = Palet(
    latar = Color(0xFFF5F7F1),
    permukaanKartu = Color(0xFFFFFFFF),
    latarDialog = Color(0xFFFFFFFF),
    teksTerang = Color(0xFF1A1D18),
    teksAbuTerang = Color(0xFF43483F),
    teksRedup = Color(0xFF5A6256),
    aksen = Color(0xFF3B6400),
    galatField = Color(0xFFB3261E),
    kuningSedang = Color(0xFF8A5A00),
    chipAktif = Color(0xFFDDF7B0),
    diAtasChipAktif = Color(0xFF243B00),
    latarSambutan = Color(0xFFE3F2C9),
    teksSambutan = Color(0xFF3D4A2B),
    latarPeringatan = Color(0xFFFFF1C2),
    teksPeringatan = Color(0xFF5A4200),
    latarBadge = Color(0xFFE4E9DE),
    jalurProgres = Color(0xFFE1E6DB),
    garisField = Color(0xFF737B6F),
    garisTombol = Color(0xFF737B6F),
    garisChip = Color(0xFF858D80),
    garisPemisah = Color(0xFFC3CABB),
)

val LocalPalet = staticCompositionLocalOf { PaletGelap }

val PermukaanKartu: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.permukaanKartu
val TeksAbuTerang: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.teksAbuTerang
val TeksRedup: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.teksRedup
val Aksen: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.aksen
val GalatField: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.galatField
val KuningSedang: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.kuningSedang
val ChipAktif: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.chipAktif
val DiAtasChipAktif: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.diAtasChipAktif
val LatarSambutan: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.latarSambutan
val TeksSambutan: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.teksSambutan
val LatarPeringatan: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.latarPeringatan
val TeksPeringatan: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.teksPeringatan
val LatarBadge: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.latarBadge
val JalurProgres: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.jalurProgres
val GarisField: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.garisField
val GarisTombol: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.garisTombol
val GarisChip: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.garisChip
val GarisPemisah: Color @Composable @ReadOnlyComposable get() = LocalPalet.current.garisPemisah
