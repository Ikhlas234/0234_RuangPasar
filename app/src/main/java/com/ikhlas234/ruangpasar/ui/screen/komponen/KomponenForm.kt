package com.ikhlas234.ruangpasar.ui.screen.komponen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.theme.Aksen
import com.ikhlas234.ruangpasar.ui.theme.DiAtasLime
import com.ikhlas234.ruangpasar.ui.theme.GarisField
import com.ikhlas234.ruangpasar.ui.theme.GarisPemisah
import com.ikhlas234.ruangpasar.ui.theme.GarisTombol
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.theme.JalurProgres
import com.ikhlas234.ruangpasar.ui.theme.LatarPeringatan
import com.ikhlas234.ruangpasar.ui.theme.TeksPeringatan
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.util.Teks

// Lebar isi dibatasi supaya form tidak melar di layar lebar (tablet atau HP lipat yang terbuka).
private val LEBAR_MAKS = 480.dp

// Kerangka layar form: isi bisa digulir, bagian bawah tetap terlihat.
@Composable
fun KerangkaForm(
    modifier: Modifier = Modifier,
    bawah: @Composable ColumnScope.() -> Unit = {},
    isi: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = LEBAR_MAKS).fillMaxSize().padding(horizontal = 16.dp)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), content = isi)
            bawah()
        }
    }
}

// Baris atas: tombol kembali, judul, dan keterangan langkah.
@Composable
fun BarisAtas(kembali: (() -> Unit)?, judul: String = "", langkah: String = "", progres: Float? = null) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        if (kembali != null) {
            IconButton(onClick = kembali) {
                Icon(painterResource(R.drawable.ic_kembali), stringResource(R.string.kembali), tint = MaterialTheme.colorScheme.onBackground)
            }
        }
        Text(
            judul,
            modifier = Modifier.weight(1f).padding(start = 6.dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(langkah, fontSize = 12.sp, color = TeksRedup, modifier = Modifier.padding(end = 8.dp))
    }
    if (progres != null) {
        LinearProgressIndicator(
            progress = { progres },
            modifier = Modifier.fillMaxWidth(),
            color = Aksen,
            trackColor = JalurProgres,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}

@Composable
fun KolomTeks(
    nilai: String,
    ubah: (String) -> Unit,
    label: String,
    @DrawableRes ikon: Int,
    modifier: Modifier = Modifier,
    galat: Teks? = null,
    keterangan: String? = null,
    tampilan: VisualTransformation = VisualTransformation.None,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    aksiKeyboard: KeyboardActions = KeyboardActions.Default,
    aktif: Boolean = true,
    akhir: @Composable (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val bawah = galat?.baca(context) ?: keterangan
    OutlinedTextField(
        value = nilai,
        onValueChange = ubah,
        label = { Text(label) },
        leadingIcon = { Icon(painterResource(ikon), null, Modifier.size(20.dp)) },
        trailingIcon = akhir,
        isError = galat != null,
        supportingText = bawah?.let { { Text(it) } },
        singleLine = true,
        enabled = aktif,
        visualTransformation = tampilan,
        keyboardOptions = keyboard,
        keyboardActions = aksiKeyboard,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = GarisField),
        modifier = modifier.fillMaxWidth(),
    )
}

// Field kata sandi dengan tombol tampilkan/sembunyikan.
@Composable
fun KolomSandi(
    nilai: String,
    ubah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    galat: Teks? = null,
    keterangan: String? = null,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    aksiKeyboard: KeyboardActions = KeyboardActions.Default,
    aktif: Boolean = true,
) {
    var terlihat by remember { mutableStateOf(false) }
    KolomTeks(
        nilai = nilai,
        ubah = ubah,
        label = label,
        ikon = R.drawable.ic_kunci,
        modifier = modifier,
        galat = galat,
        keterangan = keterangan,
        tampilan = if (terlihat) VisualTransformation.None else PasswordVisualTransformation(),
        keyboard = keyboard.copy(keyboardType = KeyboardType.Password),
        aksiKeyboard = aksiKeyboard,
        aktif = aktif,
        akhir = {
            // Dilewati tombol Next/Enter, supaya fokus langsung ke field berikutnya dan sandi tidak terbuka tanpa sengaja.
            IconButton(onClick = { terlihat = !terlihat }, modifier = Modifier.focusProperties { canFocus = false }) {
                Icon(
                    painterResource(if (terlihat) R.drawable.ic_mata_tutup else R.drawable.ic_mata),
                    stringResource(if (terlihat) R.string.sembunyikan_sandi else R.string.tampilkan_sandi),
                    Modifier.size(20.dp),
                )
            }
        },
    )
}

// SRS 4.1: tombol primer berwarna lime, di tema Gelap maupun Terang.
@Composable
fun warnaTombolUtama() = ButtonDefaults.buttonColors(containerColor = HijauLime, contentColor = DiAtasLime)

@Composable
fun TombolUtama(teks: String, onClick: () -> Unit, modifier: Modifier = Modifier, sedangProses: Boolean = false) {
    Button(
        onClick = onClick,
        enabled = !sedangProses,
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp),
        shape = CircleShape,
        colors = warnaTombolUtama(),
    ) {
        if (sedangProses) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        else Text(teks, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TombolGaris(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    aktif: Boolean = true,
    ikonGoogle: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, GarisTombol),
    ) {
        if (ikonGoogle) {
            Box(Modifier.size(22.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Text("G", color = Color(0xFF3C4043), fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 13.sp)
            }
            Spacer(Modifier.width(10.dp))
        }
        Text(teks, color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PemisahAtau(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(Modifier.weight(1f), color = GarisPemisah)
        Text(stringResource(R.string.atau), fontSize = 12.sp, color = TeksRedup)
        HorizontalDivider(Modifier.weight(1f), color = GarisPemisah)
    }
}

// 'Belum punya akun? Daftar' dan 'Sudah punya akun? Masuk'
@Composable
fun BarisTautan(teks: String, tautan: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text(teks, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        TextButton(onClick = onClick) { Text(tautan, fontSize = 14.sp, fontWeight = FontWeight.Medium) }
    }
}

// Banner kuning Disclaimer Edukasi (SRS 4.1), dipakai di Alya AI dan Pusat Bantuan.
@Composable
fun BannerPeringatan(teks: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().background(LatarPeringatan, RoundedCornerShape(12.dp)).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(R.drawable.ic_peringatan), null, Modifier.size(18.dp), tint = TeksPeringatan)
        Text(teks, fontSize = 12.sp, lineHeight = 17.sp, color = TeksPeringatan)
    }
}
