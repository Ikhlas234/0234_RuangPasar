package com.ikhlas234.ruangpasar.ui.screen.file

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.viewmodel.FileViewerViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.IsiFile

// Pembaca File Lokal, rute file_viewer/{name} (REQ-61)
@Composable
fun LocalFileViewerScreen(vm: FileViewerViewModel, kembali: () -> Unit) {
    val isi by vm.isi.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = kembali) {
                Icon(painterResource(R.drawable.ic_kembali), stringResource(R.string.kembali), tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(vm.nama, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.MiddleEllipsis, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(horizontal = 8.dp))
        }
        when (val i = isi) {
            IsiFile.Memuat -> Tengah { CircularProgressIndicator() }
            IsiFile.Galat -> Tengah { Text(stringResource(R.string.file_rusak), color = MaterialTheme.colorScheme.error) }
            is IsiFile.Teks -> SelectionContainer(Modifier.widthIn(max = 720.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
                Text(i.isi, fontSize = 14.sp, lineHeight = 22.sp, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.fillMaxWidth().padding(16.dp))
            }
            is IsiFile.Pdf -> BoxWithConstraints(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                val lebar = constraints.maxWidth.coerceIn(1, 1600)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(i.halaman) { nomor -> HalamanPdf(vm, nomor, lebar, i.halaman) }
                }
            }
        }
    }
}

@Composable
private fun HalamanPdf(vm: FileViewerViewModel, nomor: Int, lebar: Int, jumlah: Int) {
    val gambar by produceState<Bitmap?>(null, nomor, lebar) { value = vm.halaman(nomor, lebar) }
    val keterangan = stringResource(R.string.halaman_pdf, nomor + 1, jumlah)
    val g = gambar
    // Ruang A4 disediakan lebih dulu supaya posisi gulir tidak melompat saat halaman selesai dirender.
    if (g == null) Box(Modifier.fillMaxWidth().aspectRatio(595f / 842f).background(Color.White))
    else Image(g.asImageBitmap(), keterangan, Modifier.fillMaxWidth(), contentScale = ContentScale.FillWidth)
}

@Composable
private fun Tengah(isi: @Composable () -> Unit) = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { isi() }
