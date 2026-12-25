package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.repository.BahasaAplikasi
import com.ikhlas234.ruangpasar.data.repository.SettingsRepository
import com.ikhlas234.ruangpasar.data.repository.TemaAplikasi
import kotlinx.coroutines.flow.MutableStateFlow

// Pengganti DataStore untuk uji preferensi.
class PengaturanTiruan(kunci: Boolean = false) : SettingsRepository {
    override val tema = MutableStateFlow(TemaAplikasi.GELAP)
    override val bahasa = MutableStateFlow(BahasaAplikasi.INDONESIA)
    override val gayaJawaban = MutableStateFlow("RINGKAS")
    override val kunciBiometrik = MutableStateFlow(kunci)
    val bahasaDiterapkan = mutableListOf<BahasaAplikasi>()
    override suspend fun aturTema(tema: TemaAplikasi) { this.tema.value = tema }
    override suspend fun aturBahasa(bahasa: BahasaAplikasi) { this.bahasa.value = bahasa }
    override suspend fun aturGayaJawaban(gaya: String) { gayaJawaban.value = gaya }
    override suspend fun aturKunciBiometrik(aktif: Boolean) { kunciBiometrik.value = aktif }
    override fun terapkanBahasa(bahasa: BahasaAplikasi) { bahasaDiterapkan += bahasa }

    override val alertBerita = MutableStateFlow(true)
    var diizinkan = true
    private var sudahDiminta = false
    val jadwal = mutableListOf<Boolean>()
    override suspend fun aturAlertBerita(nyala: Boolean) { alertBerita.value = nyala }
    override fun notifikasiDiizinkan() = diizinkan
    override suspend fun tandaiIzinDiminta() = !sudahDiminta.also { sudahDiminta = true }
    override suspend fun jadwalkanAlert(nyala: Boolean) { jadwal += nyala }
}
