package com.ikhlas234.ruangpasar.util

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ikhlas234.ruangpasar.MainActivity
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.RuangPasarApp
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

// Alert Berita Pasar (REQ-68): jadwal pengecekan dengan WorkManager dan notifikasi lokal, tanpa FCM.
object AlertBerita {
    // Tanda pada Intent bahwa aplikasi dibuka dari notifikasi HP
    const val BUKA_NOTIFIKASI = "buka_notifikasi"

    private const val PEKERJAAN = "alert_berita"
    private const val KANAL = "alert_berita"
    private const val ID_NOTIFIKASI = 1
    private const val JUDUL_DITAMPILKAN = 5

    // 15 menit adalah jarak terpendek yang diizinkan WorkManager. Pekerjaan bernama unik, jadi tidak pernah ganda.
    fun jadwalkan(context: Context) {
        val pekerjaan = PeriodicWorkRequestBuilder<BeritaWorker>(15, TimeUnit.MINUTES)
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(PEKERJAAN, ExistingPeriodicWorkPolicy.KEEP, pekerjaan)
    }

    fun batalkan(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(PEKERJAAN)
        hapusNotifikasi(context)
    }

    fun hapusNotifikasi(context: Context) = NotificationManagerCompat.from(context).cancel(ID_NOTIFIKASI)

    // Kanal notifikasi yang terlihat di pengaturan Android. Namanya diperbarui saat bahasa berganti.
    fun siapkanKanal(context: Context) = NotificationManagerCompat.from(context).createNotificationChannel(
        NotificationChannelCompat.Builder(KANAL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(context.getString(R.string.alert_berita))
            .setDescription(context.getString(R.string.alert_kanal))
            .build()
    )

    // Izin POST_NOTIFICATIONS (Android 13+), notifikasi aplikasi, dan kanalnya harus sama-sama menyala.
    fun diizinkan(context: Context): Boolean {
        val pengelola = NotificationManagerCompat.from(context)
        return pengelola.areNotificationsEnabled() &&
            pengelola.getNotificationChannelCompat(KANAL)?.importance != NotificationManagerCompat.IMPORTANCE_NONE
    }

    // Satu notifikasi untuk semua berita baru. Hilang saat diketuk dan membuka layar Notifikasi.
    @SuppressLint("MissingPermission") // sudah diperiksa di diizinkan()
    fun tampilkan(context: Context, berita: List<BeritaDto>) {
        if (berita.isEmpty() || !diizinkan(context)) return
        val teks = ContextCompat.getContextForLanguage(context)
        siapkanKanal(teks)
        val buka = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(BUKA_NOTIFIKASI, true)
        val gaya = NotificationCompat.InboxStyle()
        berita.take(JUDUL_DITAMPILKAN).forEach { gaya.addLine(it.title) }
        val notifikasi = NotificationCompat.Builder(context, KANAL)
            .setSmallIcon(R.drawable.ic_tren_naik)
            .setColor(HijauLime.toArgb())
            .setContentTitle(teks.resources.getQuantityString(R.plurals.alert_judul, berita.size, berita.size))
            .setContentText(berita.first().title)
            .setStyle(gaya)
            .setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(context, 0, buka, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            .build()
        NotificationManagerCompat.from(context).notify(ID_NOTIFIKASI, notifikasi)
    }
}

// Dijalankan WorkManager setiap 15 menit, termasuk saat aplikasi ditutup.
class BeritaWorker(context: Context, parameter: WorkerParameters) : CoroutineWorker(context, parameter) {
    override suspend fun doWork(): Result {
        val aplikasi = applicationContext as RuangPasarApp
        if (aplikasi.authRepository.pengguna.first() == null) {
            AlertBerita.batalkan(aplikasi)
        } else if (AlertBerita.diizinkan(aplikasi)) {
            AlertBerita.tampilkan(aplikasi, aplikasi.newsRepository.periksaBeritaBaru())
        }
        return Result.success()
    }
}
