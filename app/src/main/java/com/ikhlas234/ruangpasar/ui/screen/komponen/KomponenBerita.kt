package com.ikhlas234.ruangpasar.ui.screen.komponen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.theme.JalurProgres
import com.ikhlas234.ruangpasar.ui.theme.LatarSambutan
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.util.labelKategori
import com.ikhlas234.ruangpasar.util.Waktu

private val BentukKartu = RoundedCornerShape(12.dp)

// Kartu berita (REQ-17): gambar, badge kategori, waktu relatif, judul maksimal dua baris, tag, bookmark, tombol.
@Composable
fun KartuBerita(
    berita: BeritaDto,
    teksTombol: String,
    tekanTombol: () -> Unit,
    tekanBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().background(PermukaanKartu, BentukKartu).padding(start = 12.dp, top = 4.dp, bottom = 8.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GambarBerita(berita.imageUrl, Modifier.size(80.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BadgeKategori(berita.category)
                Text(
                    Waktu.relatif(berita.createdAt).baca(LocalContext.current),
                    fontSize = 12.sp,
                    color = TeksRedup,
                    maxLines = 1,
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                )
                IconButton(onClick = tekanBookmark) {
                    Icon(
                        painterResource(if (berita.isBookmarked) R.drawable.ic_bookmark_isi else R.drawable.ic_bookmark),
                        stringResource(if (berita.isBookmarked) R.string.sudah_disimpan else R.string.belum_disimpan),
                        Modifier.size(20.dp),
                        tint = if (berita.isBookmarked) HijauLime else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                berita.title,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 8.dp),
            )
            Row(Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    berita.tagLabel?.let { "#" + it.removePrefix("#") }.orEmpty(),
                    fontSize = 12.sp,
                    color = TeksRedup,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(
                    onClick = tekanTombol,
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = LatarSambutan, contentColor = DiAtasChipAktif),
                ) { Text(teksTombol, fontSize = 13.sp) }
            }
        }
    }
}

// Badge kategori dengan label dari Tabel B.3
@Composable
fun BadgeKategori(kode: String, modifier: Modifier = Modifier, latar: Color = ChipAktif, warna: Color = DiAtasChipAktif) {
    Text(
        labelKategori(kode)?.let { stringResource(it) } ?: kode,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = warna,
        maxLines = 1,
        modifier = modifier.background(latar, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 3.dp),
    )
}

// Gambar dari URL (Coil). Gambar pengganti terlihat bila URL kosong, sedang dimuat, atau gagal dimuat.
@Composable
fun GambarBerita(url: String?, modifier: Modifier = Modifier, bentuk: Shape = RoundedCornerShape(8.dp)) {
    Box(modifier.clip(bentuk).background(JalurProgres), contentAlignment = Alignment.Center) {
        Icon(painterResource(R.drawable.ic_gambar), null, Modifier.size(24.dp), tint = TeksRedup)
        if (!url.isNullOrBlank()) {
            AsyncImage(url, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

// Shimmer saat memuat data jaringan (REQ-25, SRS 4.1)
@Composable
fun Modifier.shimmer(bentuk: Shape = BentukKartu): Modifier {
    val transisi = rememberInfiniteTransition(label = "shimmer")
    val alfa by transisi.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
        label = "alfa",
    )
    return background(JalurProgres.copy(alpha = alfa), bentuk)
}

@Composable
fun KartuShimmer(modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().background(PermukaanKartu, BentukKartu).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(80.dp).shimmer(RoundedCornerShape(8.dp)))
        Column(Modifier.weight(1f)) {
            Box(Modifier.fillMaxWidth(0.5f).height(14.dp).shimmer())
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(16.dp).shimmer())
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(0.7f).height(16.dp).shimmer())
        }
    }
}

// Empty State dengan tombol (REQ-25)
@Composable
fun KeadaanKosong(teks: String, tombol: String, tekan: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(R.drawable.ic_cari), null, Modifier.size(40.dp), tint = TeksRedup)
        Text(
            teks,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )
        TextButton(onClick = tekan) { Text(tombol) }
    }
}
