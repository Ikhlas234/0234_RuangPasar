package com.ikhlas234.ruangpasar.ui.screen.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.RiwayatDto
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisAtas
import com.ikhlas234.ruangpasar.ui.screen.komponen.IsiArtikel
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomCatatan
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolGaris
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.LatarPeringatan
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksPeringatan
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.AiDetailViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.DetailRiwayatState
import com.ikhlas234.ruangpasar.util.Teks
import com.ikhlas234.ruangpasar.util.Waktu

// Detail Riwayat AI, rute ai_detail/{id} (REQ-52, REQ-53)
@Composable
fun AiDetailScreen(vm: AiDetailViewModel, kembali: () -> Unit, bukaKonten: (KunciKonten) -> Unit, ekspor: (RiwayatDto) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var tanyaHapus by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp)) {
            BarisAtas(kembali, stringResource(R.string.detail_riwayat))
            val r = s.isi
            when {
                s.tidakAda -> Text(stringResource(R.string.riwayat_tidak_ada), color = TeksRedup, modifier = Modifier.padding(16.dp))
                r == null -> if (s.memuat) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    else TombolGaris(stringResource(R.string.coba_lagi), vm::muat)
                else -> {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(r.title, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                        Text(Waktu.tanggal(r.createdAt), fontSize = 12.sp, color = TeksRedup)
                        r.konteks?.let { k ->
                            Column(Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).padding(start = 12.dp, top = 12.dp, end = 12.dp)) {
                                Text(stringResource(R.string.konten_asal), fontSize = 12.sp, color = TeksRedup)
                                Text(k.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                TextButton(onClick = {
                                    bukaKonten(KunciKonten(if (k.type == JenisKonten.BERITA.kode) JenisKonten.BERITA else JenisKonten.JURNAL, k.id))
                                }) { Text(stringResource(R.string.buka_konten)) }
                            }
                        }
                        Bagian(R.string.pertanyaan) { IsiArtikel(r.userPrompt.orEmpty()) }
                        Bagian(R.string.jawaban_alya) { JawabanAlya(r.aiAnswer.orEmpty()) }
                        Text(
                            Teks.Isi(r.disclaimer.orEmpty()).baca(LocalContext.current),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = TeksPeringatan,
                            modifier = Modifier.fillMaxWidth().background(LatarPeringatan, RoundedCornerShape(12.dp)).padding(12.dp),
                        )
                        Bagian(R.string.catatan_pribadi) {
                            Text(
                                r.personalNote?.takeIf { it.isNotBlank() } ?: stringResource(R.string.catatan_kosong),
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf<Pair<Int, () -> Unit>>(R.string.edit to vm::mulaiEdit, R.string.ekspor to { ekspor(r) }, R.string.hapus to { tanyaHapus = true })
                            .forEach { (teks, tekan) ->
                                OutlinedButton(onClick = tekan, enabled = !s.menghapus, shape = CircleShape, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Text(stringResource(teks), color = if (teks == R.string.hapus) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                                }
                            }
                    }
                }
            }
        }
    }

    if (tanyaHapus) {
        AlertDialog(
            onDismissRequest = { tanyaHapus = false },
            title = { Text(stringResource(R.string.hapus_riwayat_tanya)) },
            text = { Text(stringResource(R.string.hapus_riwayat_isi)) },
            confirmButton = {
                TextButton(onClick = { tanyaHapus = false; vm.hapus() }) { Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { tanyaHapus = false }) { Text(stringResource(R.string.batal)) } },
        )
    }
    LembarEdit(s, vm)
}

@Composable
private fun Bagian(judul: Int, isi: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(judul), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TeksRedup)
        isi()
    }
}

// REQ-53: hanya judul (3–120) dan catatan (0–2000) yang bisa diubah.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarEdit(s: DetailRiwayatState, vm: AiDetailViewModel) {
    val e = s.edit ?: return
    ModalBottomSheet(
        onDismissRequest = vm::batalEdit,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PermukaanKartu,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.edit_riwayat), fontSize = 18.sp, fontWeight = FontWeight.Medium)
            OutlinedTextField(
                value = e.judul,
                onValueChange = vm::isiJudul,
                label = { Text(stringResource(R.string.judul)) },
                isError = !e.judulValid,
                supportingText = { Row { Text(stringResource(R.string.petunjuk_judul_riwayat), Modifier.weight(1f)); Text("${e.judul.trim().length}/120") } },
                enabled = !e.sedangProses,
                maxLines = 3,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            KolomCatatan(e.catatan, vm::isiCatatan, aktif = !e.sedangProses)
            e.galat?.let { Text(it.baca(LocalContext.current), color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            TombolUtama(stringResource(R.string.simpan), vm::simpan, sedangProses = e.sedangProses)
        }
    }
}
