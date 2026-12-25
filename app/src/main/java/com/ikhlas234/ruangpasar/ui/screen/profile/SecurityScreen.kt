package com.ikhlas234.ruangpasar.ui.screen.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisAtas
import com.ikhlas234.ruangpasar.ui.screen.komponen.KerangkaForm
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomSandi
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.HapusAkun
import com.ikhlas234.ruangpasar.ui.viewmodel.SecurityViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.SettingsViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.UbahSandi
import com.ikhlas234.ruangpasar.util.KunciLayar

// Keamanan Akun, rute security (REQ-66, REQ-67, REQ-73)
@Composable
fun SecurityScreen(vm: SecurityViewModel, pengaturan: SettingsViewModel, kembali: () -> Unit) {
    val profil by vm.profil.collectAsStateWithLifecycle()
    val kunci by pengaturan.kunciBiometrik.collectAsStateWithLifecycle()
    val s by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // Diperiksa lagi setiap kembali ke layar ini, misalnya setelah PIN dibuat di Pengaturan Android.
    var didukung by remember { mutableStateOf(KunciLayar.didukung(context)) }
    LifecycleResumeEffect(Unit) {
        didukung = KunciLayar.didukung(context)
        onPauseOrDispose {}
    }

    KerangkaForm {
        BarisAtas(kembali, stringResource(R.string.keamanan_akun))
        // REQ-66: akun Google tidak memiliki kata sandi, jadi menunya disembunyikan.
        if (profil?.authProvider == "EMAIL") {
            BarisMenu(R.drawable.ic_kunci, stringResource(R.string.ubah_sandi), stringResource(R.string.ubah_sandi_sub), vm::bukaUbahSandi)
        }
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp)
                // Menyalakan maupun mematikan kunci harus dibuktikan dulu lewat BiometricPrompt.
                .toggleable(kunci, enabled = didukung, role = Role.Switch) { baru -> KunciLayar.minta(context) { pengaturan.aturKunci(baru) } }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_sidik_jari), null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onBackground)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(stringResource(R.string.kunci_biometrik), fontSize = 15.sp, color = MaterialTheme.colorScheme.onBackground)
                Text(stringResource(if (didukung) R.string.kunci_biometrik_sub else R.string.kunci_tidak_didukung), fontSize = 12.sp, color = TeksRedup)
            }
            Switch(checked = kunci, onCheckedChange = null, enabled = didukung)
        }
        if (profil != null) {
            BarisMenu(R.drawable.ic_hapus, stringResource(R.string.hapus_akun), stringResource(R.string.hapus_akun_sub), vm::bukaHapusAkun, MaterialTheme.colorScheme.error)
        }
    }

    s.ubahSandi?.let { LembarUbahSandi(it, vm) }
    s.hapusAkun?.let { DialogHapusAkun(it, vm, pakaiSandi = profil?.authProvider != "GOOGLE") }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarUbahSandi(u: UbahSandi, vm: SecurityViewModel) {
    ModalBottomSheet(
        onDismissRequest = vm::tutupUbahSandi,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PermukaanKartu,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.ubah_sandi), fontSize = 18.sp, fontWeight = FontWeight.Medium)
            KolomSandi(u.lama, { v -> vm.isiSandi { it.copy(lama = v, galatLama = null, galat = null) } }, stringResource(R.string.sandi_lama), galat = u.galatLama, keyboard = KeyboardOptions(imeAction = ImeAction.Next), aktif = !u.sedangProses)
            KolomSandi(u.baru, { v -> vm.isiSandi { it.copy(baru = v, galatBaru = null, galatKonfirmasi = null) } }, stringResource(R.string.sandi_baru), galat = u.galatBaru, keterangan = stringResource(R.string.sandi_aturan), keyboard = KeyboardOptions(imeAction = ImeAction.Next), aktif = !u.sedangProses)
            KolomSandi(u.konfirmasi, { v -> vm.isiSandi { it.copy(konfirmasi = v, galatKonfirmasi = null) } }, stringResource(R.string.konfirmasi_sandi), galat = u.galatKonfirmasi, keyboard = KeyboardOptions(imeAction = ImeAction.Done), aksiKeyboard = KeyboardActions(onDone = { vm.simpanSandi() }), aktif = !u.sedangProses)
            u.galat?.let { Text(it.baca(LocalContext.current), color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            TombolUtama(stringResource(R.string.simpan), vm::simpanSandi, sedangProses = u.sedangProses)
        }
    }
}

@Composable
private fun DialogHapusAkun(h: HapusAkun, vm: SecurityViewModel, pakaiSandi: Boolean) {
    AlertDialog(
        onDismissRequest = vm::tutupHapusAkun,
        title = { Text(stringResource(R.string.hapus_akun_tanya)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.hapus_akun_isi))
                if (pakaiSandi) KolomSandi(h.kataSandi, vm::isiSandiHapus, stringResource(R.string.kata_sandi), galat = h.galat, keyboard = KeyboardOptions(imeAction = ImeAction.Done), aktif = !h.sedangProses)
                else h.galat?.let { Text(it.baca(LocalContext.current), color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            }
        },
        confirmButton = { TextButton(onClick = vm::hapusAkun, enabled = !h.sedangProses) { Text(stringResource(R.string.hapus_akun), color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = vm::tutupHapusAkun, enabled = !h.sedangProses) { Text(stringResource(R.string.batal)) } },
    )
}
