package com.ikhlas234.ruangpasar.data.repository

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.AbsoluteSizeSpan
import android.text.style.StyleSpan
import com.ikhlas234.ruangpasar.util.DokumenEkspor
import com.ikhlas234.ruangpasar.util.FormatEkspor
import com.ikhlas234.ruangpasar.util.NamaFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

sealed interface HasilEkspor {
    data class Berhasil(val nama: String) : HasilEkspor
    data object RuangPenuh : HasilEkspor
    data object Gagal : HasilEkspor
}

// File ekspor di direktori privat aplikasi, tanpa izin penyimpanan (REQ-59, REQ-63).
class LocalFileRepository(context: Context) {
    private val folder = File(context.applicationContext.filesDir, "exports")

    suspend fun ekspor(dokumen: DokumenEkspor, nama: String, format: FormatEkspor): HasilEkspor = withContext(Dispatchers.IO) {
        if (!NamaFile.valid(nama)) return@withContext HasilEkspor.Gagal
        if (!folder.isDirectory && !folder.mkdirs()) return@withContext HasilEkspor.Gagal
        if (folder.usableSpace < RUANG_MINIMAL) return@withContext HasilEkspor.RuangPenuh
        val tujuan = File(folder, NamaFile.belumDipakai(nama, format.ekstensi) { File(folder, it).exists() })
        try {
            when (format) {
                FormatEkspor.TXT -> tujuan.writeText(teks(dokumen), Charsets.UTF_8)
                FormatEkspor.PDF -> tulisPdf(dokumen, tujuan)
            }
            HasilEkspor.Berhasil(tujuan.name)
        } catch (e: IOException) {
            tujuan.delete() // jangan tinggalkan file setengah jadi
            HasilEkspor.Gagal
        }
    }

    private fun teks(d: DokumenEkspor) = buildString {
        appendLine(d.judul)
        appendLine("=".repeat(d.judul.length.coerceIn(3, 60)))
        d.bagian.forEach { (judul, isi) -> append("\n$judul\n$isi\n") }
    }

    // PDF A4 (REQ-58): teks dipenggal otomatis, lalu dibagi per halaman pada batas baris.
    private fun tulisPdf(d: DokumenEkspor, tujuan: File) {
        val isi = SpannableStringBuilder()
        fun tambah(teks: String, ukuran: Int, tebal: Boolean) {
            val awal = isi.length
            isi.append(teks).append("\n")
            isi.setSpan(AbsoluteSizeSpan(ukuran), awal, isi.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            if (tebal) isi.setSpan(StyleSpan(Typeface.BOLD), awal, isi.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        tambah(d.judul, 18, tebal = true)
        d.bagian.forEach { (judul, teks) ->
            tambah("\n$judul", 12, tebal = true)
            tambah(teks, 11, tebal = false)
        }

        val pena = TextPaint(TextPaint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 11f }
        val tata = StaticLayout.Builder.obtain(isi, 0, isi.length, pena, LEBAR - 2 * TEPI)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.25f)
            .build()

        val pdf = PdfDocument()
        try {
            val tinggiIsi = TINGGI - 2 * TEPI
            var baris = 0
            var nomor = 1
            while (baris < tata.lineCount) {
                val atas = tata.getLineTop(baris)
                var akhir = baris
                while (akhir + 1 < tata.lineCount && tata.getLineBottom(akhir + 1) - atas <= tinggiIsi) akhir++
                val halaman = pdf.startPage(PdfDocument.PageInfo.Builder(LEBAR, TINGGI, nomor++).create())
                halaman.canvas.apply {
                    translate(TEPI.toFloat(), (TEPI - atas).toFloat())
                    clipRect(0, atas, LEBAR - 2 * TEPI, tata.getLineBottom(akhir))
                    tata.draw(this)
                }
                pdf.finishPage(halaman)
                baris = akhir + 1
            }
            tujuan.outputStream().use(pdf::writeTo)
        } finally {
            pdf.close()
        }
    }

    private companion object {
        const val RUANG_MINIMAL = 5L * 1024 * 1024

        // A4 dalam satuan 1/72 inci
        const val LEBAR = 595
        const val TINGGI = 842
        const val TEPI = 48
    }
}
