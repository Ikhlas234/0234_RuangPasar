package com.ikhlas234.ruangpasar.data.repository

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

// Merender halaman PDF menjadi gambar (REQ-61). PdfRenderer hanya boleh membuka satu halaman
// dalam satu waktu, jadi setiap akses dijaga Mutex.
class PembacaPdf(file: File) {
    private val berkas = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    private val perender = try {
        PdfRenderer(berkas)
    } catch (e: Exception) { // IOException bila rusak, SecurityException bila terkunci kata sandi
        berkas.close()
        throw IOException("PDF tidak bisa dibuka", e)
    }
    private val kunci = Mutex()
    private var tertutup = false

    val jumlahHalaman = perender.pageCount

    suspend fun halaman(nomor: Int, lebar: Int): Bitmap? = withContext(Dispatchers.IO) {
        kunci.withLock {
            if (tertutup) return@withLock null
            perender.openPage(nomor).use { h ->
                val gambar = Bitmap.createBitmap(lebar, (lebar.toLong() * h.height / h.width).toInt(), Bitmap.Config.ARGB_8888)
                gambar.eraseColor(Color.WHITE)
                h.render(gambar, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                gambar
            }
        }
    }

    suspend fun tutup() = withContext(Dispatchers.IO) {
        kunci.withLock {
            if (!tertutup) {
                tertutup = true
                perender.close()
                berkas.close()
            }
        }
    }
}
