package com.ikhlas234.ruangpasar.util

import androidx.annotation.StringRes
import com.ikhlas234.ruangpasar.R

// 7 kategori berita yang juga menjadi pilihan minat (REQ-3, Tabel B.3).
enum class KategoriBerita(@StringRes val label: Int) {
    SAHAM_IDX(R.string.kategori_saham_idx),
    KRIPTO_WEB3(R.string.kategori_kripto_web3),
    REKSADANA(R.string.kategori_reksadana),
    EKONOMI_MAKRO(R.string.kategori_ekonomi_makro),
    PERBANKAN(R.string.kategori_perbankan),
    REGULASI(R.string.kategori_regulasi),
    EDUKASI(R.string.kategori_edukasi),
}
