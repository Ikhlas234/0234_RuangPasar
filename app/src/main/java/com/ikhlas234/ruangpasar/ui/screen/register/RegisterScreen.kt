package com.ikhlas234.ruangpasar.ui.screen.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisAtas
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisTautan
import com.ikhlas234.ruangpasar.ui.screen.komponen.KerangkaForm
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomSandi
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomTeks
import com.ikhlas234.ruangpasar.ui.screen.komponen.PemisahAtau
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolGaris
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.GalatField
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.theme.JalurProgres
import com.ikhlas234.ruangpasar.ui.theme.KuningSedang
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthUiState
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.FieldAkun
import com.ikhlas234.ruangpasar.util.KekuatanSandi
import com.ikhlas234.ruangpasar.util.ValidasiAkun

// Layar 3 mockup USER, rute register: Daftar Akun langkah 1/2 (REQ-2).
@Composable
fun RegisterScreen(
    state: AuthUiState,
    vm: AuthViewModel,
    kembali: () -> Unit,
    keLogin: () -> Unit,
    masukGoogle: () -> Unit,
) {
    val fokus = LocalFocusManager.current
    val fokusKonfirmasi = remember { FocusRequester() }
    val lanjut = {
        fokus.clearFocus()
        vm.lanjutKeMinat()
    }
    val aktif = !state.sedangProses

    KerangkaForm(bawah = {
        BarisTautan(stringResource(R.string.sudah_punya_akun), stringResource(R.string.masuk), keLogin)
        Spacer(Modifier.height(8.dp))
    }) {
        BarisAtas(kembali, stringResource(R.string.daftar_akun), stringResource(R.string.langkah_1), progres = 0.5f)
        Spacer(Modifier.height(12.dp))
        KolomTeks(
            nilai = state.nama,
            ubah = vm::isiNama,
            label = stringResource(R.string.nama_lengkap),
            ikon = R.drawable.ic_orang,
            galat = state.galat[FieldAkun.NAMA],
            keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            aktif = aktif,
        )
        Spacer(Modifier.height(8.dp))
        KolomTeks(
            nilai = state.email,
            ubah = vm::isiEmail,
            label = stringResource(R.string.email),
            ikon = R.drawable.ic_email,
            galat = state.galat[FieldAkun.EMAIL],
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            aktif = aktif,
            // Tabel 4.1: indikator format email valid
            akhir = if (FieldAkun.EMAIL !in state.galat && ValidasiAkun.emailValid(state.email)) {
                { Icon(painterResource(R.drawable.ic_centang), stringResource(R.string.email_valid), Modifier.size(20.dp)) }
            } else null,
        )
        Spacer(Modifier.height(8.dp))
        KolomSandi(
            nilai = state.sandi,
            ubah = vm::isiSandi,
            label = stringResource(R.string.kata_sandi),
            galat = state.galat[FieldAkun.SANDI],
            keterangan = stringResource(R.string.sandi_aturan),
            keyboard = KeyboardOptions(imeAction = ImeAction.Next),
            // Langsung ke field berikutnya, bukan ke tombol tampilkan kata sandi.
            aksiKeyboard = KeyboardActions(onNext = { fokusKonfirmasi.requestFocus() }),
            aktif = aktif,
        )
        MeterKekuatan(ValidasiAkun.kekuatan(state.sandi))
        Spacer(Modifier.height(8.dp))
        KolomSandi(
            nilai = state.konfirmasi,
            ubah = vm::isiKonfirmasi,
            label = stringResource(R.string.konfirmasi_sandi),
            modifier = Modifier.focusRequester(fokusKonfirmasi),
            galat = state.galat[FieldAkun.KONFIRMASI],
            keyboard = KeyboardOptions(imeAction = ImeAction.Done),
            aksiKeyboard = KeyboardActions(onDone = { fokus.clearFocus() }),
            aktif = aktif,
        )
        BarisKetentuan(state.setuju, vm::isiSetuju, aktif)
        state.galat[FieldAkun.SETUJU]?.let {
            Text(
                it.baca(LocalContext.current),
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
            )
        }
        TombolUtama(stringResource(R.string.lanjut), lanjut)
        PemisahAtau(Modifier.padding(vertical = 12.dp))
        TombolGaris(stringResource(R.string.daftar_google), masukGoogle, aktif = aktif, ikonGoogle = true)
        Spacer(Modifier.height(16.dp))
    }
}

// Indikator kekuatan Lemah/Sedang/Kuat yang berubah saat mengetik (REQ-2).
@Composable
private fun MeterKekuatan(kekuatan: KekuatanSandi) {
    val (jumlah, warna, label) = when (kekuatan) {
        KekuatanSandi.KOSONG -> Triple(0, Color.Transparent, null)
        KekuatanSandi.LEMAH -> Triple(1, GalatField, R.string.sandi_lemah)
        KekuatanSandi.SEDANG -> Triple(2, KuningSedang, R.string.sandi_sedang)
        KekuatanSandi.KUAT -> Triple(3, HijauLime, R.string.sandi_kuat)
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 20.dp).padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { i ->
            Box(Modifier.weight(1f).height(4.dp).background(if (i < jumlah) warna else JalurProgres, CircleShape))
        }
        if (label != null) {
            Text(stringResource(label), color = warna, fontSize = 12.sp, modifier = Modifier.padding(start = 6.dp))
        }
    }
}

@Composable
private fun BarisKetentuan(setuju: Boolean, ubah: (Boolean) -> Unit, aktif: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(setuju, enabled = aktif, role = Role.Checkbox, onValueChange = ubah),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = setuju, onCheckedChange = null, modifier = Modifier.padding(end = 10.dp))
        val awal = stringResource(R.string.saya_menyetujui)
        val ketentuan = stringResource(R.string.ketentuan_layanan)
        Text(
            buildAnnotatedString {
                append("$awal ")
                withStyle(SpanStyle(color = HijauLime, fontWeight = FontWeight.Medium)) { append(ketentuan) }
            },
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
