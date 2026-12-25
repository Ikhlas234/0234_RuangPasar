package com.ikhlas234.ruangpasar.util

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.annotation.StringRes
import com.ikhlas234.ruangpasar.R
import java.util.Locale

// Teks untuk layar: dari string resource (REQ-70) atau pesan dari backend.
sealed interface Teks {
    data class Sumber(@StringRes val id: Int, val angka: Long? = null, val teks: String? = null) : Teks
    data class Isi(val nilai: String) : Teks

    fun baca(context: Context): String = when (this) {
        is Sumber -> (angka ?: teks)?.let { context.getString(id, it) } ?: context.getString(id)
        is Isi -> PesanServer.terjemahkan(context, nilai)
    }
}

private val INDONESIA: Locale = Locale.forLanguageTag("id-ID")

// REQ-70: nama bulan, nama hari, dan koma desimal mengikuti Bahasa Aplikasi.
fun bahasaAplikasi(): Locale = if (Locale.getDefault().language == "en") Locale.ENGLISH else INDONESIA

// Backend selalu membalas dalam Bahasa Indonesia. Bila Bahasa Aplikasi English, pesan yang dikenal
// diganti dengan string resource-nya; pesan lain ditampilkan apa adanya.
private object PesanServer {
    private val DIKENAL = listOf(
        R.string.server_login_salah, R.string.server_login_batas, R.string.server_email_terdaftar,
        R.string.server_admin_google, R.string.server_google_tidak_valid, R.string.server_data_tidak_valid,
        R.string.server_galat, R.string.server_tanpa_akses, R.string.server_sandi_lama_salah,
        R.string.server_sandi_salah, R.string.server_admin_hapus, R.string.server_berita_dihapus,
        R.string.server_jurnal_dihapus, R.string.server_koleksi_dihapus, R.string.server_koleksi_ada,
        R.string.server_koleksi_tidak_ada, R.string.server_konten_tidak_ada, R.string.server_alya_gagal,
        R.string.server_alya_batas, R.string.server_riwayat_dihapus, R.string.berita_tidak_ada,
        R.string.jurnal_tidak_ada, R.string.riwayat_tidak_ada, R.string.galat_email, R.string.galat_nama,
        R.string.galat_sandi_kosong, R.string.galat_judul, R.string.galat_tag, R.string.galat_ringkasan,
        R.string.galat_catatan, R.string.disclaimer_lengkap,
    )

    fun terjemahkan(context: Context, pesan: String): String {
        if (context.resources.configuration.locales[0].language != "en") return pesan
        val indonesia = context.createConfigurationContext(
            Configuration(context.resources.configuration).apply { setLocales(LocaleList(INDONESIA)) }
        )
        return DIKENAL.find { indonesia.getString(it) == pesan }?.let(context::getString) ?: pesan
    }
}
