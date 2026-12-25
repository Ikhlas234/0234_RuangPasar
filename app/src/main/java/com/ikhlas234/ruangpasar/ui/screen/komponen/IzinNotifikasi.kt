package com.ikhlas234.ruangpasar.ui.screen.komponen

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.ikhlas234.ruangpasar.ui.viewmodel.SettingsViewModel

private const val IZIN = Manifest.permission.POST_NOTIFICATIONS

// REQ-68: setelah masuk dan membuka Beranda, dialog izin Android 13+ muncul satu kali.
@Composable
fun MintaIzinNotifikasi(pengaturan: SettingsViewModel) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val dialog = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { pengaturan.periksaIzin() }
    LaunchedEffect(Unit) { if (pengaturan.perluMintaIzin()) dialog.launch(IZIN) }
}

// REQ-68: menyalakan sakelar tanpa izin akan meminta izin ulang. Bila Android tidak lagi menampilkan
// dialognya (ditolak dua kali atau dimatikan lewat pengaturan), pengaturan aplikasi yang dibuka.
@Composable
fun aksiAlertBerita(pengaturan: SettingsViewModel, ditolak: () -> Unit): (Boolean) -> Unit {
    val layar = LocalActivity.current ?: return {}
    // Setelah ditolak sekali, Android memberi tanda bahwa dialognya masih bisa muncul. Tanda itu tidak ada
    // sebelum maupun sesudah permintaan berarti dialognya tidak muncul lagi.
    var pernahDitolak by rememberSaveable { mutableStateOf(false) }
    val dialog = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { diizinkan ->
        pengaturan.periksaIzin()
        if (!diizinkan) if (pernahDitolak || dialogMasihBisa(layar)) ditolak() else bukaPengaturanNotifikasi(layar)
    }
    return { nyala ->
        pengaturan.aturAlert(nyala)
        if (nyala && !pengaturan.notifikasiDiizinkan.value) {
            val perluIzin = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(layar, IZIN) != PackageManager.PERMISSION_GRANTED
            if (perluIzin) {
                pernahDitolak = dialogMasihBisa(layar)
                dialog.launch(IZIN)
            } else {
                bukaPengaturanNotifikasi(layar)
            }
        }
    }
}

private fun dialogMasihBisa(layar: Activity) = ActivityCompat.shouldShowRequestPermissionRationale(layar, IZIN)

private fun bukaPengaturanNotifikasi(layar: Activity) =
    layar.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, layar.packageName))
