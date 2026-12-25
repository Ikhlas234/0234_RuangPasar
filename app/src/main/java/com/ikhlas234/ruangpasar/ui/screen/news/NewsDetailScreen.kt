package com.ikhlas234.ruangpasar.ui.screen.news

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.ikhlas234.ruangpasar.ui.screen.komponen.bukaTautan
import com.ikhlas234.ruangpasar.ui.screen.komponen.konteks
import com.ikhlas234.ruangpasar.ui.screen.komponen.sudahDisimpan
import com.ikhlas234.ruangpasar.ui.screen.komponen.warnaTombolUtama
import com.ikhlas234.ruangpasar.ui.theme.TeksAbuTerang
import com.ikhlas234.ruangpasar.ui.viewmodel.NewsDetailViewModel
import com.ikhlas234.ruangpasar.util.Waktu

// Layar 7 mockup USER dan A3 ADMIN, rute news_detail/{id} (REQ-20, REQ-21, REQ-24)
@Composable
fun NewsDetailScreen(vm: NewsDetailViewModel, admin: Boolean, kembali: () -> Unit, sumberGagal: () -> Unit, tekanBookmark: (KunciKonten) -> Unit, edit: (Long) -> Unit, tanyaAlya: (KunciKonten, ModeAlya) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val b = state.isi
    val konten = KunciKonten(JenisKonten.BERITA, b?.idNews ?: 0)
    val tersimpan = sudahDisimpan(konten)
    val context = konteks()
    KerangkaDetail(
        memuat = state.memuat && b == null,
        tidakAda = state.tidakAda,
        teksTidakAda = stringResource(R.string.berita_tidak_ada),
        tersimpan = tersimpan,
        admin = admin,
        menghapus = state.menghapus,
        judulHapus = stringResource(R.string.hapus_berita_tanya),
        kembali = kembali,
        tekanBookmark = { tekanBookmark(konten) },
        edit = { edit(konten.id) },
        hapus = vm::hapus,
    ) {
        if (b == null) return@KerangkaDetail
        GambarBerita(b.imageUrl, Modifier.fillMaxWidth().height(200.dp), RoundedCornerShape(12.dp))
        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            BadgeKategori(b.category)
            b.tagLabel?.let { Text("#" + it.removePrefix("#"), fontSize = 12.sp, color = TeksAbuTerang) }
        }
        JudulArtikel(b.title)
        BarisMeta(
            listOf(stringResource(R.string.oleh, b.penulis.orEmpty()), Waktu.tanggal(b.createdAt), stringResource(R.string.menit_baca, b.readMinutes))
                .joinToString(" • ")
        )
        IsiArtikel(b.content.orEmpty())
        b.sourceUrl?.let { url ->
            TextButton(onClick = { bukaTautan(context, url, sumberGagal) }, modifier = Modifier.padding(top = 8.dp)) {
                Icon(painterResource(R.drawable.ic_buka_tautan), null, Modifier.size(18.dp))
                Text(stringResource(R.string.baca_sumber), modifier = Modifier.padding(start = 8.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { tekanBookmark(konten) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = CircleShape) {
                Icon(painterResource(if (tersimpan) R.drawable.ic_bookmark_isi else R.drawable.ic_bookmark), null, Modifier.size(18.dp))
                Text(stringResource(R.string.bookmark), modifier = Modifier.padding(start = 8.dp))
            }
            Button(onClick = { tanyaAlya(konten, ModeAlya.TANYA) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = CircleShape, colors = warnaTombolUtama()) {
                Icon(painterResource(R.drawable.ic_alya), null, Modifier.size(18.dp))
                Text(stringResource(R.string.tanya_ai), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
