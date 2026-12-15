package com.ikhlas234.ruangpasar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Tema gelap sesuai mockup (SRS 4.1). Pilihan Terang dan Ikuti Sistem (REQ-70) ditambahkan
// saat fitur Preferensi dibuat.
private val SkemaGelap = darkColorScheme(
    primary = HijauLime,
    onPrimary = LatarGelap,
    secondary = HijauLime,
    onSecondary = LatarGelap,
    background = LatarGelap,
    onBackground = TeksPutih,
    surface = PermukaanKartu,
    onSurface = TeksPutih,
    surfaceVariant = PermukaanKartu,
    onSurfaceVariant = TeksAbuTerang,
    outline = GarisAbu,
    error = MerahDestruktif,
    onError = Color.White,
)

@Composable
fun RuangPasarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkemaGelap,
        typography = Typography,
        content = content
    )
}
