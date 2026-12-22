package com.ikhlas234.ruangpasar.ui.screen.news

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.screen.komponen.KerangkaFormKonten
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomKonten
import com.ikhlas234.ruangpasar.ui.screen.komponen.PilihKategori
import com.ikhlas234.ruangpasar.ui.screen.komponen.SakelarUnggulan
import com.ikhlas234.ruangpasar.ui.viewmodel.FieldKonten
import com.ikhlas234.ruangpasar.ui.viewmodel.NewsFormViewModel
import com.ikhlas234.ruangpasar.util.KategoriBerita

// Layar A2 dan A4 mockup ADMIN, rute news_form?id= (REQ-22, REQ-24)
@Composable
fun NewsFormScreen(vm: NewsFormViewModel, kembali: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val i = s.isian
    KerangkaFormKonten(stringResource(if (s.edit) R.string.edit_berita else R.string.tulis_berita), s, kembali, vm::kirim) {
        KolomKonten(i.judul, { v -> vm.ubah(FieldKonten.JUDUL) { it.copy(judul = v) } }, R.string.judul, s, FieldKonten.JUDUL, R.string.petunjuk_judul, maksimal = 200, hitung = true)
        PilihKategori(KategoriBerita.entries.map { it.name to it.label }, s, vm)
        KolomKonten(i.tag, { v -> vm.ubah(FieldKonten.TAG) { it.copy(tag = v) } }, R.string.tag_opsional, s, FieldKonten.TAG)
        KolomKonten(i.ringkasan, { v -> vm.ubah(FieldKonten.RINGKASAN) { it.copy(ringkasan = v) } }, R.string.ringkasan, s, FieldKonten.RINGKASAN, R.string.petunjuk_ringkasan, maksimal = 300, hitung = true, baris = 3)
        KolomKonten(i.isi, { v -> vm.ubah(FieldKonten.ISI) { it.copy(isi = v) } }, R.string.isi_berita, s, FieldKonten.ISI, R.string.petunjuk_isi_berita, hitung = true, baris = 6)
        KolomKonten(i.gambar, { v -> vm.ubah(FieldKonten.GAMBAR) { it.copy(gambar = v) } }, R.string.url_gambar, s, FieldKonten.GAMBAR, url = true)
        KolomKonten(i.sumber, { v -> vm.ubah(FieldKonten.SUMBER) { it.copy(sumber = v) } }, R.string.url_sumber, s, FieldKonten.SUMBER, url = true)
        SakelarUnggulan(R.string.jadikan_berita_unggulan, R.string.ket_berita_unggulan, s, vm)
    }
}
