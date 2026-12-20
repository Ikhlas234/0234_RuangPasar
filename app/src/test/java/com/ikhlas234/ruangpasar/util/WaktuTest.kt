package com.ikhlas234.ruangpasar.util

import com.ikhlas234.ruangpasar.R
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class WaktuTest {
    private val sekarang = Instant.parse("2026-11-24T18:00:00Z") // 25 Nov 01.00 WIB

    @Test
    fun tanggal_memakai_WIB() {
        assertEquals("Selasa, 24 Nov 2026", Waktu.hariIni(Instant.parse("2026-11-24T16:59:00Z")))
        assertEquals("Rabu, 25 Nov 2026", Waktu.hariIni(sekarang))
    }

    @Test
    fun waktu_relatif() {
        assertEquals(Teks.Sumber(R.string.waktu_baru_saja), Waktu.relatif("2026-11-24T17:59:30Z", sekarang))
        assertEquals(Teks.Sumber(R.string.waktu_menit, 12), Waktu.relatif("2026-11-24T17:47:59.123Z", sekarang))
        assertEquals(Teks.Sumber(R.string.waktu_jam, 1), Waktu.relatif("2026-11-24T16:30:00Z", sekarang))
        assertEquals(Teks.Sumber(R.string.waktu_hari, 7), Waktu.relatif("2026-11-17T17:00:00Z", sekarang))
        assertEquals(Teks.Isi("16 Nov 2026"), Waktu.relatif("2026-11-16T10:00:00Z", sekarang))
        assertEquals(Teks.Isi(""), Waktu.relatif("bukan waktu", sekarang))
    }
}
