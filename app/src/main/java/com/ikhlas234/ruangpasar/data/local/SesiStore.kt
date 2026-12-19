package com.ikhlas234.ruangpasar.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ikhlas234.ruangpasar.data.remote.AuthData
import com.ikhlas234.ruangpasar.util.KriptoToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sesi")

// Akun tersimpan di layar Login (REQ-9): hanya nama dan email, tanpa kata sandi.
data class AkunTersimpan(val nama: String, val email: String)

// Pengguna yang sedang login. role menentukan elemen khusus ADMIN (REQ-13).
data class PenggunaSesi(val nama: String, val email: String, val role: String)

class SesiStore(context: Context) {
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
            it[AKUN_NAMA] = data.user.namaLengkap
            it[AKUN_EMAIL] = data.user.email
        }
    }

    suspend fun accessToken(): String? = store.data.first()[ACCESS]?.let(KriptoToken::dekripsi)

    val akunTersimpan: Flow<AkunTersimpan?> = store.data.map { p ->
        pasangan(p, AKUN_NAMA, AKUN_EMAIL)?.let { (nama, email) -> AkunTersimpan(nama, email) }
    }

    val pengguna: Flow<PenggunaSesi?> = store.data.map { p ->
        val role = p[ROLE]
        pasangan(p, NAMA, EMAIL)?.takeIf { role != null }
            ?.let { (nama, email) -> PenggunaSesi(nama, email, role!!) }
    }

    private fun pasangan(p: Preferences, a: Preferences.Key<String>, b: Preferences.Key<String>): Pair<String, String>? {
        return Pair(p[a] ?: return null, p[b] ?: return null)
    }

    private companion object {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val NAMA = stringPreferencesKey("nama")
        val EMAIL = stringPreferencesKey("email")
        val ROLE = stringPreferencesKey("role")
        val AKUN_NAMA = stringPreferencesKey("akun_nama")
        val AKUN_EMAIL = stringPreferencesKey("akun_email")
    }
}
