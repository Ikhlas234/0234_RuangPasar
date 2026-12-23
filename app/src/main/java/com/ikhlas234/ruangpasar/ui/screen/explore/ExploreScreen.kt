package com.ikhlas234.ruangpasar.ui.screen.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.ModeAlya
import com.ikhlas234.ruangpasar.ui.screen.komponen.BadgeKategori
import com.ikhlas234.ruangpasar.ui.screen.komponen.ChipSaringan
import com.ikhlas234.ruangpasar.ui.screen.komponen.DaftarBertahap
import com.ikhlas234.ruangpasar.ui.screen.komponen.GambarBerita
import com.ikhlas234.ruangpasar.ui.screen.komponen.IkonBookmark
import com.ikhlas234.ruangpasar.ui.screen.komponen.KartuBerita
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomPencarian
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.LatarBadge
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksAbuTerang
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.ExploreViewModel
import com.ikhlas234.ruangpasar.util.KategoriBerita

// Layar 6 mockup USER dan A1 ADMIN, rute explore (REQ-18, REQ-21, REQ-25)
@Composable
fun ExploreScreen(
    vm: ExploreViewModel,
    admin: Boolean,
    bukaBerita: (Long) -> Unit,
    suaraTidakAda: () -> Unit,
    tekanBookmark: (KunciKonten) -> Unit,
    tulis: () -> Unit,
    tanyaAlya: (KunciKonten, ModeAlya) -> Unit,
) {
    val state by vm.daftar.collectAsStateWithLifecycle()
    val saringan by vm.saringan.collectAsStateWithLifecycle()

    DaftarBertahap(
        state = state,
        kunci = BeritaDto::idNews,
        segarkan = vm::segarkan,
        muatLagi = vm::muatLagi,
        teksKosong = stringResource(R.string.berita_kosong),
        teksGagal = stringResource(R.string.berita_gagal),
        tombolKosong = stringResource(if (state.gagal) R.string.coba_lagi else R.string.reset_filter),
        tekanKosong = vm::resetFilter,
        tekanCobaLagi = vm::cobaLagi,
        kepala = {
            item(key = "judul") {
                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.jelajahi_judul),
                        modifier = Modifier.weight(1f),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    // REQ-21: hanya untuk ADMIN.
                    if (admin) IconButton(onClick = tulis) {
                        Icon(painterResource(R.drawable.ic_pena), stringResource(R.string.tulis_berita))
                    }
                }
            }
            item(key = "cari") { KolomPencarian(saringan.q, vm::cari, saringan.urutan, vm::pilihUrutan, suaraTidakAda) }
            item(key = "chip") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { ChipSaringan(stringResource(R.string.semua), saringan.kategori == null, { vm.pilihKategori(null) }) }
                    items(KategoriBerita.entries) { k ->
                        ChipSaringan(stringResource(k.label), saringan.kategori == k, { vm.pilihKategori(k) })
                    }
                }
            }
            state.unggulan?.let { b -> item(key = "unggulan") { KartuUnggulan(b, tekanBookmark) { bukaBerita(b.idNews) } } }
            if (!state.memuat && state.isi.isNotEmpty()) item(key = "kilas") {
                Text(
                    stringResource(R.string.kilas_berita),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        },
    ) { berita ->
        KartuBerita(
            berita,
            stringResource(R.string.tanya_ai),
            tekanTombol = { tanyaAlya(KunciKonten(JenisKonten.BERITA, berita.idNews), ModeAlya.TANYA) },
            tekanBookmark = tekanBookmark,
            modifier = Modifier.clickable { bukaBerita(berita.idNews) },
        )
    }
}

// REQ-18: kartu unggulan dengan gambar, estimasi waktu baca, dan tombol 'Baca Panduan Lengkap'.
@Composable
private fun KartuUnggulan(berita: BeritaDto, tekanBookmark: (KunciKonten) -> Unit, buka: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).clickable(onClick = buka)) {
        GambarBerita(berita.imageUrl, Modifier.fillMaxWidth().height(150.dp), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BadgeKategori(berita.category, latar = LatarBadge, warna = TeksAbuTerang)
                Text(
                    stringResource(R.string.unggulan),
                    fontSize = 11.sp,
                    color = TeksAbuTerang,
                    modifier = Modifier.weight(1f),
                )
                Icon(painterResource(R.drawable.ic_jam), null, Modifier.size(14.dp), tint = TeksRedup)
                Text(stringResource(R.string.menit_baca, berita.readMinutes), fontSize = 12.sp, color = TeksRedup)
                IkonBookmark(KunciKonten(JenisKonten.BERITA, berita.idNews), tekanBookmark)
            }
            Text(
                berita.title,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            TombolUtama(stringResource(R.string.baca_panduan), buka)
        }
    }
}
