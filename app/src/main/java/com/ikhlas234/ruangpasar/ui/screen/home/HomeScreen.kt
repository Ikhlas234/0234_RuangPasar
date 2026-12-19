package com.ikhlas234.ruangpasar.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.theme.LatarSambutan
import com.ikhlas234.ruangpasar.ui.viewmodel.HomeViewModel

// Layar 5 mockup USER, rute home. Baru berisi judul dan kartu sambutan dengan nama depan (REQ-14);
// jumlah hari ini, pencarian, chip, dan daftar berita dibuat pada tahap Beranda.
@Composable
fun HomeScreen(vm: HomeViewModel) {
    val pengguna by vm.pengguna.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            stringResource(R.string.splash_judul),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 16.dp),
        )
        pengguna?.let {
            Text(
                stringResource(R.string.selamat_datang, it.nama.trim().substringBefore(' ')),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LatarSambutan, RoundedCornerShape(12.dp))
                    .padding(16.dp),
            )
        }
    }
}
