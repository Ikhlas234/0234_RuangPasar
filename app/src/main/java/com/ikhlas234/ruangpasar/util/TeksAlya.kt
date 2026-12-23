package com.ikhlas234.ruangpasar.util

data class PotonganTeks(val teks: String, val tebal: Boolean = false, val miring: Boolean = false)

// Jawaban Alya AI memakai Markdown sederhana. Tandanya diubah menjadi tebal, miring, dan poin.
object TeksAlya {
    private val JUDUL = Regex("^#{1,6}\\s+(.*)$")
    private val POIN = Regex("^(\\s*)[-*]\\s+")
    private val TANDA = Regex("\\*\\*(.+?)\\*\\*|(?<![*\\w])\\*(?![\\s*])(.+?)(?<![\\s*])\\*(?![*\\w])")

    private val PEMISAH_TABEL = Regex("^\\|[\\s:|-]*-[\\s:|-]*\\|$")

    fun urai(teks: String): List<PotonganTeks> = buildList {
        ratakanTabel(teks.lines()).forEachIndexed { i, asli ->
            if (i > 0) add(PotonganTeks("\n"))
            val judul = JUDUL.find(asli)?.groupValues?.get(1)
            val baris = (judul ?: asli).replace(POIN, "$1• ")
            var posisi = 0
            for (m in TANDA.findAll(baris)) {
                if (m.range.first > posisi) add(PotonganTeks(baris.substring(posisi, m.range.first), tebal = judul != null))
                val tebal = m.groupValues[1]
                if (tebal.isNotEmpty()) add(PotonganTeks(tebal, tebal = true))
                else add(PotonganTeks(m.groupValues[2], tebal = judul != null, miring = true))
                posisi = m.range.last + 1
            }
            if (posisi < baris.length) add(PotonganTeks(baris.substring(posisi), tebal = judul != null))
        }
    }

    // Tabel tidak muat di layar HP, jadi setiap barisnya ditulis sebagai poin: "Biaya: Saham = kecil; Reksadana = sedang".
    private fun ratakanTabel(baris: List<String>): List<String> = buildList {
        var i = 0
        while (i < baris.size) {
            val kepala = sel(baris[i])
            if (kepala == null || !PEMISAH_TABEL.matches(baris.getOrElse(i + 1) { "" }.trim())) {
                add(baris[i++])
                continue
            }
            i += 2
            while (i < baris.size) {
                val isi = sel(baris[i]) ?: break
                val rincian = isi.drop(1).mapIndexed { k, v -> listOfNotNull(kepala.getOrNull(k + 1)?.ifEmpty { null }, v).joinToString(" = ") }
                add("- **${isi.first().replace("**", "")}:** ${rincian.joinToString("; ")}")
                i++
            }
        }
    }

    private fun sel(baris: String): List<String>? =
        baris.trim().takeIf { it.length > 2 && it.startsWith("|") && it.endsWith("|") }?.trim('|')?.split("|")?.map(String::trim)

    // Untuk file ekspor: tanpa tanda Markdown
    fun polos(teks: String) = urai(teks).joinToString("") { it.teks }
}
