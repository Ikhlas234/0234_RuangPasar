package com.ikhlas234.ruangpasar.ui.screen.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.RiwayatDto
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.ModeAlya
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisAtas
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomCatatan
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.screen.komponen.shimmer
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.GarisChip
import com.ikhlas234.ruangpasar.ui.theme.GarisPemisah
import com.ikhlas234.ruangpasar.ui.theme.LatarPeringatan
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksPeringatan
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.AiUiState
import com.ikhlas234.ruangpasar.ui.viewmodel.AiViewModel
import com.ikhlas234.ruangpasar.util.TeksAlya

// Layar 9 mockup USER, rute ai_assistant?newsId=&journalId= (REQ-45, REQ-46, REQ-49)
@Composable
fun AiAssistantScreen(vm: AiViewModel, kembali: () -> Unit, ekspor: (RiwayatDto) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val fokus = LocalFocusManager.current
    val daftar = rememberLazyListState()
    val kirim = { fokus.clearFocus(); vm.kirim() }

    // Jawaban atau galat terbaru selalu terlihat.
    val jumlah = s.percakapan.size + if (s.menunggu != null || s.gagal != null) 1 else 0
    LaunchedEffect(jumlah, s.menunggu, s.gagal) { if (jumlah > 0) daftar.animateScrollToItem(jumlah - 1) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp)) {
            BarisAtas(kembali, stringResource(R.string.alya_ai))
            BannerDisclaimer()
            if (s.konten != null) KartuKonteks(s)
            LazyColumn(
                state = daftar,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(s.percakapan, key = { it.id }) { r ->
                    TanyaJawab(r.userPrompt.orEmpty()) {
                        JawabanAlya(r.aiAnswer.orEmpty())
                        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TombolJawaban(R.string.simpan_catatan, R.drawable.ic_pena) { vm.bukaCatatan(r) }
                            TombolJawaban(R.string.ekspor, R.drawable.ic_ekspor) { ekspor(r) }
                        }
                    }
                }
                s.menunggu?.let { t ->
                    item(key = "menunggu") {
                        TanyaJawab(t) {
                            listOf(1f, 0.9f, 0.6f).forEach { Box(Modifier.padding(vertical = 5.dp).fillMaxWidth(it).height(14.dp).shimmer()) }
                        }
                    }
                }
                s.gagal?.let { t ->
                    item(key = "gagal") {
                        TanyaJawab(t) {
                            Text(s.galat?.baca(LocalContext.current).orEmpty(), fontSize = 14.sp, color = MaterialTheme.colorScheme.error)
                            OutlinedButton(onClick = vm::cobaLagi, modifier = Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.coba_lagi)) }
                        }
                    }
                }
            }
            ChipSaran(s, vm)
            Row(Modifier.padding(top = 4.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = s.input,
                    onValueChange = vm::ketik,
                    label = { Text(stringResource(R.string.tanya_alya)) },
                    supportingText = {
                        val panjang = s.input.trim().length
                        Row {
                            Text(stringResource(R.string.petunjuk_tanya), Modifier.weight(1f))
                            Text("$panjang/500", color = if (panjang > 500) MaterialTheme.colorScheme.error else TeksRedup)
                        }
                    },
                    isError = s.input.trim().length > 500,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { kirim() }),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f),
                )
                FilledIconButton(onClick = kirim, enabled = s.bisaKirim, modifier = Modifier.padding(bottom = 16.dp).size(48.dp)) {
                    Icon(painterResource(R.drawable.ic_kirim), stringResource(R.string.kirim))
                }
            }
        }
    }
    LembarCatatan(s, vm)
}

// Jawaban yang bisa diseleksi, dengan tebal, miring, dan poin
@Composable
fun JawabanAlya(teks: String) {
    val tampil = remember(teks) {
        buildAnnotatedString {
            TeksAlya.urai(teks).forEach { p ->
                withStyle(SpanStyle(fontWeight = if (p.tebal) FontWeight.SemiBold else null, fontStyle = if (p.miring) FontStyle.Italic else null)) { append(p.teks) }
            }
        }
    }
    SelectionContainer { Text(tampil, fontSize = 14.sp, lineHeight = 22.sp, color = MaterialTheme.colorScheme.onSurface) }
}

// REQ-46: banner disclaimer permanen, tanpa tombol tutup.
@Composable
private fun BannerDisclaimer() {
    Row(
        Modifier.fillMaxWidth().background(LatarPeringatan, RoundedCornerShape(12.dp)).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(R.drawable.ic_peringatan), null, Modifier.size(18.dp), tint = TeksPeringatan)
        Text(stringResource(R.string.disclaimer_banner), fontSize = 12.sp, lineHeight = 17.sp, color = TeksPeringatan)
    }
}

@Composable
private fun KartuKonteks(s: AiUiState) {
    Column(
        Modifier.padding(top = 8.dp).fillMaxWidth()
            .background(PermukaanKartu, RoundedCornerShape(12.dp))
            .border(BorderStroke(1.dp, GarisPemisah), RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Text(
            stringResource(if (s.konten?.jenis == JenisKonten.JURNAL) R.string.konteks_jurnal else R.string.konteks_berita),
            fontSize = 12.sp,
            color = TeksRedup,
        )
        if (s.judulKonten == null) Box(Modifier.padding(top = 6.dp).fillMaxWidth(0.8f).height(14.dp).shimmer())
        else Text(s.judulKonten, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 2, color = MaterialTheme.colorScheme.onSurface)
    }
}

// Gelembung pertanyaan pengguna di kanan, jawaban Alya di kiri
@Composable
private fun TanyaJawab(pertanyaan: String, jawaban: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            pertanyaan,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = DiAtasChipAktif,
            modifier = Modifier.align(Alignment.End).padding(start = 40.dp)
                .background(ChipAktif, RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)).padding(12.dp),
        )
        Column(
            Modifier.fillMaxWidth().padding(end = 16.dp)
                .background(PermukaanKartu, RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)).padding(12.dp),
        ) { jawaban() }
    }
}

@Composable
private fun TombolJawaban(teks: Int, ikon: Int, tekan: () -> Unit) {
    OutlinedButton(onClick = tekan, shape = CircleShape) {
        Icon(painterResource(ikon), null, Modifier.size(16.dp))
        Text(stringResource(teks), fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp))
    }
}

// Chip saran (REQ-46). Tanpa konteks, sarannya berupa pertanyaan umum.
@Composable
private fun ChipSaran(s: AiUiState, vm: AiViewModel) {
    val saran = when (s.konten?.jenis) {
        JenisKonten.BERITA -> listOf(R.string.saran_jelaskan_berita to ModeAlya.TANYA, R.string.saran_ringkas to ModeAlya.RINGKAS, R.string.saran_dampak to ModeAlya.TANYA)
        JenisKonten.JURNAL -> listOf(R.string.saran_jelaskan_jurnal to ModeAlya.TANYA, R.string.saran_ringkas to ModeAlya.RINGKAS, R.string.saran_dampak to ModeAlya.TANYA)
        null -> listOf(R.string.saran_umum_1 to ModeAlya.TANYA, R.string.saran_umum_2 to ModeAlya.TANYA, R.string.saran_umum_3 to ModeAlya.TANYA)
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(saran) { (id, mode) ->
            val teks = stringResource(id)
            SuggestionChip(
                onClick = { vm.pilihSaran(teks, mode) },
                enabled = s.menunggu == null,
                label = { Text(teks, fontSize = 13.sp) },
                border = BorderStroke(1.dp, GarisChip),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarCatatan(s: AiUiState, vm: AiViewModel) {
    val c = s.catatan ?: return
    ModalBottomSheet(
        onDismissRequest = vm::tutupCatatan,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PermukaanKartu,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.simpan_catatan), fontSize = 18.sp, fontWeight = FontWeight.Medium)
            KolomCatatan(c.isi, vm::isiCatatan, aktif = !c.sedangProses)
            c.galat?.let { Text(it.baca(LocalContext.current), color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            TombolUtama(stringResource(R.string.simpan), vm::simpanCatatan, sedangProses = c.sedangProses)
        }
    }
}
