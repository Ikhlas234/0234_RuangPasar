package com.ikhlas234.ruangpasar.ui.screen.profile

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ikhlas234.ruangpasar.BuildConfig
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.BahasaAplikasi
import com.ikhlas234.ruangpasar.data.repository.TemaAplikasi
import com.ikhlas234.ruangpasar.ui.screen.komponen.aksiAlertBerita
import com.ikhlas234.ruangpasar.ui.theme.Aksen
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.MerahDestruktif
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.ProfileViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.SettingsViewModel
import com.ikhlas234.ruangpasar.util.ValidasiAkun

// Layar 12 mockup USER dan A9 ADMIN, rute profile (REQ-64, REQ-68, REQ-70, REQ-71, REQ-74)
@Composable
fun ProfileScreen(
    vm: ProfileViewModel,
    pengaturan: SettingsViewModel,
    sedangKeluar: Boolean,
    edit: () -> Unit,
    lihatAnalisis: () -> Unit,
    keamanan: () -> Unit,
    bantuan: () -> Unit,
    izinDitolak: () -> Unit,
    keluar: () -> Unit,
) {
    val profil by vm.profil.collectAsStateWithLifecycle()
    val pengguna by vm.pengguna.collectAsStateWithLifecycle()
    val jumlah by vm.jumlahAnalisis.collectAsStateWithLifecycle()
    val gaya by pengaturan.gayaJawaban.collectAsStateWithLifecycle()
    val tema by pengaturan.tema.collectAsStateWithLifecycle()
    val bahasa by pengaturan.bahasa.collectAsStateWithLifecycle()
    val alert by pengaturan.alertBerita.collectAsStateWithLifecycle()
    val diizinkan by pengaturan.notifikasiDiizinkan.collectAsStateWithLifecycle()
    var tanyaKeluar by rememberSaveable { mutableStateOf(false) }
    var dialog by rememberSaveable { mutableStateOf<Pilihan?>(null) }
    LaunchedEffect(Unit) { vm.muat() }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            // Ruang bawah supaya tidak tertutup tombol Alya AI
            Modifier.widthIn(max = 720.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 88.dp),
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.tab_profil), Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                IconButton(onClick = edit) {
                    Icon(painterResource(R.drawable.ic_pena), stringResource(R.string.edit_profil), tint = MaterialTheme.colorScheme.onBackground)
                }
            }
            KartuPengguna(pengguna?.nama.orEmpty(), pengguna?.email.orEmpty(), pengguna?.role.orEmpty(), profil?.avatarUrl)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_alya), null, tint = Aksen)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(stringResource(R.string.analisis_pasar), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    Text(stringResource(R.string.analisis_jumlah, jumlah?.toString() ?: "–"), fontSize = 12.sp, color = TeksRedup)
                }
                FilledTonalButton(lihatAnalisis, colors = ButtonDefaults.filledTonalButtonColors(containerColor = ChipAktif, contentColor = DiAtasChipAktif)) {
                    Text(stringResource(R.string.lihat))
                }
            }
            Text(stringResource(R.string.preferensi_keamanan), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Aksen, modifier = Modifier.padding(top = 20.dp, bottom = 4.dp))
            BarisMenu(R.drawable.ic_perisai, stringResource(R.string.keamanan_akun), stringResource(R.string.keamanan_sub), keamanan)
            BarisSakelar(
                R.drawable.ic_lonceng,
                stringResource(R.string.alert_berita),
                stringResource(if (diizinkan) R.string.alert_sub else R.string.alert_tanpa_izin),
                nyala = alert,
                ubah = aksiAlertBerita(pengaturan, izinDitolak),
            )
            BarisMenu(R.drawable.ic_tema, stringResource(R.string.tema_tampilan), tema?.let { stringResource(labelTema(it)) }, { dialog = Pilihan.TEMA })
            BarisMenu(R.drawable.ic_alya, stringResource(R.string.pengaturan_alya), stringResource(R.string.gaya_sekarang, stringResource(labelGaya(gaya))), { dialog = Pilihan.GAYA })
            BarisMenu(R.drawable.ic_bahasa, stringResource(R.string.bahasa_aplikasi), bahasa?.let { stringResource(labelBahasa(it)) }, { dialog = Pilihan.BAHASA })
            BarisMenu(R.drawable.ic_bantuan, stringResource(R.string.pusat_bantuan), null, bantuan)
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { tanyaKeluar = true },
                enabled = !sedangKeluar,
                colors = ButtonDefaults.buttonColors(containerColor = MerahDestruktif, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            ) {
                Icon(painterResource(R.drawable.ic_keluar), null, Modifier.size(20.dp))
                Text(stringResource(R.string.keluar_akun), Modifier.padding(start = 8.dp))
            }
            Text(stringResource(R.string.versi, BuildConfig.VERSION_NAME), fontSize = 12.sp, color = TeksRedup, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
        }
    }

    if (tanyaKeluar) AlertDialog(
        onDismissRequest = { tanyaKeluar = false },
        title = { Text(stringResource(R.string.keluar_tanya)) },
        text = { Text(stringResource(R.string.keluar_isi)) },
        confirmButton = { TextButton(onClick = { tanyaKeluar = false; keluar() }) { Text(stringResource(R.string.keluar), color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = { tanyaKeluar = false }) { Text(stringResource(R.string.batal)) } },
    )
    val tutup = { dialog = null }
    when (dialog) {
        Pilihan.TEMA -> DialogPilihan(R.string.tema_tampilan, TemaAplikasi.entries, tema, ::labelTema, pengaturan::pilihTema, tutup)
        Pilihan.BAHASA -> DialogPilihan(R.string.bahasa_aplikasi, BahasaAplikasi.entries, bahasa, ::labelBahasa, pengaturan::pilihBahasa, tutup)
        Pilihan.GAYA -> DialogPilihan(R.string.gaya_jawaban, listOf("RINGKAS", "DETAIL"), gaya, ::labelGaya, pengaturan::pilihGaya, tutup)
        null -> Unit
    }
}

// Tabel 4.1: tema, bahasa, dan gaya jawaban Alya AI dipilih melalui dialog (REQ-70, REQ-71).
private enum class Pilihan { TEMA, BAHASA, GAYA }

private fun labelGaya(kode: String?) = if (kode == "DETAIL") R.string.gaya_detail else R.string.gaya_ringkas

private fun labelTema(tema: TemaAplikasi) = when (tema) {
    TemaAplikasi.GELAP -> R.string.tema_gelap
    TemaAplikasi.TERANG -> R.string.tema_terang
    TemaAplikasi.SISTEM -> R.string.tema_sistem
}

private fun labelBahasa(bahasa: BahasaAplikasi) = when (bahasa) {
    BahasaAplikasi.INDONESIA -> R.string.bahasa_indonesia
    BahasaAplikasi.ENGLISH -> R.string.bahasa_english
}

@Composable
private fun <T> DialogPilihan(@StringRes judul: Int, pilihan: List<T>, terpilih: T?, label: (T) -> Int, pilih: (T) -> Unit, tutup: () -> Unit) {
    AlertDialog(
        onDismissRequest = tutup,
        title = { Text(stringResource(judul)) },
        text = {
            Column {
                pilihan.forEach { p ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(p == terpilih, role = Role.RadioButton) { tutup(); pilih(p) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = p == terpilih, onClick = null)
                        Text(stringResource(label(p)), Modifier.padding(start = 12.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = tutup) { Text(stringResource(R.string.tutup)) } },
    )
}

// REQ-64: foto Google bila ada, selain itu inisial nama
@Composable
private fun KartuPengguna(nama: String, email: String, role: String, foto: String?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(60.dp).clip(CircleShape).background(ChipAktif), contentAlignment = Alignment.Center) {
            Text(ValidasiAkun.inisial(nama), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = DiAtasChipAktif)
            if (!foto.isNullOrBlank()) AsyncImage(foto, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(nama, Modifier.weight(1f, fill = false), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
                Text(
                    role,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = DiAtasChipAktif,
                    modifier = Modifier.padding(start = 8.dp).background(ChipAktif, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 3.dp),
                )
            }
            Text(email, fontSize = 13.sp, color = TeksRedup, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun BarisMenu(@DrawableRes ikon: Int, judul: String, sub: String?, tekan: () -> Unit, warna: Color = MaterialTheme.colorScheme.onBackground) {
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable(onClick = tekan).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(ikon), null, Modifier.size(22.dp), tint = warna)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(judul, fontSize = 15.sp, color = warna)
            if (sub != null) Text(sub, fontSize = 12.sp, color = TeksRedup)
        }
        Icon(painterResource(R.drawable.ic_lanjut), null, Modifier.size(20.dp), tint = TeksRedup)
    }
}

// Pengaturan yang langsung dinyalakan atau dimatikan. Seluruh baris bisa ditekan.
@Composable
fun BarisSakelar(@DrawableRes ikon: Int, judul: String, sub: String, nyala: Boolean, aktif: Boolean = true, ubah: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp).toggleable(nyala, enabled = aktif, role = Role.Switch, onValueChange = ubah).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(ikon), null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onBackground)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(judul, fontSize = 15.sp, color = MaterialTheme.colorScheme.onBackground)
            Text(sub, fontSize = 12.sp, color = TeksRedup)
        }
        Switch(checked = nyala, onCheckedChange = null, enabled = aktif)
    }
}
