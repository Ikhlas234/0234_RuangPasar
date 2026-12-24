package com.ikhlas234.ruangpasar.ui.screen.lock

import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolGaris
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.DiAtasLime
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.LockViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.PabrikViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.StatusKunci
import com.ikhlas234.ruangpasar.util.KunciLayar

// REQ-67: isi aplikasi baru disusun setelah kunci terbuka, jadi tidak ada konten di balik layar kunci.
// Posisi layar dan isian disimpan, lalu dipulihkan setelah kunci dibuka.
@Composable
fun PintuKunci(isi: @Composable () -> Unit) {
    val vm = viewModel<LockViewModel>(factory = PabrikViewModel)
    val status by vm.status.collectAsStateWithLifecycle()
    val simpanan = rememberSaveableStateHolder()
    val activity = LocalActivity.current
    LifecycleStartEffect(Unit) {
        vm.keDepan(SystemClock.elapsedRealtime())
        onStopOrDispose { if (activity?.isChangingConfigurations != true) vm.keLatar(SystemClock.elapsedRealtime()) }
    }
    when (status) {
        StatusKunci.MEMERIKSA -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        StatusKunci.TERKUNCI -> LockScreen(vm::berhasil, vm::keluarKarenaKunciHilang)
        StatusKunci.TERBUKA -> simpanan.SaveableStateProvider("isi") { isi() }
    }
}

@Composable
private fun LockScreen(berhasil: () -> Unit, kunciHilang: () -> Unit) {
    val context = LocalContext.current
    val didukung = remember { KunciLayar.didukung(context) }
    var keluar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (didukung) KunciLayar.minta(context, berhasil) }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 360.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.size(80.dp).background(HijauLime, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_kunci), null, Modifier.size(40.dp), tint = DiAtasLime)
            }
            Text(stringResource(R.string.kunci_layar), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
            if (didukung) {
                TombolUtama(stringResource(R.string.kunci_buka), { KunciLayar.minta(context, berhasil) })
            } else {
                // PIN perangkat sudah dihapus setelah kunci dinyalakan: jalan keluarnya masuk ulang.
                Text(stringResource(R.string.kunci_hilang), fontSize = 14.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TombolGaris(stringResource(R.string.keluar_akun), { kunciHilang(); keluar = true }, aktif = !keluar)
            }
        }
    }
    if (keluar) {
        val auth = viewModel<AuthViewModel>(factory = PabrikViewModel)
        LaunchedEffect(Unit) { auth.keluar() }
    }
}
