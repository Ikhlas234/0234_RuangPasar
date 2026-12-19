package com.ikhlas234.ruangpasar.util

// Tingkat kekuatan kata sandi pada layar Daftar Akun (REQ-2).
enum class KekuatanSandi { KOSONG, LEMAH, SEDANG, KUAT }

// Aturan REQ-2, sama dengan yang diperiksa backend.
object ValidasiAkun {
    private val POLA_EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

    fun namaValid(nama: String) = nama.trim().length in 3..100

    fun emailValid(email: String) = email.trim().let { it.length <= 150 && POLA_EMAIL.matches(it) }

    fun sandiValid(sandi: String) = sandi.length >= 8 && adaHuruf(sandi) && adaAngka(sandi)

    // Lemah: belum memenuhi syarat REQ-2. Sedang: memenuhi syarat.
    // Kuat: memenuhi syarat, minimal 12 karakter, dengan huruf besar dan huruf kecil.
    fun kekuatan(sandi: String): KekuatanSandi = when {
        sandi.isEmpty() -> KekuatanSandi.KOSONG
        !sandiValid(sandi) -> KekuatanSandi.LEMAH
        sandi.length >= 12 && sandi.any { it in 'A'..'Z' } && sandi.any { it in 'a'..'z' } -> KekuatanSandi.KUAT
        else -> KekuatanSandi.SEDANG
    }

    fun inisial(nama: String) = nama.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        .take(2).joinToString("") { it.first().uppercase() }

    private fun adaHuruf(s: String) = s.any { it in 'A'..'Z' || it in 'a'..'z' }
    private fun adaAngka(s: String) = s.any { it in '0'..'9' }
}
