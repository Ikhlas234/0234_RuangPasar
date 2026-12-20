package com.ikhlas234.ruangpasar.ui.screen.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.local.AkunTersimpan
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisAtas
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisTautan
import com.ikhlas234.ruangpasar.ui.screen.komponen.KerangkaForm
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomSandi
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomTeks
import com.ikhlas234.ruangpasar.ui.screen.komponen.PemisahAtau
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolGaris
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.LatarBadge
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthUiState
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.FieldAkun
import com.ikhlas234.ruangpasar.util.ValidasiAkun

// Layar 2 mockup USER, rute login (REQ-5, REQ-8, REQ-9). Dipakai USER dan ADMIN.
@Composable
fun LoginScreen(
    state: AuthUiState,
    akun: AkunTersimpan?,
    vm: AuthViewModel,
    kembali: (() -> Unit)?,
    keDaftar: () -> Unit,
    masukGoogle: () -> Unit,
) {
    var dialogLupaSandi by rememberSaveable { mutableStateOf(false) }
    val fokus = LocalFocusManager.current
    val fokusSandi = remember { FocusRequester() }
    val kirim = {
        fokus.clearFocus()
        vm.login()
    }

    KerangkaForm(bawah = {
        BarisTautan(stringResource(R.string.belum_punya_akun), stringResource(R.string.daftar), keDaftar)
        Spacer(Modifier.height(8.dp))
    }) {
        BarisAtas(kembali)
        Text(
            stringResource(R.string.login_judul),
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            stringResource(R.string.login_subjudul),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        )
        KolomTeks(
            nilai = state.loginEmail,
            ubah = vm::isiLoginEmail,
            label = stringResource(R.string.email),
            ikon = R.drawable.ic_email,
            galat = state.galat[FieldAkun.LOGIN_EMAIL],
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            // Langsung ke kata sandi, bukan ke tombol Pilih pada kartu akun tersimpan.
            aksiKeyboard = KeyboardActions(onNext = { fokusSandi.requestFocus() }),
            aktif = !state.sedangProses,
        )
        Spacer(Modifier.height(12.dp))
        if (akun != null) {
            KartuAkunTersimpan(akun, pilih = { vm.isiLoginEmail(akun.email) })
            Spacer(Modifier.height(8.dp))
        }
        KolomSandi(
            nilai = state.loginSandi,
            ubah = vm::isiLoginSandi,
            label = stringResource(R.string.kata_sandi),
            modifier = Modifier.focusRequester(fokusSandi),
            galat = state.galat[FieldAkun.LOGIN_SANDI],
            keyboard = KeyboardOptions(imeAction = ImeAction.Done),
            aksiKeyboard = KeyboardActions(onDone = { kirim() }),
            aktif = !state.sedangProses,
        )
        TextButton(onClick = { dialogLupaSandi = true }, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.lupa_sandi))
        }
        TombolUtama(stringResource(R.string.masuk), kirim, sedangProses = state.sedangProses)
        PemisahAtau(Modifier.padding(vertical = 16.dp))
        TombolGaris(stringResource(R.string.login_google), masukGoogle, aktif = !state.sedangProses, ikonGoogle = true)
        Spacer(Modifier.height(16.dp))
    }

    if (dialogLupaSandi) {
        // REQ-9: reset lewat email belum tersedia, pengguna diarahkan ke Google.
        AlertDialog(
            onDismissRequest = { dialogLupaSandi = false },
            title = { Text(stringResource(R.string.lupa_sandi)) },
            text = { Text(stringResource(R.string.lupa_sandi_isi)) },
            confirmButton = {
                TextButton(onClick = {
                    dialogLupaSandi = false
                    masukGoogle()
                }) { Text(stringResource(R.string.masuk_google)) }
            },
            dismissButton = {
                TextButton(onClick = { dialogLupaSandi = false }) { Text(stringResource(R.string.tutup)) }
            },
        )
    }
}

// REQ-9: kartu 'Lanjutkan sebagai' berlabel Tersimpan; 'Pilih' mengisi kolom email.
@Composable
private fun KartuAkunTersimpan(akun: AkunTersimpan, pilih: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.size(40.dp).background(ChipAktif, CircleShape), contentAlignment = Alignment.Center) {
            Text(ValidasiAkun.inisial(akun.nama), color = DiAtasChipAktif, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.lanjutkan_sebagai), fontSize = 12.sp, lineHeight = 16.sp, color = TeksRedup)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    akun.nama,
                    modifier = Modifier.weight(1f, fill = false),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    stringResource(R.string.tersimpan),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .background(LatarBadge, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            Text(
                akun.email,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TeksRedup,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        FilledTonalButton(
            onClick = pilih,
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = ChipAktif, contentColor = DiAtasChipAktif),
        ) { Text(stringResource(R.string.pilih)) }
    }
}
