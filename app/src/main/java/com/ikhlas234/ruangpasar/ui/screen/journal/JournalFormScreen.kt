package com.ikhlas234.ruangpasar.ui.screen.journal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.screen.komponen.KerangkaFormKonten
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomKonten
import com.ikhlas234.ruangpasar.ui.screen.komponen.PilihEdisi
import com.ikhlas234.ruangpasar.ui.screen.komponen.PilihKategori
import com.ikhlas234.ruangpasar.ui.screen.komponen.SakelarUnggulan
import com.ikhlas234.ruangpasar.ui.viewmodel.FieldKonten
import com.ikhlas234.ruangpasar.ui.viewmodel.JournalFormViewModel
import com.ikhlas234.ruangpasar.util.KategoriJurnal

// Layar A6 mockup ADMIN, rute journal_form?id= (REQ-32, REQ-33)
@Composable
fun JournalFormScreen(vm: JournalFormViewModel, kembali: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val i = s.isian
    KerangkaFormKonten(stringResource(if (s.edit) R.string.edit_jurnal else R.string.tulis_jurnal), s, kembali, vm::kirim) {
        KolomKonten(i.judul, { v -> vm.ubah(FieldKonten.JUDUL) { it.copy(judul = v) } }, R.string.judul, s, FieldKonten.JUDUL, R.string.petunjuk_judul, maksimal = 200, hitung = true)
        PilihKategori(KategoriJurnal.entries.map { it.name to it.label }, s, vm)
        PilihEdisi(s, vm)
        KolomKonten(i.ringkasan, { v -> vm.ubah(FieldKonten.RINGKASAN) { it.copy(ringkasan = v) } }, R.string.ringkasan, s, FieldKonten.RINGKASAN, R.string.petunjuk_ringkasan, maksimal = 300, hitung = true, baris = 3)
        KolomKonten(i.isi, { v -> vm.ubah(FieldKonten.ISI) { it.copy(isi = v) } }, R.string.isi_jurnal, s, FieldKonten.ISI, R.string.petunjuk_isi_jurnal, hitung = true, baris = 6)
        KolomKonten(i.gambar, { v -> vm.ubah(FieldKonten.GAMBAR) { it.copy(gambar = v) } }, R.string.url_sampul, s, FieldKonten.GAMBAR, url = true)
        SakelarUnggulan(R.string.jadikan_jurnal_unggulan, R.string.ket_jurnal_unggulan, s, vm)
    }
}
