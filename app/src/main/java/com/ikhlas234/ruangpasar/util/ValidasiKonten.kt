package com.ikhlas234.ruangpasar.util

import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.viewmodel.FieldKonten
import com.ikhlas234.ruangpasar.ui.viewmodel.IsianKonten
import java.net.URI
import java.net.URISyntaxException

// Aturan REQ-22 (berita, isi minimal 100) dan REQ-32 (jurnal, isi minimal 200), sama dengan backend.
object ValidasiKonten {

    fun periksa(i: IsianKonten, minimalIsi: Int): Map<FieldKonten, Teks> = buildMap {
        if (i.judul.trim().length !in 10..200) put(FieldKonten.JUDUL, Teks.Sumber(R.string.galat_judul))
        if (i.kategori == null) put(FieldKonten.KATEGORI, Teks.Sumber(R.string.galat_kategori))
        if (i.tag.trim().removePrefix("#").length > 50) put(FieldKonten.TAG, Teks.Sumber(R.string.galat_tag))
        if (i.ringkasan.trim().length !in 20..300) put(FieldKonten.RINGKASAN, Teks.Sumber(R.string.galat_ringkasan))
        if (i.isi.trim().length < minimalIsi) put(FieldKonten.ISI, Teks.Sumber(R.string.galat_isi, minimalIsi.toLong()))
        if (!urlKosongAtauValid(i.gambar)) put(FieldKonten.GAMBAR, Teks.Sumber(R.string.galat_url))
        if (!urlKosongAtauValid(i.sumber)) put(FieldKonten.SUMBER, Teks.Sumber(R.string.galat_url))
    }

    fun urlKosongAtauValid(url: String): Boolean {
        val u = url.trim()
        if (u.isEmpty()) return true
        if (u.length > 500) return false
        return try {
            val alamat = URI(u)
            alamat.scheme?.lowercase() in setOf("http", "https") && alamat.host?.contains('.') == true
        } catch (e: URISyntaxException) {
            false
        }
    }
}
