package com.ikhlas234.ruangpasar.ui.screen.komponen

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.KoleksiDto
import com.ikhlas234.ruangpasar.data.remote.RiwayatDto
import com.ikhlas234.ruangpasar.ui.viewmodel.FileViewModel
import com.ikhlas234.ruangpasar.util.BagianDokumen
import com.ikhlas234.ruangpasar.util.DokumenEkspor
import com.ikhlas234.ruangpasar.util.FormatEkspor
import com.ikhlas234.ruangpasar.util.Teks
import com.ikhlas234.ruangpasar.util.TeksAlya
import com.ikhlas234.ruangpasar.util.Waktu
import java.time.Instant

// Dialog format dan nama file (REQ-56, REQ-57)
@Composable
fun DialogEkspor(vm: FileViewModel) {
    val s by vm.ekspor.collectAsStateWithLifecycle()
    if (s.dokumen == null) return
    AlertDialog(
        onDismissRequest = vm::batal,
        title = { Text(stringResource(R.string.ekspor)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormatEkspor.entries.forEach { f -> ChipSaringan(".${f.ekstensi}", s.format == f, { vm.pilihFormat(f) }) }
                }
                OutlinedTextField(
                    value = s.nama,
                    onValueChange = vm::isiNama,
                    label = { Text(stringResource(R.string.nama_file)) },
                    suffix = { Text(".${s.format.ekstensi}") },
                    isError = !s.namaValid,
                    supportingText = { Text(stringResource(if (s.namaValid) R.string.petunjuk_nama_file else R.string.galat_nama_file)) },
                    enabled = !s.sedangProses,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                s.galat?.let { Text(it.baca(LocalContext.current), color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = vm::jalankan, enabled = s.namaValid && !s.sedangProses) { Text(stringResource(R.string.ekspor)) }
        },
        dismissButton = { TextButton(onClick = vm::batal, enabled = !s.sedangProses) { Text(stringResource(R.string.batal)) } },
    )
}

// REQ-58: urutan isi file, dengan Disclaimer Edukasi di bagian akhir.
private fun Context.susun(judul: String, konten: String?, tengah: List<BagianDokumen>, catatan: String?, disclaimer: String) = DokumenEkspor(
    judul,
    buildList {
        add(BagianDokumen(getString(R.string.ekspor_tanggal), Waktu.tanggal(Instant.now().toString())))
        konten?.let { add(BagianDokumen(getString(R.string.konten_asal), it)) }
        addAll(tengah)
        catatan?.takeIf { it.isNotBlank() }?.let { add(BagianDokumen(getString(R.string.catatan_pribadi), it)) }
        add(BagianDokumen(getString(R.string.disclaimer_judul), disclaimer))
    },
)

fun RiwayatDto.dokumen(context: Context) = context.susun(
    title,
    konteks?.title ?: kontenTitle,
    listOf(
        BagianDokumen(context.getString(R.string.pertanyaan), userPrompt.orEmpty()),
        BagianDokumen(context.getString(R.string.jawaban_alya), TeksAlya.polos(aiAnswer.orEmpty())),
    ),
    personalNote,
    disclaimer?.let { Teks.Isi(it).baca(context) } ?: context.getString(R.string.disclaimer_lengkap),
)

fun KoleksiDto.dokumen(context: Context) = context.susun(
    title, title,
    listOf(BagianDokumen(context.getString(R.string.ringkasan_konten), summary.orEmpty())),
    personalNote,
    context.getString(R.string.disclaimer_lengkap),
)
