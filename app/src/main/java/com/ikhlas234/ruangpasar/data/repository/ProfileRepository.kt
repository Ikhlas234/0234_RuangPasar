package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.local.SesiStore
import com.ikhlas234.ruangpasar.data.remote.AuthApi
import com.ikhlas234.ruangpasar.data.remote.HapusAkunRequest
import com.ikhlas234.ruangpasar.data.remote.PembaruToken
import com.ikhlas234.ruangpasar.data.remote.UbahProfilRequest
import com.ikhlas234.ruangpasar.data.remote.UbahSandiRequest
import com.ikhlas234.ruangpasar.data.remote.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine

interface ProfileRepository {
    val profil: Flow<UserDto?>
    val pengguna: Flow<PenggunaSesi?>

    // Nama atau minat baru saja diubah, supaya feed 'Untukmu' dimuat ulang (3.7.2).
    val diubah: SharedFlow<Unit>
    val gayaJawaban: Flow<String>
    val kunciBiometrik: Flow<Boolean>

    suspend fun muat(): Hasil<UserDto>
    suspend fun ubah(nama: String, minat: List<String>): Hasil<UserDto>
    suspend fun ubahSandi(lama: String, baru: String): Hasil<Unit>
    suspend fun hapusAkun(kataSandi: String?): Hasil<String>
    suspend fun aturGayaJawaban(gaya: String)
    suspend fun aturKunciBiometrik(aktif: Boolean)
}

// SRS 3.7: profil di server, preferensi di DataStore.
class ProfileRepositoryImpl(
    private val api: AuthApi,
    private val sesi: SesiStore,
    private val pembaru: PembaruToken,
    private val file: LocalFileRepository,
) : ProfileRepository {

    private val _profil = MutableStateFlow<UserDto?>(null)
    override val pengguna = sesi.pengguna

    // Profil akun sebelumnya tidak pernah ditampilkan setelah ganti akun.
    override val profil = combine(_profil, sesi.pengguna) { p, s -> p?.takeIf { it.email == s?.email } }

    private val _diubah = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    override val diubah = _diubah.asSharedFlow()
    override val gayaJawaban = sesi.gayaJawaban
    override val kunciBiometrik = sesi.kunciBiometrik

    override suspend fun muat() = panggil { api.profil() }.catat()

    override suspend fun ubah(nama: String, minat: List<String>) =
        panggil { api.ubahProfil(UbahProfilRequest(nama.trim(), minat)) }.catat()
            .also { if (it is Hasil.Berhasil) _diubah.tryEmit(Unit) }

    // REQ-66: refresh token lama dicabut server, jadi pasangan token baru langsung disimpan.
    override suspend fun ubahSandi(lama: String, baru: String): Hasil<Unit> =
        when (val hasil = panggil { api.ubahSandi(UbahSandiRequest(lama, baru)) }) {
            is Hasil.Berhasil -> {
                pembaru.denganKunci { sesi.simpanToken(hasil.data.accessToken, hasil.data.refreshToken) }
                Hasil.Berhasil(Unit)
            }
            is Hasil.Gagal -> hasil
            Hasil.TidakTerhubung -> Hasil.TidakTerhubung
        }

    // REQ-73: data di perangkat hanya dihapus bila server sudah menghapus akunnya.
    override suspend fun hapusAkun(kataSandi: String?): Hasil<String> {
        val hasil = panggilPesan { api.hapusAkun(HapusAkunRequest(kataSandi)) }
        if (hasil is Hasil.Berhasil) {
            pembaru.denganKunci { sesi.hapusSemua() }
            file.hapusSemua()
            _profil.value = null
        }
        return hasil
    }

    override suspend fun aturGayaJawaban(gaya: String) = sesi.aturGayaJawaban(gaya)
    override suspend fun aturKunciBiometrik(aktif: Boolean) = sesi.aturKunciBiometrik(aktif)

    private suspend fun Hasil<UserDto>.catat(): Hasil<UserDto> {
        if (this is Hasil.Berhasil) {
            sesi.perbaruiPengguna(data.namaLengkap, data.email, data.role)
            _profil.value = data
        }
        return this
    }
}
