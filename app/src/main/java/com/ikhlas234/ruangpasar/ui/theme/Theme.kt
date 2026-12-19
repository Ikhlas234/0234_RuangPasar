package com.ikhlas234.ruangpasar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Tema gelap sesuai mockup (SRS 4.1). Pilihan Terang dan Ikuti Sistem (REQ-70) ditambahkan
// saat fitur Preferensi dibuat.
private val SkemaGelap = darkColorScheme(
    primary = HijauLime,
    onPrimary = DiAtasLime,
    secondary = HijauLime,
    onSecondary = DiAtasLime,
    background = LatarGelap,
    onBackground = TeksTerang,
    surface = PermukaanKartu,
    onSurface = TeksTerang,
    surfaceVariant = PermukaanKartu,
    onSurfaceVariant = TeksAbuTerang,
    surfaceContainerHigh = LatarDialog,
    outline = GarisField,
    outlineVariant = GarisPemisah,
    // Galat validasi field; MerahDestruktif dipakai langsung pada tombol Logout dan Hapus.
    error = GalatField,
    onError = LatarGelap,
    // Snackbar
    inverseSurface = LatarBadge,
    inverseOnSurface = TeksTerang,
    inversePrimary = HijauLime,
)

@Composable
fun RuangPasarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SkemaGelap, typography = Typography, content = content)
}
