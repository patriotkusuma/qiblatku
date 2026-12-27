package id.qiblatku.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build

/** Pemberitahuan cadangan bila HP menolak pemutar adzan latar. */
object AdhanFallbackNotification {
    fun show(context: Context, prayerName: String) {
        try {
            Lang.init(context)
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    "adhan_fallback", "Adzan",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Pemberitahuan waktu sholat"
                    setSound(
                        android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI,
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
            val openIntent = PendingIntent.getActivity(
                context, 2001, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(context, "adhan_fallback")
            } else {
                @Suppress("DEPRECATION") Notification.Builder(context)
            }
            val notification = builder
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(Lang.tr("Waktu $prayerName telah tiba"))
                .setContentText(
                    Lang.tr("Ketuk untuk membuka Qiblatku dan periksa izin adzan")
                )
                .setContentIntent(openIntent)
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_ALARM)
                .build()
            manager.notify(2001, notification)
        } catch (_: Exception) {
            // Tidak ada jalur lain yang aman dari receiver latar.
        }
    }
}
