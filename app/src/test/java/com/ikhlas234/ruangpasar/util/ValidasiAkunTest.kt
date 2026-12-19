package com.ikhlas234.ruangpasar.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidasiAkunTest {
    @Test
    fun nama_3_sampai_100_karakter() {
        assertFalse(ValidasiAkun.namaValid("Al"))
        assertFalse(ValidasiAkun.namaValid("     "))
        assertTrue(ValidasiAkun.namaValid("Ali"))
        assertTrue(ValidasiAkun.namaValid("a".repeat(100)))
        assertFalse(ValidasiAkun.namaValid("a".repeat(101)))
    }

    @Test
    fun email_harus_berformat_valid() {
        listOf("dimas.pratama@mail.com", " rina@mail.co.id ", "a+b@x-y.io").forEach { assertTrue(it, ValidasiAkun.emailValid(it)) }
        listOf("", "12345", "081234567890", "dimas@", "@mail.com", "dimas@mail", "di mas@mail.com", "dimas@mail..com", "' OR 1=1 --")
            .forEach { assertFalse(it, ValidasiAkun.emailValid(it)) }
    }

    @Test
    fun kata_sandi_minimal_8_berisi_huruf_dan_angka() {
        listOf("", "abc123", "12345678", "abcdefgh", "!!!!!!!!").forEach { assertFalse(it, ValidasiAkun.sandiValid(it)) }
        assertTrue(ValidasiAkun.sandiValid("abcd1234"))
    }

    @Test
    fun kekuatan_kata_sandi() {
        assertEquals(KekuatanSandi.KOSONG, ValidasiAkun.kekuatan(""))
        assertEquals(KekuatanSandi.LEMAH, ValidasiAkun.kekuatan("abc1"))
        assertEquals(KekuatanSandi.LEMAH, ValidasiAkun.kekuatan("1234567890123"))
        assertEquals(KekuatanSandi.SEDANG, ValidasiAkun.kekuatan("abcd1234"))
        assertEquals(KekuatanSandi.KUAT, ValidasiAkun.kekuatan("RuangPasar2026"))
    }

    @Test
    fun inisial_dua_huruf() {
        assertEquals("DP", ValidasiAkun.inisial("Dimas Pratama"))
        assertEquals("I", ValidasiAkun.inisial("ikhlas"))
        assertEquals("MI", ValidasiAkun.inisial("  Muhammad  Ikhlasul Bayquni "))
    }
}
