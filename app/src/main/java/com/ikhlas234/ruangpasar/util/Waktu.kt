package com.ikhlas234.ruangpasar.util

import com.ikhlas234.ruangpasar.R
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

// SRS 4.4: waktu dari server dalam UTC, ditampilkan dalam WIB.
object Waktu {
    private val WIB: ZoneId = ZoneId.of("Asia/Jakarta")

    // REQ-14: 'Selasa, 24 Nov 2026'
    fun hariIni(sekarang: Instant = Instant.now(), bahasa: Locale = bahasaAplikasi()): String =
        format(sekarang, "EEEE, d MMM yyyy", bahasa)

    // REQ-20, REQ-29: '24 Nov 2026'
    fun tanggal(iso: String): String = try {
        format(Instant.parse(iso), "d MMM yyyy", bahasaAplikasi())
    } catch (e: DateTimeParseException) {
        ""
    }

    // Untuk membandingkan waktu terbit dengan waktu terakhir dilihat (REQ-69)
    fun milidetik(iso: String): Long = try {
        Instant.parse(iso).toEpochMilli()
    } catch (e: DateTimeParseException) {
        0
    }

    // REQ-17: '12 mnt lalu'. Lebih dari 7 hari ditampilkan sebagai tanggal.
    fun relatif(iso: String, sekarang: Instant = Instant.now()): Teks {
        val waktu = try {
            Instant.parse(iso)
        } catch (e: DateTimeParseException) {
            return Teks.Isi("")
        }
        val selisih = Duration.between(waktu, sekarang)
        return when {
            selisih.toMinutes() < 1 -> Teks.Sumber(R.string.waktu_baru_saja)
            selisih.toHours() < 1 -> Teks.Sumber(R.string.waktu_menit, selisih.toMinutes())
            selisih.toDays() < 1 -> Teks.Sumber(R.string.waktu_jam, selisih.toHours())
            selisih.toDays() <= 7 -> Teks.Sumber(R.string.waktu_hari, selisih.toDays())
            else -> Teks.Isi(format(waktu, "d MMM yyyy", bahasaAplikasi()))
        }
    }

    private fun format(waktu: Instant, pola: String, bahasa: Locale) =
        DateTimeFormatter.ofPattern(pola, bahasa).withZone(WIB).format(waktu)
}
