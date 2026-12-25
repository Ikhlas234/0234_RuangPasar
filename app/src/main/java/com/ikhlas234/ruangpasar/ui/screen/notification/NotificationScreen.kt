package com.ikhlas234.ruangpasar.ui.screen.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.ui.screen.komponen.BadgeKategori
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisAtas
import com.ikhlas234.ruangpasar.ui.screen.komponen.DaftarBertahap
import com.ikhlas234.ruangpasar.ui.theme.DiAtasLime
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.NotificationViewModel
import com.ikhlas234.ruangpasar.util.Waktu

// Riwayat Notifikasi, rute notifications (REQ-69). Dibuka dari lonceng Beranda atau notifikasi HP.
@Composable
fun NotificationScreen(vm: NotificationViewModel, kembali: () -> Unit, bukaBerita: (Long) -> Unit) {
    val state by vm.daftar.collectAsStateWithLifecycle()
    val batasBaru by vm.batasBaru.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 720.dp).padding(horizontal = 16.dp)) {
                BarisAtas(kembali, stringResource(R.string.notifikasi))
                Text(stringResource(R.string.notifikasi_sub), fontSize = 13.sp, color = TeksRedup, modifier = Modifier.padding(bottom = 12.dp))
            }
        }
        DaftarBertahap(
            state = state,
            kunci = BeritaDto::idNews,
            segarkan = vm::segarkan,
            muatLagi = vm::muatLagi,
            teksKosong = stringResource(R.string.notifikasi_kosong),
            teksGagal = stringResource(R.string.berita_gagal),
            tombolKosong = stringResource(if (state.gagal) R.string.coba_lagi else R.string.muat_ulang),
            tekanKosong = vm::segarkan,
            tekanCobaLagi = vm::cobaLagi,
            kepala = {},
        ) { berita ->
            val batas = batasBaru
            KartuNotifikasi(berita, baru = batas != null && Waktu.milidetik(berita.createdAt) > batas) { bukaBerita(berita.idNews) }
        }
    }
}

@Composable
private fun KartuNotifikasi(berita: BeritaDto, baru: Boolean, buka: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).clickable(onClick = buka).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BadgeKategori(berita.category)
            if (baru) Text(
                stringResource(R.string.label_baru),
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = DiAtasLime,
                modifier = Modifier.background(HijauLime, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 3.dp),
            )
            Text(Waktu.relatif(berita.createdAt).baca(LocalContext.current), Modifier.weight(1f), fontSize = 12.sp, color = TeksRedup, textAlign = TextAlign.End, maxLines = 1)
        }
        Text(berita.title, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        Text(berita.summary, fontSize = 13.sp, lineHeight = 19.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
