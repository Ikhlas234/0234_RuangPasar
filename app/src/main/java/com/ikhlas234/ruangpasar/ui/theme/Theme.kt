package com.ikhlas234.ruangpasar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.ikhlas234.ruangpasar.ui.theme.PaletGelap as G
import com.ikhlas234.ruangpasar.ui.theme.PaletTerang as T

// Tema Gelap sesuai mockup (SRS 4.1).
private val SkemaGelap = darkColorScheme(
    primary = HijauLime,
    onPrimary = DiAtasLime,
    secondary = HijauLime,
    onSecondary = DiAtasLime,
    background = G.latar,
    onBackground = G.teksTerang,
    surface = G.permukaanKartu,
    onSurface = G.teksTerang,
    surfaceVariant = G.permukaanKartu,
    onSurfaceVariant = G.teksAbuTerang,
    surfaceContainerHigh = G.latarDialog,
    outline = G.garisField,
    outlineVariant = G.garisPemisah,
    // Galat validasi field; MerahDestruktif dipakai langsung pada tombol Logout dan Hapus.
    error = G.galatField,
    onError = G.latar,
    // Snackbar
    inverseSurface = G.latarBadge,
    inverseOnSurface = G.teksTerang,
    inversePrimary = HijauLime,
)

// Tema Terang (REQ-70).
private val SkemaTerang = lightColorScheme(
    primary = T.aksen,
    onPrimary = T.permukaanKartu,
    secondary = T.aksen,
    onSecondary = T.permukaanKartu,
    background = T.latar,
    onBackground = T.teksTerang,
    surface = T.permukaanKartu,
    onSurface = T.teksTerang,
    surfaceVariant = T.permukaanKartu,
    onSurfaceVariant = T.teksAbuTerang,
    surfaceContainerLow = T.permukaanKartu,
    surfaceContainer = T.permukaanKartu,
    surfaceContainerHigh = T.latarDialog,
    surfaceContainerHighest = T.jalurProgres,
    outline = T.garisField,
    outlineVariant = T.garisPemisah,
    error = T.galatField,
    onError = T.permukaanKartu,
    inverseSurface = G.latarBadge,
    inverseOnSurface = G.teksTerang,
    inversePrimary = HijauLime,
)

@Composable
fun RuangPasarTheme(gelap: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPalet provides if (gelap) G else T) {
        MaterialTheme(colorScheme = if (gelap) SkemaGelap else SkemaTerang, typography = Typography, content = content)
    }
}
