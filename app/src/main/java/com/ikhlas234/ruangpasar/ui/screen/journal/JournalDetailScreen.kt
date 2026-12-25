package com.ikhlas234.ruangpasar.ui.screen.journal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.ModeAlya
import com.ikhlas234.ruangpasar.ui.screen.komponen.BadgeKategori
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisMeta
import com.ikhlas234.ruangpasar.ui.screen.komponen.GambarBerita
import com.ikhlas234.ruangpasar.ui.screen.komponen.IsiArtikel
import com.ikhlas234.ruangpasar.ui.screen.komponen.JudulArtikel
import com.ikhlas234.ruangpasar.ui.screen.komponen.KerangkaDetail
import com.ikhlas234.ruangpasar.ui.screen.komponen.sudahDisimpan
import com.ikhlas234.ruangpasar.ui.screen.komponen.warnaTombolUtama
import com.ikhlas234.ruangpasar.ui.theme.LatarBadge
import com.ikhlas234.ruangpasar.ui.theme.TeksAbuTerang
import com.ikhlas234.ruangpasar.ui.viewmodel.JournalDetailViewModel
import com.ikhlas234.ruangpasar.util.EdisiJurnal
import com.ikhlas234.ruangpasar.util.Waktu

// Rute journal_detail/{id} (REQ-31, REQ-33, REQ-34)
@Composable
fun JournalDetailScreen(vm: JournalDetailViewModel, admin: Boolean, kembali: () -> Unit, tekanBookmark: (KunciKonten) -> Unit, edit: (Long) -> Unit, tanyaAlya: (KunciKonten, ModeAlya) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val j = state.isi
    val konten = KunciKonten(JenisKonten.JURNAL, j?.idJournal ?: 0)
    val tersimpan = sudahDisimpan(konten)
    KerangkaDetail(
        memuat = state.memuat && j == null,
        tidakAda = state.tidakAda,
        teksTidakAda = stringResource(R.string.jurnal_tidak_ada),
        tersimpan = tersimpan,
        admin = admin,
        menghapus = state.menghapus,
        judulHapus = stringResource(R.string.hapus_jurnal_tanya),
        kembali = kembali,
        tekanBookmark = { tekanBookmark(konten) },
        edit = { edit(konten.id) },
        hapus = vm::hapus,
    ) {
        if (j == null) return@KerangkaDetail
        GambarBerita(j.coverImageUrl, Modifier.fillMaxWidth().height(200.dp), RoundedCornerShape(12.dp))
        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BadgeKategori(j.category)
            val edisi = EdisiJurnal.entries.find { it.name == j.edition }?.let { stringResource(it.label) } ?: j.edition
            BadgeKategori(stringResource(R.string.edisi, edisi), latar = LatarBadge, warna = TeksAbuTerang)
        }
        JudulArtikel(j.title)
        BarisMeta(
            listOf(j.penulis.orEmpty(), Waktu.tanggal(j.createdAt), stringResource(R.string.menit_baca, j.readMinutes)).joinToString(" • ")
        )
        IsiArtikel(j.content.orEmpty())
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = { tekanBookmark(konten) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = CircleShape) {
            Icon(painterResource(if (tersimpan) R.drawable.ic_bookmark_isi else R.drawable.ic_bookmark), null, Modifier.size(18.dp))
            Text(stringResource(R.string.bookmark), modifier = Modifier.padding(start = 8.dp))
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { tanyaAlya(konten, ModeAlya.RINGKAS) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = CircleShape) {
                Text(stringResource(R.string.ringkas_ai))
            }
            Button(onClick = { tanyaAlya(konten, ModeAlya.TANYA) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = CircleShape, colors = warnaTombolUtama()) {
                Icon(painterResource(R.drawable.ic_alya), null, Modifier.size(18.dp))
                Text(stringResource(R.string.tanya_ai), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
