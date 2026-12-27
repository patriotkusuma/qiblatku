package id.qiblatku.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Penerima alarm adzan: memulai layanan latar depan pemutar adzan,
 * lalu menjadwalkan ulang alarm untuk hari berikutnya.
 */
class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Adzan didahulukan: murottal yang sedang berbunyi dijeda dulu.
        if (MurottalState.playing) {
            MurottalService.send(
                context,
                Intent(context, MurottalService::class.java)
                    .setAction(MurottalService.ACTION_PAUSE)
            )
        }
        val prayerName = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME) ?: "Sholat"
        AdhanLog.fired(context, prayerName)
        val serviceIntent = Intent(context, AdhanService::class.java).apply {
            action = AdhanService.ACTION_PLAY
            putExtra(AdhanScheduler.EXTRA_PRAYER_NAME, prayerName)
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (_: Exception) {
            // MIUI dan pembatasan latar belakang lain dapat menolak
            // layanan. Catat kegagalan dan tampilkan pemberitahuan
            // besar agar waktu sholat tidak hilang diam-diam.
            AdhanLog.failed(context, prayerName)
            AdhanFallbackNotification.show(context, prayerName)
        }
        // Jadwalkan kemunculan berikutnya (besok) untuk semua sholat.
        AdhanScheduler.scheduleAll(context)
    }
}

/**
 * Menjadwalkan ulang alarm setelah perangkat menyala, aplikasi diperbarui,
 * atau jam/zona waktu berubah.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> AdhanScheduler.scheduleAll(context)
        }
    }
}
