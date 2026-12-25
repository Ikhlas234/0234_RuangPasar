package com.ikhlas234.ruangpasar.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class FormatEkspor(val ekstensi: String) { PDF("pdf"), TXT("txt") }

// Satu bagian dokumen: judul bagian dan isinya
data class BagianDokumen(val judul: String, val isi: String)

// Isi file ekspor (REQ-58): bagian sudah terurut dan Disclaimer Edukasi selalu paling akhir.
data class DokumenEkspor(val judul: String, val bagian: List<BagianDokumen>)

object NamaFile {
    private const val TERLARANG = "/\\:*?\"<>|"
    private const val MAKSIMAL = 60
    private val WAKTU = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm").withZone(ZoneId.of("Asia/Jakarta"))

    // REQ-56: '{judul}_{yyyyMMdd-HHmm}'. Judul disesuaikan supaya lolos aturan REQ-57.
    fun bawaan(judul: String, sekarang: Instant = Instant.now()): String {
        val akhir = "_" + WAKTU.format(sekarang)
        val awal = judul.map { if (it in TERLARANG || it.isWhitespace() || it.isISOControl()) '_' else it }
            .joinToString("").replace(Regex("_+"), "_").trim('_', '.')
            .take(MAKSIMAL - akhir.length).trimEnd('_').ifEmpty { "Ekspor" }
        return awal + akhir
    }

    // REQ-57: 1–60 karakter tanpa karakter terlarang
    fun valid(nama: String): Boolean =
        nama.trim().length in 1..MAKSIMAL && nama.none { it in TERLARANG || it.isISOControl() }

    // REQ-57: bila nama sudah ada, ditambahkan sufiks (1), (2), dan seterusnya.
    fun belumDipakai(nama: String, ekstensi: String, sudahAda: (String) -> Boolean): String {
        val dasar = nama.trim()
        if (!sudahAda("$dasar.$ekstensi")) return "$dasar.$ekstensi"
        return generateSequence(1) { it + 1 }.map { "$dasar ($it).$ekstensi" }.first { !sudahAda(it) }
    }
}

// REQ-60: '48 KB', '1,2 MB'
fun ukuranFile(byte: Long, bahasa: Locale = bahasaAplikasi()): String = when {
    byte < 1024 -> "$byte B"
    byte < 1024 * 1024 -> "${(byte + 512) / 1024} KB"
    else -> String.format(bahasa, "%.1f MB", byte / (1024.0 * 1024.0))
}
