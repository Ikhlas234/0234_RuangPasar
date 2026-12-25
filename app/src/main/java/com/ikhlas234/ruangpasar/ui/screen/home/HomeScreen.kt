package com.ikhlas234.ruangpasar.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.ui.screen.komponen.ChipSaringan
import com.ikhlas234.ruangpasar.ui.screen.komponen.KartuBerita
import com.ikhlas234.ruangpasar.ui.screen.komponen.KartuShimmer
import com.ikhlas234.ruangpasar.ui.screen.komponen.KeadaanKosong
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomPencarian
import com.ikhlas234.ruangpasar.ui.theme.Aksen
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.LatarSambutan
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.theme.TeksSambutan
import com.ikhlas234.ruangpasar.ui.viewmodel.HomeUiState
import com.ikhlas234.ruangpasar.ui.viewmodel.HomeViewModel
import com.ikhlas234.ruangpasar.util.KategoriBerita
import com.ikhlas234.ruangpasar.util.ValidasiAkun
import com.ikhlas234.ruangpasar.util.Waktu

// Layar 5 mockup USER, rute home (REQ-14 sampai REQ-17, REQ-25).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: HomeViewModel,
    bukaProfil: () -> Unit,
    bukaJelajahi: () -> Unit,
    bukaBerita: (Long) -> Unit,
    suaraTidakAda: () -> Unit,
    tekanBookmark: (KunciKonten) -> Unit,
    menyusul: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val pengguna by vm.pengguna.collectAsStateWithLifecycle()

    PullToRefreshBox(isRefreshing = state.menyegarkan, onRefresh = vm::segarkan, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 720.dp).fillMaxSize(),
            // Ruang bawah supaya kartu terakhir tidak tertutup tombol Alya AI.
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "atas") { BarisJudul(pengguna, state.adaBeritaBaru, bukaNotifikasi = menyusul, bukaProfil) }
            item(key = "sambutan") { KartuSambutan(pengguna, state) }
            item(key = "cari") {
                KolomPencarian(state.saringan.q, vm::cari, state.saringan.urutan, vm::pilihUrutan, suaraTidakAda)
            }
            item(key = "chip") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { ChipSaringan(stringResource(R.string.untukmu), state.saringan.untukmu, vm::pilihUntukmu) }
                    items(KategoriBerita.entries) { k ->
                        ChipSaringan(stringResource(k.label), state.saringan.kategori == k, { vm.pilihKategori(k) })
                    }
                }
            }
            item(key = "judul") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.katalis_berita),
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(onClick = bukaJelajahi) { Text(stringResource(R.string.lihat_semua), fontSize = 13.sp) }
                }
            }
            when {
                state.memuat -> items(3, key = { "shimmer$it" }) { KartuShimmer() }
                state.berita.isNotEmpty() -> items(state.berita, key = { it.idNews }) { berita ->
                    KartuBerita(berita, stringResource(R.string.baca_analisis), tekanTombol = { bukaBerita(berita.idNews) }, tekanBookmark = tekanBookmark,
                        modifier = Modifier.clickable { bukaBerita(berita.idNews) })
                }
                state.gagalMemuat -> item(key = "gagal") {
                    KeadaanKosong(stringResource(R.string.berita_gagal), stringResource(R.string.coba_lagi), vm::cobaLagi)
                }
                else -> item(key = "kosong") {
                    KeadaanKosong(stringResource(R.string.berita_kosong), stringResource(R.string.reset_filter), vm::resetFilter)
                }
            }
        }
    }
}

// REQ-14: tanggal hari ini, lonceng bertitik hijau, dan avatar yang membuka tab Profil.
@Composable
private fun BarisJudul(pengguna: PenggunaSesi?, adaBaru: Boolean, bukaNotifikasi: () -> Unit, bukaProfil: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(Waktu.hariIni(), fontSize = 12.sp, lineHeight = 16.sp, color = TeksRedup)
            Text(
                stringResource(R.string.splash_judul),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        IconButton(onClick = bukaNotifikasi) {
            BadgedBox(badge = { if (adaBaru) Badge(containerColor = Aksen) }) {
                Icon(
                    painterResource(R.drawable.ic_lonceng),
                    stringResource(if (adaBaru) R.string.notifikasi_baru else R.string.notifikasi),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        val keterangan = stringResource(R.string.tab_profil)
        Box(
            Modifier.size(48.dp).clip(CircleShape).clickable(onClick = bukaProfil).semantics { contentDescription = keterangan },
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(36.dp).background(ChipAktif, CircleShape), contentAlignment = Alignment.Center) {
                Text(
                    ValidasiAkun.inisial(pengguna?.nama.orEmpty()),
                    color = DiAtasChipAktif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun KartuSambutan(pengguna: PenggunaSesi?, state: HomeUiState) {
    Column(Modifier.fillMaxWidth().background(LatarSambutan, RoundedCornerShape(12.dp)).padding(16.dp)) {
        Text(
            stringResource(R.string.selamat_datang, pengguna?.nama.orEmpty().trim().substringBefore(' ')),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = DiAtasChipAktif,
        )
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            JumlahHariIni(state.beritaHariIni, stringResource(R.string.berita_hari_ini))
            JumlahHariIni(state.jurnalHariIni, pluralStringResource(R.plurals.jurnal_hari_ini, state.jurnalHariIni ?: 0))
        }
    }
}

@Composable
private fun JumlahHariIni(jumlah: Int?, label: String) {
    Row {
        Text(
            jumlah?.toString() ?: "–",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Aksen,
            modifier = Modifier.alignByBaseline(),
        )
        Text(label, fontSize = 12.sp, color = TeksSambutan, modifier = Modifier.padding(start = 6.dp).alignByBaseline())
    }
}
