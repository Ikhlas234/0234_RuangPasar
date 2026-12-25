package com.ikhlas234.ruangpasar.data.repository

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.ikhlas234.ruangpasar.data.local.SesiStore
import com.ikhlas234.ruangpasar.util.AlertBerita
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// REQ-70: Gelap adalah bawaan, sesuai mockup.
enum class TemaAplikasi { GELAP, TERANG, SISTEM }

// REQ-70: Bahasa Indonesia adalah bawaan (values/strings.xml), English ada di values-en/strings.xml.
enum class BahasaAplikasi(val kode: String) { INDONESIA("id"), ENGLISH("en") }

// Preferensi aplikasi (SRS 3.7, Gambar 29), disimpan di DataStore perangkat.
interface SettingsRepository {
    val tema: Flow<TemaAplikasi>
    val bahasa: Flow<BahasaAplikasi>
    val gayaJawaban: Flow<String>
    val kunciBiometrik: Flow<Boolean>

    // Pilihan pengguna untuk Alert Berita Pasar (REQ-68)
    val alertBerita: Flow<Boolean>

    suspend fun aturTema(tema: TemaAplikasi)
    suspend fun aturBahasa(bahasa: BahasaAplikasi)
    suspend fun aturGayaJawaban(gaya: String)
    suspend fun aturKunciBiometrik(aktif: Boolean)

    // Mengganti bahasa string resource. Android membuat ulang layar dengan bahasa yang baru.
    fun terapkanBahasa(bahasa: BahasaAplikasi)

    suspend fun aturAlertBerita(nyala: Boolean)
    fun notifikasiDiizinkan(): Boolean

    // true hanya pada panggilan pertama, supaya dialog izin otomatis muncul satu kali.
    suspend fun tandaiIzinDiminta(): Boolean

    // Memulai atau membatalkan pengecekan berita tiap 15 menit.
    suspend fun jadwalkanAlert(nyala: Boolean)
}

class SettingsRepositoryImpl(private val context: Context, private val sesi: SesiStore) : SettingsRepository {
    override val tema = sesi.tema.map { nama -> TemaAplikasi.entries.find { it.name == nama } ?: TemaAplikasi.GELAP }
    override val bahasa = sesi.bahasa.map { kode -> BahasaAplikasi.entries.find { it.kode == kode } ?: BahasaAplikasi.INDONESIA }
    override val gayaJawaban = sesi.gayaJawaban
    override val kunciBiometrik = sesi.kunciBiometrik
    override val alertBerita = sesi.alertBerita

    override suspend fun aturTema(tema: TemaAplikasi) = sesi.aturTema(tema.name)
    override suspend fun aturBahasa(bahasa: BahasaAplikasi) = sesi.aturBahasa(bahasa.kode)
    override suspend fun aturGayaJawaban(gaya: String) = sesi.aturGayaJawaban(gaya)
    override suspend fun aturKunciBiometrik(aktif: Boolean) = sesi.aturKunciBiometrik(aktif)

    // SRS 2.4: bahasa per-aplikasi dari AppCompat, terpisah dari bahasa HP.
    override fun terapkanBahasa(bahasa: BahasaAplikasi) {
        if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != bahasa.kode) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(bahasa.kode))
        }
    }

    override suspend fun aturAlertBerita(nyala: Boolean) = sesi.aturAlertBerita(nyala)
    override fun notifikasiDiizinkan() = AlertBerita.diizinkan(context)
    override suspend fun tandaiIzinDiminta() = sesi.tandaiIzinDiminta()

    override suspend fun jadwalkanAlert(nyala: Boolean) {
        if (nyala) {
            sesi.mulaiPeriksa()
            AlertBerita.jadwalkan(context)
        } else {
            AlertBerita.batalkan(context)
            sesi.berhentiPeriksa()
        }
    }
}
