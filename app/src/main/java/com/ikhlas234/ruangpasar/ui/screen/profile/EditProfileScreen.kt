package com.ikhlas234.ruangpasar.ui.screen.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisAtas
import com.ikhlas234.ruangpasar.ui.screen.komponen.ChipSaringan
import com.ikhlas234.ruangpasar.ui.screen.komponen.KerangkaForm
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomTeks
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.EditProfileViewModel
import com.ikhlas234.ruangpasar.util.KategoriBerita

// Rute edit_profile (REQ-65): nama dan minat bisa diubah, email hanya-baca.
@Composable
fun EditProfileScreen(vm: EditProfileViewModel, kembali: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val fokus = LocalFocusManager.current
    KerangkaForm(bawah = {
        if (!s.memuat) TombolUtama(stringResource(R.string.simpan_perubahan), { fokus.clearFocus(); vm.simpan() }, sedangProses = s.menyimpan)
        Spacer(Modifier.height(16.dp))
    }) {
        BarisAtas(kembali, stringResource(R.string.edit_profil))
        if (s.memuat) {
            Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) { if (s.pesan == null) CircularProgressIndicator() }
            return@KerangkaForm
        }
        Spacer(Modifier.height(8.dp))
        KolomTeks(
            nilai = s.nama,
            ubah = vm::isiNama,
            label = stringResource(R.string.nama_lengkap),
            ikon = R.drawable.ic_orang,
            galat = s.galatNama,
            keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            aktif = !s.menyimpan,
        )
        Spacer(Modifier.height(8.dp))
        KolomTeks(s.email, {}, stringResource(R.string.email), R.drawable.ic_email, keterangan = stringResource(R.string.email_tetap), aktif = false)
        Text(stringResource(R.string.minat_kategori), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KategoriBerita.entries.forEach { k -> ChipSaringan(stringResource(k.label), k in s.minat, { vm.pilihMinat(k) }) }
        }
        Text(
            s.galatMinat?.baca(LocalContext.current) ?: stringResource(R.string.minat_jumlah, s.minat.size),
            fontSize = 12.sp,
            color = if (s.galatMinat != null) MaterialTheme.colorScheme.error else TeksRedup,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )
    }
}
