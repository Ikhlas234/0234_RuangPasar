package com.ikhlas234.ruangpasar.util

import androidx.annotation.StringRes
import com.ikhlas234.ruangpasar.R

// Kategori jurnal (Tabel B.3), urutannya mengikuti chip pada mockup Jurnal.
enum class KategoriJurnal(@StringRes val label: Int) {
    EKONOMI_MAKRO(R.string.kategori_ekonomi_makro),
    PASAR_MODAL(R.string.kategori_pasar_modal),
    SAHAM_IDX(R.string.kategori_saham_idx),
    KRIPTO_WEB3(R.string.kategori_kripto_web3),
    TECH_GLOBAL(R.string.kategori_tech_global),
}

// Edisi jurnal (REQ-32)
enum class EdisiJurnal(@StringRes val label: Int) {
    PAGI(R.string.edisi_pagi),
    SIANG(R.string.edisi_siang),
    SORE(R.string.edisi_sore),
}

// Label kategori untuk kode dari server (berita dan jurnal memakai sebagian kode yang sama).
@StringRes
fun labelKategori(kode: String): Int? =
    KategoriBerita.entries.find { it.name == kode }?.label ?: KategoriJurnal.entries.find { it.name == kode }?.label
