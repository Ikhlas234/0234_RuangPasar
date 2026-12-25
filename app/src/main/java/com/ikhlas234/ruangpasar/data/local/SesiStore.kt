package com.ikhlas234.ruangpasar.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ikhlas234.ruangpasar.data.remote.AuthData
import com.ikhlas234.ruangpasar.data.remote.SimpananToken
import com.ikhlas234.ruangpasar.util.KriptoToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sesi")

// Akun tersimpan di layar Login (REQ-9): hanya nama dan email, tanpa kata sandi.
data class AkunTersimpan(val nama: String, val email: String)

// Pengguna yang sedang login. role menentukan elemen khusus ADMIN (REQ-13).
// perluMinat = akun Google baru yang belum menyelesaikan Pilih Minat (REQ-8).
data class PenggunaSesi(val nama: String, val email: String, val role: String, val perluMinat: Boolean = false)

class SesiStore(context: Context) : SimpananToken {
    private val store = context.applicationContext.dataStore

    // REQ-9 dan REQ-10: token terenkripsi, akun terakhir disimpan untuk login berikutnya.
    suspend fun simpan(data: AuthData) {
        val access = KriptoToken.enkripsi(data.accessToken)
        val refresh = KriptoToken.enkripsi(data.refreshToken)
        store.edit {
            it[ACCESS] = access
            it[REFRESH] = refresh
            it[NAMA] = data.user.namaLengkap
            it[EMAIL] = data.user.email
            it[ROLE] = data.user.role
            it[PERLU_MINAT] = data.isNew || data.user.interests.isEmpty()
            it[AKUN_NAMA] = data.user.namaLengkap
            it[AKUN_EMAIL] = data.user.email
            it.remove(SESI_BERAKHIR)
        }
    }

    override suspend fun accessToken(): String? = store.data.first()[ACCESS]?.let(KriptoToken::dekripsi)

    override suspend fun refreshToken(): String? = store.data.first()[REFRESH]?.let(KriptoToken::dekripsi)

    override suspend fun simpanToken(access: String, refresh: String) {
        val accessTersandi = KriptoToken.enkripsi(access)
        val refreshTersandi = KriptoToken.enkripsi(refresh)
        store.edit {
            it[ACCESS] = accessTersandi
            it[REFRESH] = refreshTersandi
        }
    }

    // REQ-11, REQ-12: token dan data pengguna dihapus. Akun tersimpan (REQ-9) tetap ada.
    override suspend fun hapusSesi(beriTahuNanti: Boolean) {
        store.edit { p ->
            listOf(ACCESS, REFRESH, NAMA, EMAIL, ROLE, PERLU_MINAT, TERAKHIR_PERIKSA).forEach { p.remove(it) }
            if (beriTahuNanti) p[SESI_BERAKHIR] = true
        }
    }

    // REQ-11: true satu kali bila sesi berakhir saat aplikasi ditutup.
    suspend fun ambilTandaBerakhir(): Boolean {
        var ada = false
        store.edit {
            ada = it[SESI_BERAKHIR] == true
            it.remove(SESI_BERAKHIR)
        }
        return ada
    }

    suspend fun adaRefreshToken(): Boolean = store.data.first().contains(REFRESH)

    suspend fun minatSelesai() {
        store.edit { it[PERLU_MINAT] = false }
    }

    val akunTersimpan: Flow<AkunTersimpan?> = store.data.map { p ->
        pasangan(p, AKUN_NAMA, AKUN_EMAIL)?.let { (nama, email) -> AkunTersimpan(nama, email) }
    }.distinctUntilChanged()

    val pengguna: Flow<PenggunaSesi?> = store.data.map { p ->
        val role = p[ROLE]
        pasangan(p, NAMA, EMAIL)?.takeIf { role != null }
            ?.let { (nama, email) -> PenggunaSesi(nama, email, role!!, p[PERLU_MINAT] == true) }
    }.distinctUntilChanged()

    // REQ-69: waktu terakhir riwayat Notifikasi dilihat (epoch milidetik). Dicatat per akun, supaya ADMIN
    // dan USER yang bergantian memakai satu HP tidak saling menghapus tanda 'Baru'.
    val notifikasiDilihat: Flow<Long?> =
        store.data.map { p -> p[EMAIL]?.let { p[kunciDilihat(it)] } }.distinctUntilChanged()

    // Berita yang sudah dilihat tidak perlu diberitahukan lagi, jadi waktu pengecekan ikut maju.
    suspend fun tandaiDilihat(waktu: Long) {
        store.edit { p ->
            p[EMAIL]?.let { p[kunciDilihat(it)] = waktu }
            if (TERAKHIR_PERIKSA in p) p[TERAKHIR_PERIKSA] = waktu
        }
    }

    // REQ-68: waktu pengecekan berita terakhir (last_check). Hanya ada selama Alert Berita menyala.
    suspend fun terakhirPeriksa(): Long? = store.data.first()[TERAKHIR_PERIKSA]

    suspend fun mulaiPeriksa() {
        store.edit { if (TERAKHIR_PERIKSA !in it) it[TERAKHIR_PERIKSA] = System.currentTimeMillis() }
    }

    suspend fun tandaiDiperiksa(waktu: Long) {
        store.edit { if (TERAKHIR_PERIKSA in it) it[TERAKHIR_PERIKSA] = waktu }
    }

    suspend fun berhentiPeriksa() {
        store.edit { it.remove(TERAKHIR_PERIKSA) }
    }

    // REQ-68: menyala bawaan, kecuali pengguna pernah mematikannya.
    val alertBerita: Flow<Boolean> = store.data.map { it[ALERT_BERITA] != false }.distinctUntilChanged()

    suspend fun aturAlertBerita(nyala: Boolean) {
        store.edit { it[ALERT_BERITA] = nyala }
    }

    // Dialog izin notifikasi hanya diminta otomatis satu kali: true pada panggilan pertama saja.
    suspend fun tandaiIzinDiminta(): Boolean {
        var pertama = false
        store.edit {
            pertama = it[IZIN_DIMINTA] != true
            it[IZIN_DIMINTA] = true
        }
        return pertama
    }

    // REQ-65: nama di kartu sambutan dan akun tersimpan ikut berubah setelah profil diedit.
    suspend fun perbaruiPengguna(nama: String, email: String, role: String) {
        store.edit {
            it[NAMA] = nama
            it[EMAIL] = email
            it[ROLE] = role
            if (it[AKUN_EMAIL] == email) it[AKUN_NAMA] = nama
        }
    }

    // REQ-73: token, akun tersimpan, dan seluruh preferensi dihapus.
    suspend fun hapusSemua() {
        store.edit { it.clear() }
    }

    // REQ-67: Kunci Aplikasi Biometrik
    val kunciBiometrik: Flow<Boolean> = store.data.map { it[KUNCI_BIOMETRIK] == true }.distinctUntilChanged()

    suspend fun aturKunciBiometrik(aktif: Boolean) {
        store.edit { it[KUNCI_BIOMETRIK] = aktif }
    }

    suspend fun aturGayaJawaban(gaya: String) {
        store.edit { it[GAYA_JAWABAN] = gaya }
    }

    // REQ-70: nama TemaAplikasi dan kode BahasaAplikasi. null = belum pernah dipilih.
    val tema: Flow<String?> = store.data.map { it[TEMA] }.distinctUntilChanged()
    val bahasa: Flow<String?> = store.data.map { it[BAHASA] }.distinctUntilChanged()

    suspend fun aturTema(tema: String) {
        store.edit { it[TEMA] = tema }
    }

    suspend fun aturBahasa(kode: String) {
        store.edit { it[BAHASA] = kode }
    }

    // REQ-55: gaya jawaban Alya AI, RINGKAS (bawaan) atau DETAIL. Diubah dari Pengaturan Alya AI.
    val gayaJawaban: Flow<String> = store.data.map { it[GAYA_JAWABAN] ?: "RINGKAS" }.distinctUntilChanged()

    private fun kunciDilihat(email: String) = longPreferencesKey("notifikasi_dilihat_$email")

    private fun pasangan(p: Preferences, a: Preferences.Key<String>, b: Preferences.Key<String>): Pair<String, String>? {
        return Pair(p[a] ?: return null, p[b] ?: return null)
    }

    private companion object {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val NAMA = stringPreferencesKey("nama")
        val EMAIL = stringPreferencesKey("email")
        val ROLE = stringPreferencesKey("role")
        val PERLU_MINAT = booleanPreferencesKey("perlu_minat")
        val TERAKHIR_PERIKSA = longPreferencesKey("terakhir_periksa")
        val ALERT_BERITA = booleanPreferencesKey("alert_berita")
        val IZIN_DIMINTA = booleanPreferencesKey("izin_notifikasi_diminta")
        val SESI_BERAKHIR = booleanPreferencesKey("sesi_berakhir")
        val KUNCI_BIOMETRIK = booleanPreferencesKey("kunci_biometrik")
        val GAYA_JAWABAN = stringPreferencesKey("gaya_jawaban")
        val TEMA = stringPreferencesKey("tema")
        val BAHASA = stringPreferencesKey("bahasa")
        val AKUN_NAMA = stringPreferencesKey("akun_nama")
        val AKUN_EMAIL = stringPreferencesKey("akun_email")
    }
}
