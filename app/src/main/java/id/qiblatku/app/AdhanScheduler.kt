package id.qiblatku.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Menjadwalkan semua alarm Qiblatku: adzan, pengingat sebelum adzan,
 * hitung mundur iqamah, penanda iqamah, pengingat tracker, dan
 * pembaruan widget.
 *
 * - Memakai alarm eksak (setExactAndAllowWhileIdle) bila izin
 *   SCHEDULE_EXACT_ALARM diberikan; bila tidak, jatuh ke alarm
 *   tidak-eksak (setAndAllowWhileIdle) yang bisa terlambat beberapa menit.
 * - Dipanggil ulang: setelah alarm berbunyi, saat boot, saat jam/zona
 *   waktu berubah, dan setiap lokasi/pengaturan berubah.
 * - Setiap jenis alarm punya kode permintaan dan aksi unik sendiri dan
 *   selalu dibatalkan/dijadwalkan ulang dari pengaturan terkini, sehingga
 *   tidak ada alarm ganda atau sisa dari pengaturan lama.
 * - Pengingat dan iqamah terpisah dari saklar adzan: mematikan adzan
 *   tidak mematikan pengingat/iqamah, dan sebaliknya.
 */
object AdhanScheduler {

    const val EXTRA_PRAYER_INDEX = "prayer_index"
    const val EXTRA_PRAYER_NAME = "prayer_name"
    const val EXTRA_TYPE = "alarm_type"
    const val EXTRA_MINUTES = "minutes"
    const val EXTRA_TIME_LABEL = "time_label"
    const val EXTRA_IQAMAH_AT = "iqamah_at"
    const val EXTRA_TEST = "is_test"

    const val TYPE_REMINDER = "reminder"
    const val TYPE_IQAMAH = "iqamah"
    const val TYPE_IQAMAH_COUNTDOWN = "iqamah_countdown"
    const val TYPE_TRACKER = "tracker"
    const val TYPE_WIDGET = "widget"
    const val TYPE_FASTING = "fasting"
    const val TYPE_SAHUR = "sahur"
    const val TYPE_BERBUKA = "berbuka"
    const val TYPE_ZAKAT = "zakat"
    const val TYPE_QADHA = "qadha"
    const val TYPE_ISBAT = "isbat"
    const val TYPE_HAFALAN = "hafalan"

    // Kode permintaan PendingIntent per jenis alarm (indeks sholat ditambah).
    private const val REQ_ADHAN_BASE = 0          // 0,2,3,4,5 (tetap dari v0.1)
    private const val REQ_REMINDER_BASE = 100
    private const val REQ_IQAMAH_BASE = 200
    private const val REQ_IQAMAH_COUNTDOWN_BASE = 300
    private const val REQ_TRACKER = 400
    private const val REQ_WIDGET = 500
    private const val REQ_FASTING = 510
    private const val REQ_SAHUR = 520
    private const val REQ_BERBUKA = 521
    private const val REQ_ZAKAT = 522
    private const val REQ_QADHA = 523
    private const val REQ_ISBAT = 524
    private const val REQ_HAFALAN = 525
    private const val REQ_TEST_ADHAN = 99
    private const val REQ_TEST_REMINDER = 601
    private const val REQ_TEST_IQAMAH = 602
    private const val REQ_TEST_IQAMAH_COUNTDOWN = 603

    /** Jam pengingat lembut tracker (21.00 waktu setempat). */
    private const val TRACKER_REMINDER_HOUR = 21

    fun scheduleAll(context: Context) {
        val settings = AdhanSettings(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()

        val prefs = context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        val lat = prefs.getFloat("lat", -6.23f).toDouble()
        val lng = prefs.getFloat("lng", 106.72f).toDouble()
        val tzHours = TimeZone.getDefault().getOffset(now) / 3_600_000.0

        val ramadan = RamadanSettings(context)
        fun times(dayOffset: Int): IntArray {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, dayOffset)
            val date = java.time.LocalDate.of(
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            return RustBridge.prayerTimesCalc(
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH), lat, lng, tzHours,
                // Makkah: Isya Maghrib+120 selama mode Ramadhan aktif.
                PersonalizationSettings(context).params(ramadan.isActive(date))
            )
        }

        val todayTimes = times(0)
        val tomorrowTimes = times(1)

        // ---- Adzan ----
        if (settings.masterEnabled) {
            val alarms = ScheduleLogic.upcomingAlarms(
                now, todayTimes, tomorrowTimes, settings.enabledPrayers()
            )
            for ((idx, triggerAt) in alarms) {
                setAlarm(alarmManager, triggerAt, adhanPendingIntent(context, idx))
            }
            alarms.minByOrNull { it.second }?.let { (idx, triggerAt) ->
                AdhanLog.scheduled(
                    context, ScheduleLogic.PRAYER_NAMES[idx], triggerAt,
                    canScheduleExact(context)
                )
            }
            for (idx in ScheduleLogic.OBLIGATORY) {
                if (idx !in settings.enabledPrayers()) {
                    alarmManager.cancel(adhanPendingIntent(context, idx))
                }
            }
        } else {
            for (idx in ScheduleLogic.OBLIGATORY) {
                alarmManager.cancel(adhanPendingIntent(context, idx))
            }
        }

        // ---- Pengingat sebelum adzan ----
        val reminderByIndex = ScheduleLogic.upcomingReminders(
            now, todayTimes, tomorrowTimes, settings.reminderMinutesMap()
        ).toMap()
        for (idx in ScheduleLogic.OBLIGATORY) {
            val triggerAt = reminderByIndex[idx]
            if (triggerAt != null) {
                val prayerAt = triggerAt + settings.reminderMinutes(idx) * 60_000L
                setAlarm(
                    alarmManager, triggerAt,
                    reminderPendingIntent(
                        context, REQ_REMINDER_BASE + idx, TYPE_REMINDER, idx,
                        minutes = settings.reminderMinutes(idx),
                        timeLabel = timeLabel(prayerAt)
                    )
                )
            } else {
                alarmManager.cancel(
                    reminderPendingIntent(context, REQ_REMINDER_BASE + idx, TYPE_REMINDER, idx)
                )
            }
        }

        // ---- Iqamah: penanda saat iqamah + notifikasi hitung mundur ----
        val iqamahByIndex = ScheduleLogic.upcomingIqamah(
            now, todayTimes, tomorrowTimes, settings.iqamahGapsMap()
        ).toMap()
        for (idx in ScheduleLogic.OBLIGATORY) {
            val iqamahAt = iqamahByIndex[idx]
            if (iqamahAt != null) {
                setAlarm(
                    alarmManager, iqamahAt,
                    reminderPendingIntent(context, REQ_IQAMAH_BASE + idx, TYPE_IQAMAH, idx)
                )
                // Notifikasi hitung mundur dipasang tepat saat adzan tiba
                // (tetap bekerja meski adzan sholat itu dimatikan). Bila
                // adzan hari ini sudah lewat tetapi iqamah belum, pasang
                // sekarang juga agar hitung mundur langsung tampil.
                val adhanAt = iqamahAt - settings.iqamahGap(idx) * 60_000L
                val countdownAt = if (adhanAt > now) adhanAt else now + 1_000L
                setAlarm(
                    alarmManager, countdownAt,
                    reminderPendingIntent(
                        context, REQ_IQAMAH_COUNTDOWN_BASE + idx,
                        TYPE_IQAMAH_COUNTDOWN, idx, iqamahAt = iqamahAt
                    )
                )
            } else {
                alarmManager.cancel(
                    reminderPendingIntent(context, REQ_IQAMAH_BASE + idx, TYPE_IQAMAH, idx)
                )
                alarmManager.cancel(
                    reminderPendingIntent(
                        context, REQ_IQAMAH_COUNTDOWN_BASE + idx,
                        TYPE_IQAMAH_COUNTDOWN, idx
                    )
                )
                ReminderNotifications.cancelIqamahCountdown(context, idx)
            }
        }

        // ---- Pengingat lembut tracker (jam pilihan pengguna) ----
        if (settings.trackerReminderEnabled) {
            val minutes = settings.trackerReminderMinutes
            val triggerAt = ScheduleLogic.nextOffsetOccurrenceMillis(
                now, minutes, minutes, 0
            )
            setAlarm(
                alarmManager, triggerAt,
                reminderPendingIntent(context, REQ_TRACKER, TYPE_TRACKER, -1)
            )
        } else {
            alarmManager.cancel(
                reminderPendingIntent(context, REQ_TRACKER, TYPE_TRACKER, -1)
            )
        }

        // ---- Pengingat qadha pekanan (Minggu 19.30, v1.4) ----
        if (settings.qadhaReminderEnabled) {
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 19)
            cal.set(Calendar.MINUTE, 30)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY ||
                cal.timeInMillis <= now
            ) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            setAlarm(
                alarmManager, cal.timeInMillis,
                reminderPendingIntent(context, REQ_QADHA, TYPE_QADHA, -1)
            )
        } else {
            alarmManager.cancel(
                reminderPendingIntent(context, REQ_QADHA, TYPE_QADHA, -1)
            )
        }

        // ---- Pengingat puasa sunnah (19.30 malam sebelumnya, v0.4) ----
        if (settings.fastingReminderEnabled) {
            val (triggerAt, reason) = BelajarLogic.nextFastingReminder(now)
            setAlarm(
                alarmManager, triggerAt,
                reminderPendingIntent(
                    context, REQ_FASTING, TYPE_FASTING, -1,
                    prayerName = reason
                )
            )
        } else {
            alarmManager.cancel(
                reminderPendingIntent(context, REQ_FASTING, TYPE_FASTING, -1)
            )
        }

        // ---- Ramadhan: pengingat sahur & berbuka (v1.0) ----
        val today = java.time.LocalDate.now()
        val activeToday = ramadan.isActive(today)
        val activeTomorrow = ramadan.isActive(today.plusDays(1))
        val sahurAt = RamadanLogic.nextSahurReminder(
            now, todayTimes, tomorrowTimes,
            ramadan.imsakOffset, ramadan.sahurReminderMinutes,
            activeToday, activeTomorrow
        )
        if (sahurAt != null) {
            val imsakAt = sahurAt + ramadan.sahurReminderMinutes * 60_000L
            setAlarm(
                alarmManager, sahurAt,
                reminderPendingIntent(
                    context, REQ_SAHUR, TYPE_SAHUR, -1,
                    prayerName = "Sahur",
                    minutes = ramadan.sahurReminderMinutes,
                    timeLabel = timeLabel(imsakAt)
                )
            )
        } else {
            alarmManager.cancel(
                reminderPendingIntent(context, REQ_SAHUR, TYPE_SAHUR, -1)
            )
        }
        val berbukaAt = if (ramadan.berbukaReminderEnabled) {
            RamadanLogic.nextBerbukaReminder(
                now, todayTimes, tomorrowTimes, activeToday, activeTomorrow
            )
        } else {
            null
        }
        if (berbukaAt != null) {
            setAlarm(
                alarmManager, berbukaAt,
                reminderPendingIntent(
                    context, REQ_BERBUKA, TYPE_BERBUKA, -1,
                    prayerName = "Berbuka", timeLabel = timeLabel(berbukaAt)
                )
            )
        } else {
            alarmManager.cancel(
                reminderPendingIntent(context, REQ_BERBUKA, TYPE_BERBUKA, -1)
            )
        }

        // ---- Pengingat zakat tahunan Hijriah (v1.0) ----
        val zakat = ZakatSettings(context)
        if (zakat.reminderEnabled) {
            val triggerAt = ZakatLogic.nextReminderMillis(
                now, zakat.reminderMonth, zakat.reminderDay
            )
            setAlarm(
                alarmManager, triggerAt,
                reminderPendingIntent(context, REQ_ZAKAT, TYPE_ZAKAT, -1)
            )
        } else {
            alarmManager.cancel(
                reminderPendingIntent(context, REQ_ZAKAT, TYPE_ZAKAT, -1)
            )
        }

        // ---- Pengingat sidang isbat pemerintah (v2.4.0) ----
        // Berbunyi pukul 19.30 sehari sebelum perkiraan sidang
        // isbat awal Ramadhan/Syawal/Dzulhijjah yang belum resmi.
        val penetapan = PenetapanSettings(context)
        val isbat = if (penetapan.isbatReminderEnabled) {
            PenetapanLogic.nextIsbatReminder(now)
        } else {
            null
        }
        if (isbat != null) {
            setAlarm(
                alarmManager, isbat.triggerMillis,
                reminderPendingIntent(
                    context, REQ_ISBAT, TYPE_ISBAT, -1,
                    prayerName = isbat.entry.judul()
                )
            )
        } else {
            alarmManager.cancel(
                reminderPendingIntent(context, REQ_ISBAT, TYPE_ISBAT, -1)
            )
        }

        // ---- Pengingat murajaah harian opsional (v2.5.0) ----
        // Sekali sehari pada jam pilihan pengguna, bahasa
        // menyemangati dan dapat dimatikan dari layar Hafalan.
        val hafalan = HafalanLogic.decode(
            prefs.getString(HafalanLogic.PREFS_KEY, null)
        )
        if (hafalan.pengingatAktif) {
            setAlarm(
                alarmManager,
                HafalanLogic.pengingatBerikutnyaMillis(
                    now, hafalan.menitPengingat
                ),
                reminderPendingIntent(
                    context, REQ_HAFALAN, TYPE_HAFALAN, -1
                )
            )
        } else {
            alarmManager.cancel(
                reminderPendingIntent(
                    context, REQ_HAFALAN, TYPE_HAFALAN, -1
                )
            )
        }

        // ---- Widget: segarkan sekarang + jadwalkan pembaruan berikutnya ----
        PrayerWidgets.updateAll(context)
        scheduleWidgetRefresh(context, alarmManager, now)
    }

    /**
     * Pembaruan widget berikutnya: pada awal menit berikutnya (hitung
     * mundur menit tetap akurat) hanya bila ada widget terpasang, agar
     * tidak membangunkan perangkat tanpa perlu.
     */
    private fun scheduleWidgetRefresh(
        context: Context, alarmManager: AlarmManager, now: Long
    ) {
        val pi = reminderPendingIntent(context, REQ_WIDGET, TYPE_WIDGET, -1)
        if (!PrayerWidgets.hasAnyWidget(context)) {
            alarmManager.cancel(pi)
            return
        }
        val nextMinute = (now / 60_000L + 1) * 60_000L + 500L
        // Tidak eksak dan tidak membangunkan CPU: widget boleh bergeser
        // beberapa detik demi baterai.
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, nextMinute, pi)
        } catch (_: SecurityException) {
            // Abaikan; pembaruan berikutnya dijadwalkan ulang saat aplikasi dibuka.
        }
    }

    /** Alarm uji: adzan berbunyi 1 menit dari sekarang. */
    fun scheduleTest(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_INDEX, -1)
            putExtra(EXTRA_PRAYER_NAME, "Uji Coba")
        }
        val pi = PendingIntent.getBroadcast(
            context, REQ_TEST_ADHAN, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = System.currentTimeMillis() + 60_000
        setAlarm(alarmManager, triggerAt, pi)
        AdhanLog.scheduled(context, "Uji Coba", triggerAt, canScheduleExact(context))
    }

    /** Uji pengingat: notifikasi pengingat muncul 15 detik lagi. */
    fun scheduleTestReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + 15_000
        val pi = reminderPendingIntent(
            context, REQ_TEST_REMINDER, TYPE_REMINDER, -1,
            prayerName = "Uji Coba", minutes = 10,
            timeLabel = timeLabel(triggerAt + 10 * 60_000L), isTest = true
        )
        setAlarm(alarmManager, triggerAt, pi)
    }

    /** Uji iqamah: hitung mundur 1 menit mulai sekarang, lalu penanda. */
    fun scheduleTestIqamah(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val iqamahAt = now + 60_000
        setAlarm(
            alarmManager, now + 1_000,
            reminderPendingIntent(
                context, REQ_TEST_IQAMAH_COUNTDOWN, TYPE_IQAMAH_COUNTDOWN, -1,
                prayerName = "Uji Coba", iqamahAt = iqamahAt, isTest = true
            )
        )
        setAlarm(
            alarmManager, iqamahAt,
            reminderPendingIntent(
                context, REQ_TEST_IQAMAH, TYPE_IQAMAH, -1,
                prayerName = "Uji Coba", isTest = true
            )
        )
    }

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    private fun timeLabel(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(
            Locale.US, "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)
        )
    }

    private fun setAlarm(alarmManager: AlarmManager, triggerAt: Long, pi: PendingIntent) {
        val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        try {
            if (exact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                // Cadangan: tidak eksak, bisa terlambat beberapa menit oleh sistem.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun adhanPendingIntent(context: Context, prayerIndex: Int): PendingIntent {
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_INDEX, prayerIndex)
            putExtra(EXTRA_PRAYER_NAME, ScheduleLogic.PRAYER_NAMES[prayerIndex])
        }
        return PendingIntent.getBroadcast(
            context, REQ_ADHAN_BASE + prayerIndex, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun reminderPendingIntent(
        context: Context,
        requestCode: Int,
        type: String,
        prayerIndex: Int,
        prayerName: String = if (prayerIndex >= 0) {
            ScheduleLogic.PRAYER_NAMES[prayerIndex]
        } else {
            "Sholat"
        },
        minutes: Int = 0,
        timeLabel: String = "",
        iqamahAt: Long = 0L,
        isTest: Boolean = false
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            // Aksi unik per jenis+sholat agar PendingIntent tidak tertukar
            // saat dibatalkan (extras tidak ikut membedakan PendingIntent).
            // Alarm uji (indeks -1) dibedakan lewat kode permintaannya.
            action = "id.qiblatku.app.ALARM.$type.$prayerIndex.$requestCode"
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_PRAYER_INDEX, prayerIndex)
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_MINUTES, minutes)
            putExtra(EXTRA_TIME_LABEL, timeLabel)
            putExtra(EXTRA_IQAMAH_AT, iqamahAt)
            putExtra(EXTRA_TEST, isTest)
        }
        return PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
