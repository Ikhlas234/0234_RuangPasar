package com.ikhlas234.ruangpasar.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TeksAlyaTest {
    @Test
    fun tanda_markdown_menjadi_gaya() {
        assertEquals(
            listOf(PotonganTeks("• "), PotonganTeks("Bobot besar.", tebal = true), PotonganTeks(" Harga naik")),
            TeksAlya.urai("- **Bobot besar.** Harga naik"),
        )
        assertEquals(listOf(PotonganTeks("Catatan DYOR.", miring = true)), TeksAlya.urai("*Catatan DYOR.*"))
        assertEquals(listOf(PotonganTeks("Judul", tebal = true)), TeksAlya.urai("## Judul"))
    }

    @Test
    fun teks_ekspor_tanpa_tanda() {
        assertEquals("1. Laba\n• PER\n  • PBV\n\nSelesai", TeksAlya.polos("**1. Laba**\n- PER\n  - PBV\n\nSelesai"))
    }

    @Test
    fun tanda_bintang_biasa_tidak_hilang() {
        listOf("harga saham * jumlah saham", "2*3*4", "naik 1% - 2%", "**belum ditutup").forEach { assertEquals(it, TeksAlya.polos(it)) }
    }

    @Test
    fun tabel_menjadi_poin() {
        val tabel = "Perbandingan\n\n| Aspek | Saham | Reksadana |\n|---|:---:|---|\n| Pengelola | Diri sendiri | Manajer Investasi |\n| **Biaya** | Kecil | Sedang |\n\nSelesai"
        assertEquals(
            "Perbandingan\n\n• Pengelola: Saham = Diri sendiri; Reksadana = Manajer Investasi\n• Biaya: Saham = Kecil; Reksadana = Sedang\n\nSelesai",
            TeksAlya.polos(tabel),
        )
        assertEquals("| bukan tabel |", TeksAlya.polos("| bukan tabel |"))
    }
}
