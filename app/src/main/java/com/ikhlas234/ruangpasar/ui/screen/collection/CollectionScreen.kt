package com.ikhlas234.ruangpasar.ui.screen.collection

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.KoleksiDto
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.konten
import com.ikhlas234.ruangpasar.ui.screen.komponen.BadgeKategori
import com.ikhlas234.ruangpasar.ui.screen.komponen.ChipSaringan
import com.ikhlas234.ruangpasar.ui.screen.komponen.DaftarBertahap
import com.ikhlas234.ruangpasar.ui.screen.komponen.IkonBookmark
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomCatatan
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomPencarian
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolGaris
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.LatarBadge
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksAbuTerang
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.CollectionViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.DetailKoleksiState
import com.ikhlas234.ruangpasar.ui.viewmodel.FileViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.HistoryViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.SaringanKoleksi
import com.ikhlas234.ruangpasar.util.Waktu

// Isi parameter collection?tab= (Tabel 4.1)
enum class SubTabKoleksi(val kode: String) { TERSIMPAN("tersimpan"), RIWAYAT_AI("riwayat_ai"), FILE_LOKAL("file_lokal") }

// Layar 10 dan 11 mockup USER, rute collection?tab= (REQ-38)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    vm: CollectionViewModel,
    tekanBookmark: (KunciKonten) -> Unit,
    bukaKonten: (KunciKonten) -> Unit,
    riwayat: HistoryViewModel,
    bukaRiwayat: (Long) -> Unit,
    ekspor: (KoleksiDto) -> Unit,
    file: FileViewModel,
    bukaFile: (String) -> Unit,
    tabAwal: String?,
) {
    var tab by rememberSaveable(tabAwal) { mutableIntStateOf(SubTabKoleksi.entries.indexOfFirst { it.kode == tabAwal }.coerceAtLeast(0)) }
    val detail by vm.detail.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.tab_koleksi),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(16.dp),
        )
        PrimaryTabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.background) {
            listOf(R.string.tab_tersimpan, R.string.tab_riwayat_ai, R.string.tab_file_lokal).forEachIndexed { i, label ->
                Tab(
                    selected = tab == i,
                    onClick = { tab = i },
                    text = { Text(stringResource(label), maxLines = 1) },
                    unselectedContentColor = TeksRedup,
                )
            }
        }
        when (tab) {
            0 -> TabTersimpan(vm, tekanBookmark)
            1 -> TabRiwayat(riwayat, bukaRiwayat)
            else -> TabFileLokal(file, bukaFile)
        }
    }

    detail?.let { d ->
        LembarDetail(
            d, vm,
            hapus = { tekanBookmark(d.koleksi.konten) },
            buka = {
                vm.tutupDetail()
                bukaKonten(d.koleksi.konten)
            },
            ekspor = { ekspor(d.koleksi) },
        )
    }
}

@Composable
private fun TabTersimpan(vm: CollectionViewModel, tekanBookmark: (KunciKonten) -> Unit) {
    val state by vm.daftar.collectAsStateWithLifecycle()
    val saringan by vm.saringan.collectAsStateWithLifecycle()
    val tanpaSaringan = saringan == SaringanKoleksi()
    DaftarBertahap(
        state = state,
        kunci = KoleksiDto::idBookmark,
        segarkan = vm::segarkan,
        muatLagi = vm::muatLagi,
        teksKosong = stringResource(if (tanpaSaringan) R.string.koleksi_kosong else R.string.koleksi_tidak_cocok),
        teksGagal = stringResource(R.string.koleksi_gagal),
        tombolKosong = stringResource(if (state.gagal) R.string.coba_lagi else if (tanpaSaringan) R.string.muat_ulang else R.string.reset_filter),
        tekanKosong = vm::resetFilter,
        tekanCobaLagi = vm::cobaLagi,
        kepala = {
            item(key = "cari") {
                Spacer(Modifier.height(12.dp))
                KolomPencarian(saringan.q, vm::cari, null, {}, {}, petunjukKosong = R.string.cari_koleksi)
            }
            item(key = "chip") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipSaringan(stringResource(R.string.semua), saringan.jenis == null, { vm.pilihJenis(null) })
                    ChipSaringan(stringResource(R.string.berita), saringan.jenis == JenisKonten.BERITA, { vm.pilihJenis(JenisKonten.BERITA) })
                    ChipSaringan(stringResource(R.string.tab_jurnal), saringan.jenis == JenisKonten.JURNAL, { vm.pilihJenis(JenisKonten.JURNAL) })
                }
            }
        },
    ) { k -> KartuKoleksi(k, buka = { vm.bukaDetail(k) }, tekanBookmark) }
}

@Composable
private fun BadgeKoleksi(k: KoleksiDto, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        BadgeKategori(
            stringResource(if (k.type == JenisKonten.BERITA.kode) R.string.berita else R.string.tab_jurnal),
            latar = LatarBadge,
            warna = TeksAbuTerang,
        )
        BadgeKategori(k.category)
    }
}

// REQ-38: judul, badge jenis dan kategori, cuplikan catatan, tanggal disimpan.
@Composable
private fun KartuKoleksi(k: KoleksiDto, buka: () -> Unit, tekanBookmark: (KunciKonten) -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).clickable(onClick = buka)
            .padding(start = 12.dp, top = 4.dp, end = 4.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BadgeKoleksi(k, Modifier.weight(1f))
            IkonBookmark(k.konten, tekanBookmark)
        }
        Column(Modifier.padding(end = 8.dp)) {
            Text(k.title, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
            k.personalNote?.takeIf { it.isNotBlank() }?.let {
                Text("“$it”", fontSize = 13.sp, lineHeight = 19.sp, fontStyle = FontStyle.Italic, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            }
            Text(stringResource(R.string.disimpan_pada, Waktu.tanggal(k.createdAt)), fontSize = 12.sp, color = TeksRedup, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

// REQ-40: ringkasan konten asal, catatan, 'Buka Konten Asal', 'Edit Catatan', 'Ekspor', dan 'Hapus'.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarDetail(d: DetailKoleksiState, vm: CollectionViewModel, hapus: () -> Unit, buka: () -> Unit, ekspor: () -> Unit) {
    val k = d.koleksi
    ModalBottomSheet(
        onDismissRequest = vm::tutupDetail,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PermukaanKartu,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BadgeKoleksi(k)
            Text(k.title, fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.disimpan_pada, Waktu.tanggal(k.createdAt)), fontSize = 12.sp, color = TeksRedup)
            if (d.memuat) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            k.summary?.let { Text(it, fontSize = 14.sp, lineHeight = 21.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }

            Text(stringResource(R.string.catatan_pribadi), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            val draf = d.draf
            if (draf == null) {
                Text(k.personalNote?.takeIf { it.isNotBlank() } ?: stringResource(R.string.catatan_kosong), fontSize = 14.sp, lineHeight = 21.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                KolomCatatan(draf, vm::isiDraf, aktif = !d.sedangProses)
            }
            d.pesan?.let { Text(it.baca(LocalContext.current), color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }

            if (draf != null) {
                TombolUtama(stringResource(R.string.simpan), vm::simpanCatatan, sedangProses = d.sedangProses)
                TombolGaris(stringResource(R.string.batal), vm::batalEdit, aktif = !d.sedangProses)
            } else {
                TombolUtama(stringResource(R.string.buka_konten), buka)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    TextButton(onClick = vm::mulaiEdit) { Text(stringResource(R.string.edit_catatan)) }
                    TextButton(onClick = { ekspor(); vm.tutupDetail() }, enabled = k.summary != null) { Text(stringResource(R.string.ekspor)) }
                    TextButton(onClick = hapus) { Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}
