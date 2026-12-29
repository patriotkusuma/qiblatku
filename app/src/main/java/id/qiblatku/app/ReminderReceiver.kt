package id.qiblatku.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import java.time.LocalDate

/**
 * Notifikasi pengingat sebelum adzan, iqamah, dan pengingat tracker.
 *
 * Bunyi memakai suara notifikasi bawaan perangkat (ringan, bukan adzan
 * penuh) dan menghormati mode senyap/Jangan Ganggu. Getar dapat
 * dimatikan di Pengaturan; karena Android 8+ mengatur getar per kanal,
 * dipakai kanal terpisah untuk getar/tanpa getar.
 */
object ReminderNotifications {

    private const val CHANNEL_REMINDER_VIBRATE = "pengingat_getar"
    private const val CHANNEL_REMINDER_PLAIN = "pengingat_tanpa_getar"
    private const val CHANNEL_IQAMAH_VIBRATE = "iqamah_getar"
    private const val CHANNEL_IQAMAH_PLAIN = "iqamah_tanpa_getar"
    private const val CHANNEL_IQAMAH_COUNTDOWN = "iqamah_hitung_mundur"

    // ID notifikasi: pengingat 2000+idx, iqamah 2100+idx,
    // hitung mundur iqamah 2200+idx, tracker 2300, uji 2400+.
    fun reminderNotificationId(prayerIndex: Int) = 2000 + prayerIndex
    fun iqamahNotificationId(prayerIndex: Int) = 2100 + prayerIndex
    fun iqamahCountdownNotificationId(prayerIndex: Int) = 2200 + prayerIndex
    const val TRACKER_NOTIFICATION_ID = 2300
    const val FASTING_NOTIFICATION_ID = 2350
    const val SAHUR_NOTIFICATION_ID = 2360
    const val BERBUKA_NOTIFICATION_ID = 2361
    const val ZAKAT_NOTIFICATION_ID = 2362
    const val ISBAT_NOTIFICATION_ID = 2363
    const val HAFALAN_NOTIFICATION_ID = 2364
    const val TEST_REMINDER_NOTIFICATION_ID = 2400
    const val TEST_IQAMAH_NOTIFICATION_ID = 2401
    const val TEST_IQAMAH_COUNTDOWN_NOTIFICATION_ID = 2402

    private fun ensureChannels(context: Context) {
        Lang.init(context)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val soundAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        fun channel(
            id: String, name: String, description: String,
            importance: Int, vibratePattern: LongArray?, withSound: Boolean
        ) {
            val ch = NotificationChannel(id, name, importance).apply {
                this.description = description
                if (withSound) setSound(soundUri, soundAttrs) else setSound(null, null)
                if (vibratePattern != null) {
                    enableVibration(true)
                    vibrationPattern = vibratePattern
                } else {
                    enableVibration(false)
                }
            }
            manager.createNotificationChannel(ch)
        }

        channel(
            CHANNEL_REMINDER_VIBRATE, "Pengingat sebelum adzan",
            "Pengingat ringan beberapa menit sebelum waktu sholat",
            NotificationManager.IMPORTANCE_DEFAULT,
            longArrayOf(0, 200, 120, 200), withSound = true
        )
        channel(
            CHANNEL_REMINDER_PLAIN, "Pengingat sebelum adzan (tanpa getar)",
            "Pengingat ringan beberapa menit sebelum waktu sholat",
            NotificationManager.IMPORTANCE_DEFAULT,
            null, withSound = true
        )
        channel(
            CHANNEL_IQAMAH_VIBRATE, "Iqamah",
            "Penanda singkat saat iqamah tiba",
            NotificationManager.IMPORTANCE_DEFAULT,
            longArrayOf(0, 400, 150, 400), withSound = true
        )
        channel(
            CHANNEL_IQAMAH_PLAIN, "Iqamah (tanpa getar)",
            "Penanda singkat saat iqamah tiba",
            NotificationManager.IMPORTANCE_DEFAULT,
            null, withSound = true
        )
        channel(
            CHANNEL_IQAMAH_COUNTDOWN, "Hitung mundur iqamah",
            "Hitung mundur menuju iqamah setelah adzan",
            NotificationManager.IMPORTANCE_LOW,
            null, withSound = false
        )
    }

    private fun builder(context: Context, channelId: String): Notification.Builder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, channelId)
        } else {
            @Suppress("DEPRECATION") Notification.Builder(context)
        }

    private fun openAppIntent(context: Context, screen: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_SCREEN, screen)
        }
        return PendingIntent.getActivity(
            context, screen.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun notify(context: Context, id: Int, notification: Notification) {
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try {
            manager.notify(id, notification)
        } catch (_: SecurityException) {
            // Izin notifikasi belum diberikan; alarm berikutnya tetap terjadwal.
        }
    }

    fun showReminder(
        context: Context, notificationId: Int,
        prayerName: String, minutesBefore: Int, prayerTimeLabel: String
    ) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val notification = builder(
            context, if (vibrate) CHANNEL_REMINDER_VIBRATE else CHANNEL_REMINDER_PLAIN
        )
            .setSmallIcon(R.drawable.ic_bell_ring)
            .setContentTitle(Lang.tr("$minutesBefore menit lagi $prayerName"))
            .setContentText(Lang.tr("$prayerName pukul $prayerTimeLabel. Siapkan diri untuk sholat.")
            )
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_HOME))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, notificationId, notification)
    }

    /** Hitung mundur iqamah di area notifikasi (chronometer mundur). */
    fun showIqamahCountdown(
        context: Context, notificationId: Int, prayerName: String, iqamahAtMillis: Long
    ) {
        ensureChannels(context)
        val remaining = (iqamahAtMillis - System.currentTimeMillis()).coerceAtLeast(0)
        val notification = builder(context, CHANNEL_IQAMAH_COUNTDOWN)
            .setSmallIcon(R.drawable.ic_timer)
            .setContentTitle(Lang.tr("Iqamah $prayerName"))
            .setContentText(Lang.tr("Hitung mundur menuju iqamah"))
            .setWhen(iqamahAtMillis)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setTimeoutAfter(remaining)
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_HOME))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, notificationId, notification)
    }

    fun showIqamah(context: Context, notificationId: Int, prayerName: String) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val notification = builder(
            context, if (vibrate) CHANNEL_IQAMAH_VIBRATE else CHANNEL_IQAMAH_PLAIN
        )
            .setSmallIcon(R.drawable.ic_mosque)
            .setContentTitle(Lang.tr("Iqamah $prayerName"))
            .setContentText(Lang.tr("Waktunya iqamah. Semoga sholatnya khusyuk."))
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_HOME))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, notificationId, notification)
    }

    fun cancelIqamahCountdown(context: Context, prayerIndex: Int) {
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(iqamahCountdownNotificationId(prayerIndex))
    }

    fun showFastingReminder(context: Context, reason: String) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val notification = builder(
            context, if (vibrate) CHANNEL_REMINDER_VIBRATE else CHANNEL_REMINDER_PLAIN
        )
            .setSmallIcon(R.drawable.ic_moon)
            .setContentTitle(Lang.tr("Besok $reason"))
            .setContentText(Lang.tr("Besok hari $reason. Siapkan sahur dan niatnya malam ini.")
            )
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_BELAJAR))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, FASTING_NOTIFICATION_ID, notification)
    }

    fun showSahurReminder(context: Context, minutesBefore: Int, imsakLabel: String) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val notification = builder(
            context, if (vibrate) CHANNEL_REMINDER_VIBRATE else CHANNEL_REMINDER_PLAIN
        )
            .setSmallIcon(R.drawable.ic_moon_star)
            .setContentTitle(Lang.tr("$minutesBefore menit lagi imsak"))
            .setContentText(Lang.tr("Imsak pukul $imsakLabel. Segera selesaikan sahur dan niat puasa.")
            )
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_RAMADAN))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, SAHUR_NOTIFICATION_ID, notification)
    }

    fun showBerbukaReminder(context: Context, maghribLabel: String) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val notification = builder(
            context, if (vibrate) CHANNEL_IQAMAH_VIBRATE else CHANNEL_IQAMAH_PLAIN
        )
            .setSmallIcon(R.drawable.ic_sunset)
            .setContentTitle(Lang.tr("Waktunya berbuka"))
            .setContentText(Lang.tr("Maghrib pukul $maghribLabel. Selamat berbuka puasa.")
            )
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_RAMADAN))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, BERBUKA_NOTIFICATION_ID, notification)
    }

    fun showZakatReminder(context: Context) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val notification = builder(
            context, if (vibrate) CHANNEL_REMINDER_VIBRATE else CHANNEL_REMINDER_PLAIN
        )
            .setSmallIcon(R.drawable.ic_doa)
            .setContentTitle(Lang.tr("Pengingat zakat"))
            .setContentText(Lang.tr("Hari ini tanggal pengingat zakat pilihanmu. " +
                    "Buka kalkulator zakat untuk menghitungnya.")
            )
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_ZAKAT))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, ZAKAT_NOTIFICATION_ID, notification)
    }

    /** Pengingat sehari sebelum perkiraan sidang isbat (v2.4.0). */
    fun showIsbatReminder(
        context: Context, entry: PenetapanLogic.Penetapan
    ) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val notification = builder(
            context, if (vibrate) CHANNEL_REMINDER_VIBRATE else CHANNEL_REMINDER_PLAIN
        )
            .setSmallIcon(R.drawable.ic_calendar)
            .setContentTitle(
                Lang.tr(PenetapanLogic.isbatReminderTitle(entry))
            )
            .setContentText(Lang.tr(PenetapanLogic.isbatReminderBody(entry)))
            .setStyle(
                Notification.BigTextStyle().bigText(
                    Lang.tr(PenetapanLogic.isbatReminderBody(entry))
                )
            )
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_KALENDER))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, ISBAT_NOTIFICATION_ID, notification)
    }

    /** Pengingat murajaah harian (v2.5.0), menyemangati. */
    fun showHafalanReminder(context: Context, jumlahHariIni: Int) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val (judul, isi) = HafalanLogic.teksPengingat(jumlahHariIni)
        val notification = builder(
            context, if (vibrate) CHANNEL_REMINDER_VIBRATE else CHANNEL_REMINDER_PLAIN
        )
            .setSmallIcon(R.drawable.ic_repeat)
            .setContentTitle(Lang.tr(judul))
            .setContentText(Lang.tr(isi))
            .setStyle(Notification.BigTextStyle().bigText(Lang.tr(isi)))
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_HAFALAN))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, HAFALAN_NOTIFICATION_ID, notification)
    }

    fun showTrackerReminder(context: Context, doneToday: Int) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val notification = builder(
            context, if (vibrate) CHANNEL_REMINDER_VIBRATE else CHANNEL_REMINDER_PLAIN
        )
            .setSmallIcon(R.drawable.ic_tracker)
            .setContentTitle(Lang.tr("Catatan sholat hari ini"))
            .setContentText(Lang.tr("Baru $doneToday dari 5 yang ditandai. " +
                    "Tandai yang sudah dikerjakan, pelan-pelan saja.")
            )
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_TRACKER))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, TRACKER_NOTIFICATION_ID, notification)
    }

    fun showQadhaReminder(context: Context, totalDebt: Int) {
        ensureChannels(context)
        val vibrate = AdhanSettings(context).reminderVibrate
        val notification = builder(
            context, if (vibrate) CHANNEL_REMINDER_VIBRATE else CHANNEL_REMINDER_PLAIN
        )
            .setSmallIcon(R.drawable.ic_tracker)
            .setContentTitle(Lang.tr("Catatan qadha"))
            .setContentText(Lang.tr(
                if (totalDebt > 0) {
                    "Ada $totalDebt sholat pada catatan qadhammu. " +
                        "Satu-satu saja, semampumu."
                } else {
                    "Catatan qadhammu kosong. Semoga istiqamah."
                }
            ))
            .setContentIntent(openAppIntent(context, MainActivity.SCREEN_TRACKER))
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        notify(context, TRACKER_NOTIFICATION_ID + 1, notification)
    }
}

/**
 * Penerima alarm pengingat/iqamah/tracker. Setelah menampilkan
 * notifikasi, semua alarm dijadwalkan ulang untuk kemunculan berikutnya
 * (pola yang sama dengan alarm adzan), sehingga tidak ada alarm ganda
 * atau sisa dari pengaturan lama.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(AdhanScheduler.EXTRA_TYPE) ?: return
        val prayerIndex = intent.getIntExtra(AdhanScheduler.EXTRA_PRAYER_INDEX, -1)
        val prayerName = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME) ?: "Sholat"
        val isTest = intent.getBooleanExtra(AdhanScheduler.EXTRA_TEST, false)

        when (type) {
            AdhanScheduler.TYPE_REMINDER -> {
                val minutes = intent.getIntExtra(AdhanScheduler.EXTRA_MINUTES, 10)
                val timeLabel =
                    intent.getStringExtra(AdhanScheduler.EXTRA_TIME_LABEL) ?: ""
                ReminderNotifications.showReminder(
                    context,
                    if (isTest) ReminderNotifications.TEST_REMINDER_NOTIFICATION_ID
                    else ReminderNotifications.reminderNotificationId(prayerIndex),
                    prayerName, minutes, timeLabel
                )
            }
            AdhanScheduler.TYPE_IQAMAH_COUNTDOWN -> {
                val iqamahAt = intent.getLongExtra(AdhanScheduler.EXTRA_IQAMAH_AT, 0L)
                if (iqamahAt > System.currentTimeMillis()) {
                    ReminderNotifications.showIqamahCountdown(
                        context,
                        if (isTest) {
                            ReminderNotifications.TEST_IQAMAH_COUNTDOWN_NOTIFICATION_ID
                        } else {
                            ReminderNotifications.iqamahCountdownNotificationId(prayerIndex)
                        },
                        prayerName, iqamahAt
                    )
                }
            }
            AdhanScheduler.TYPE_IQAMAH -> {
                if (!isTest && prayerIndex >= 0) {
                    ReminderNotifications.cancelIqamahCountdown(context, prayerIndex)
                }
                ReminderNotifications.showIqamah(
                    context,
                    if (isTest) ReminderNotifications.TEST_IQAMAH_NOTIFICATION_ID
                    else ReminderNotifications.iqamahNotificationId(prayerIndex),
                    prayerName
                )
            }
            AdhanScheduler.TYPE_FASTING -> {
                if (AdhanSettings(context).fastingReminderEnabled) {
                    ReminderNotifications.showFastingReminder(context, prayerName)
                }
            }
            AdhanScheduler.TYPE_SAHUR -> {
                val minutes = intent.getIntExtra(AdhanScheduler.EXTRA_MINUTES, 30)
                val timeLabel =
                    intent.getStringExtra(AdhanScheduler.EXTRA_TIME_LABEL) ?: ""
                ReminderNotifications.showSahurReminder(context, minutes, timeLabel)
            }
            AdhanScheduler.TYPE_BERBUKA -> {
                val timeLabel =
                    intent.getStringExtra(AdhanScheduler.EXTRA_TIME_LABEL) ?: ""
                ReminderNotifications.showBerbukaReminder(context, timeLabel)
            }
            AdhanScheduler.TYPE_ZAKAT -> {
                if (ZakatSettings(context).reminderEnabled) {
                    ReminderNotifications.showZakatReminder(context)
                }
            }
            AdhanScheduler.TYPE_QADHA -> {
                if (AdhanSettings(context).qadhaReminderEnabled) {
                    val store = TrackerStore(context)
                    val total = store.allQadhaDebts().sum()
                    store.close()
                    if (total > 0) {
                        ReminderNotifications.showQadhaReminder(context, total)
                    }
                }
            }
            AdhanScheduler.TYPE_ISBAT -> {
                if (PenetapanSettings(context).isbatReminderEnabled) {
                    val entry = PenetapanLogic.PAKET.firstOrNull {
                        it.acuan == AcuanKalender.PEMERINTAH && !it.resmi &&
                            it.judul() == prayerName
                    }
                    if (entry != null) {
                        ReminderNotifications.showIsbatReminder(context, entry)
                    }
                }
            }
            AdhanScheduler.TYPE_HAFALAN -> {
                val hafalan = HafalanLogic.decode(
                    context.getSharedPreferences(
                        "qiblatku", Context.MODE_PRIVATE
                    ).getString(HafalanLogic.PREFS_KEY, null)
                )
                if (hafalan.pengingatAktif) {
                    ReminderNotifications.showHafalanReminder(
                        context,
                        HafalanLogic.murajaahHariIni(
                            hafalan, LocalDate.now()
                        ).size
                    )
                }
            }
            AdhanScheduler.TYPE_TRACKER -> {
                if (AdhanSettings(context).trackerReminderEnabled) {
                    val store = TrackerStore(context)
                    val done = TrackerLogic.doneCount(store.dayStatus(LocalDate.now()))
                    store.close()
                    if (done < 5) ReminderNotifications.showTrackerReminder(context, done)
                }
            }
        }
        // Jadwalkan kemunculan berikutnya untuk semua alarm.
        AdhanScheduler.scheduleAll(context)
    }
}
