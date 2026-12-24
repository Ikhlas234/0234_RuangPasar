package com.ikhlas234.ruangpasar.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.repository.LocalFileRepository
import com.ikhlas234.ruangpasar.data.repository.PembacaPdf
import com.ikhlas234.ruangpasar.util.FormatEkspor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface IsiFile {
    data object Memuat : IsiFile
    data class Teks(val isi: String) : IsiFile
    data class Pdf(val halaman: Int) : IsiFile

    // REQ-61: file rusak atau hilang
    data object Galat : IsiFile
}

// Pembaca File Lokal, rute file_viewer/{name} (REQ-61). Tidak memakai jaringan.
class FileViewerViewModel(val nama: String, private val file: LocalFileRepository) : ViewModel() {

    private val _isi = MutableStateFlow<IsiFile>(IsiFile.Memuat)
    val isi: StateFlow<IsiFile> = _isi.asStateFlow()
    private var pdf: PembacaPdf? = null

    init {
        viewModelScope.launch {
            _isi.value = try {
                if (nama.endsWith("." + FormatEkspor.PDF.ekstensi)) {
                    val pembaca = file.bukaPdf(nama)
                    pdf = pembaca
                    IsiFile.Pdf(pembaca.jumlahHalaman)
                } else {
                    IsiFile.Teks(file.bacaTeks(nama))
                }
            } catch (e: IOException) {
                IsiFile.Galat
            }
        }
    }

    suspend fun halaman(nomor: Int, lebar: Int): Bitmap? = pdf?.halaman(nomor, lebar)

    override fun onCleared() {
        // viewModelScope sudah dibatalkan, jadi file ditutup dari scope terpisah.
        pdf?.let { CoroutineScope(Dispatchers.IO).launch { it.tutup() } }
    }
}
