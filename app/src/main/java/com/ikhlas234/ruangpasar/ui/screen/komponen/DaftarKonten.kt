package com.ikhlas234.ruangpasar.ui.screen.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ikhlas234.ruangpasar.ui.viewmodel.DaftarUiState

// Kerangka daftar bertahap: pull-to-refresh, shimmer, Empty State, dan muat berikutnya saat
// kartu terakhir hampir terlihat (REQ-18, REQ-25, REQ-29, REQ-35).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DaftarBertahap(
    state: DaftarUiState<T>,
    kunci: (T) -> Any,
    segarkan: () -> Unit,
    muatLagi: () -> Unit,
    teksKosong: String,
    teksGagal: String,
    tombolKosong: String,
    tekanKosong: () -> Unit,
    tekanCobaLagi: () -> Unit,
    kepala: LazyListScope.() -> Unit,
    kartu: @Composable (T) -> Unit,
) {
    val daftar = rememberLazyListState()
    val hampirAkhir by remember {
        derivedStateOf {
            val info = daftar.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 3
        }
    }
    LaunchedEffect(hampirAkhir, state.isi.size) { if (hampirAkhir) muatLagi() }

    PullToRefreshBox(isRefreshing = state.menyegarkan, onRefresh = segarkan, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = daftar,
            modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 720.dp).fillMaxSize(),
            // Ruang bawah supaya kartu terakhir tidak tertutup tombol Alya AI.
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            kepala()
            when {
                state.memuat -> items(3) { KartuShimmer() }
                state.isi.isEmpty() && state.unggulan == null -> item {
                    if (state.gagal) KeadaanKosong(teksGagal, tombolKosong, tekanCobaLagi)
                    else KeadaanKosong(teksKosong, tombolKosong, tekanKosong)
                }
                else -> {
                    items(state.isi.size, key = { kunci(state.isi[it]) }) { kartu(state.isi[it]) }
                    if (state.memuatLagi) item {
                        Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}
