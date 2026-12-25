package com.ikhlas234.ruangpasar.ui.screen.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.ModeAlya
import com.ikhlas234.ruangpasar.ui.screen.komponen.BadgeKategori
import com.ikhlas234.ruangpasar.ui.screen.komponen.ChipSaringan
import com.ikhlas234.ruangpasar.ui.screen.komponen.DaftarBertahap
import com.ikhlas234.ruangpasar.ui.screen.komponen.GambarBerita
import com.ikhlas234.ruangpasar.ui.screen.komponen.IkonBookmark
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomPencarian
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.LatarSambutan
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.JournalViewModel
import com.ikhlas234.ruangpasar.util.EdisiJurnal
import com.ikhlas234.ruangpasar.util.KategoriJurnal
import com.ikhlas234.ruangpasar.util.Waktu

// Layar 8 mockup USER dan A5 ADMIN, rute journal (REQ-27 sampai REQ-29, REQ-34, REQ-35)
@Composable
fun JournalScreen(vm: JournalViewModel, admin: Boolean, bukaJurnal: (Long) -> Unit, tekanBookmark: (KunciKonten) -> Unit, tulis: () -> Unit, tanyaAlya: (KunciKonten, ModeAlya) -> Unit) {
    val state by vm.daftar.collectAsStateWithLifecycle()
    val saringan by vm.saringan.collectAsStateWithLifecycle()
    val terbaru by vm.terbaru.collectAsStateWithLifecycle()

    DaftarBertahap(
        state = state,
        kunci = JurnalDto::idJournal,
        segarkan = vm::segarkan,
        muatLagi = vm::muatLagi,
        teksKosong = stringResource(R.string.jurnal_kosong),
        teksGagal = stringResource(R.string.jurnal_gagal),
        tombolKosong = stringResource(if (state.gagal) R.string.coba_lagi else R.string.reset_filter),
        tekanKosong = vm::lihatArsip,
        tekanCobaLagi = vm::cobaLagi,
        kepala = {
            item(key = "judul") {
                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.jurnal_judul),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        // REQ-27: label edisi jurnal terbaru dan jadwal terbit
                        terbaru?.let { j ->
                            Text(
                                stringResource(R.string.jurnal_edisi, edisi(j.edition), Waktu.tanggal(j.createdAt)),
                                fontSize = 12.sp,
                                color = TeksRedup,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        Text(stringResource(R.string.jurnal_jadwal), fontSize = 12.sp, color = TeksRedup)
                    }
                    // REQ-34: hanya untuk ADMIN.
                    if (admin) IconButton(onClick = tulis) {
                        Icon(painterResource(R.drawable.ic_pena), stringResource(R.string.tulis_jurnal))
                    }
                }
            }
            item(key = "cari") {
                KolomPencarian(saringan.q, vm::cari, null, {}, {}, petunjukKosong = R.string.cari_jurnal)
            }
            item(key = "chip") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { ChipSaringan(stringResource(R.string.semua_jurnal), saringan.kategori == null, { vm.pilihKategori(null) }) }
                    items(KategoriJurnal.entries) { k ->
                        ChipSaringan(stringResource(k.label), saringan.kategori == k, { vm.pilihKategori(k) })
                    }
                }
            }
            state.unggulan?.let { j ->
                item(key = "unggulan") { KartuJurnalUnggulan(j, buka = { bukaJurnal(j.idJournal) }, tekanBookmark, ringkas = { tanyaAlya(KunciKonten(JenisKonten.JURNAL, j.idJournal), ModeAlya.RINGKAS) }) }
            }
            item(key = "koleksi") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.koleksi_jurnal),
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(onClick = vm::lihatArsip) { Text(stringResource(R.string.lihat_arsip), fontSize = 13.sp) }
                }
            }
        },
    ) { jurnal -> KartuJurnal(jurnal, buka = { bukaJurnal(jurnal.idJournal) }, tekanBookmark, tanya = { tanyaAlya(KunciKonten(JenisKonten.JURNAL, jurnal.idJournal), ModeAlya.TANYA) }) }
}

@Composable
private fun edisi(kode: String) = EdisiJurnal.entries.find { it.name == kode }?.let { stringResource(it.label) } ?: kode

// REQ-28: sampul, penulis, judul, ringkasan, badge kategori, badge 'TL;DR AI Ready', tombol 'Baca Jurnal'.
@Composable
private fun KartuJurnalUnggulan(j: JurnalDto, buka: () -> Unit, tekanBookmark: (KunciKonten) -> Unit, ringkas: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).clickable(onClick = buka)) {
        GambarBerita(j.coverImageUrl, Modifier.fillMaxWidth().height(150.dp), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeKategori(j.category)
                // REQ-28: membuka Alya AI mode RINGKAS
                AssistChip(
                    onClick = ringkas,
                    label = { Text(stringResource(R.string.tldr_ai), fontSize = 12.sp) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_alya), null, Modifier.size(16.dp)) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = LatarSambutan,
                        labelColor = DiAtasChipAktif,
                        leadingIconContentColor = DiAtasChipAktif,
                    ),
                    border = null,
                )
                Spacer(Modifier.weight(1f))
                IkonBookmark(KunciKonten(JenisKonten.JURNAL, j.idJournal), tekanBookmark)
            }
            Text(j.title, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(j.penulis.orEmpty(), fontSize = 12.sp, color = TeksRedup, modifier = Modifier.padding(top = 4.dp))
            Text(
                j.summary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
            )
            TombolUtama(stringResource(R.string.baca_jurnal), buka)
        }
    }
}

// REQ-29: badge kategori, waktu baca, judul, ringkasan dua baris, penulis dan tanggal, tombol 'Tanya AI' dan 'Baca'.
@Composable
private fun KartuJurnal(j: JurnalDto, buka: () -> Unit, tekanBookmark: (KunciKonten) -> Unit, tanya: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).clickable(onClick = buka).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BadgeKategori(j.category)
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_jam), null, Modifier.size(14.dp), tint = TeksRedup)
                Text(stringResource(R.string.menit_baca, j.readMinutes), fontSize = 12.sp, color = TeksRedup, modifier = Modifier.padding(start = 4.dp))
            }
            IkonBookmark(KunciKonten(JenisKonten.JURNAL, j.idJournal), tekanBookmark)
        }
        Text(
            j.title,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            j.summary,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                listOfNotNull(j.penulis, Waktu.tanggal(j.createdAt)).joinToString(" • "),
                fontSize = 12.sp,
                color = TeksRedup,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(onClick = tanya, modifier = Modifier.padding(end = 8.dp)) { Text(stringResource(R.string.tanya_ai), fontSize = 13.sp) }
            FilledTonalButton(
                onClick = buka,
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = ChipAktif, contentColor = DiAtasChipAktif),
            ) { Text(stringResource(R.string.baca), fontSize = 13.sp) }
        }
    }
}
