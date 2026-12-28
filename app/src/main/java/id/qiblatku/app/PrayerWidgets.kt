package id.qiblatku.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Widget layar utama Qiblatku (v0.2, berilustrasi sejak v0.3): ukuran
 * kecil dan sedang.
 *
 * Kedua widget WAJIB menampilkan ilustrasi gambar masjid yang berganti
 * pagi/siang/sore/malam mengikuti jadwal sholat lokasi aktif, sama
 * seperti kartu Beranda (permintaan pengguna; dicatat di PRD.md).
 * Jangan hilangkan ilustrasi ini pada revisi berikutnya.
 *
 * Data dihitung dari lokasi tersimpan + inti Rust, sama seperti di
 * aplikasi. Pembaruan terjadwal tiap menit hanya bila widget terpasang
 * (lihat AdhanScheduler), ditambah pembaruan langsung setiap jadwal/
 * lokasi/pengaturan berubah dan setelah restart (BootReceiver).
 * Ketuk widget membuka Beranda; tombol kiblat membuka layar Kiblat.
 *
 * Ketahanan penambahan widget: kegagalan apa pun saat memuat data
 * (lokasi kosong, RustBridge gagal dimuat, dsb.) TIDAK boleh membuat
 * widget gagal ditambahkan atau tampil sebagai galat di launcher.
 * Karena itu semua jalur di berkas ini dibungkus try/catch: bila data
 * gagal dimuat, widget tetap dipasang dengan RemoteViews awal dari
 * layout (teks bawaan + ilustrasi pagi) dan PendingIntent klik tetap
 * terpasang. Throwable ikut ditangkap karena kegagalan memuat pustaka
 * Rust berbentuk UnsatisfiedLinkError (Error, bukan Exception).
 */
object PrayerWidgets {

    /** Jalankan [block]; kembalikan [fallback] bila gagal apa pun. */
    private inline fun <T> safely(fallback: T, block: () -> T): T =
        try {
            block()
        } catch (t: Throwable) {
            fallback
        }

    fun hasAnyWidget(context: Context): Boolean = safely(false) {
        val manager = AppWidgetManager.getInstance(context)
        manager.getAppWidgetIds(
            ComponentName(context, PrayerWidgetSmall::class.java)
        ).isNotEmpty() || manager.getAppWidgetIds(
            ComponentName(context, PrayerWidgetMedium::class.java)
        ).isNotEmpty()
    }

    fun updateAll(context: Context) {
        Lang.init(context)
        safely(Unit) {
            val manager = AppWidgetManager.getInstance(context)
            val smallIds = manager.getAppWidgetIds(
                ComponentName(context, PrayerWidgetSmall::class.java)
            )
            for (id in smallIds) {
                updateOne(context, manager, id, R.layout.widget_small) {
                    buildSmall(context)
                }
            }
            val mediumIds = manager.getAppWidgetIds(
                ComponentName(context, PrayerWidgetMedium::class.java)
            )
            for (id in mediumIds) {
                updateOne(context, manager, id, R.layout.widget_medium) {
                    buildMedium(context)
                }
            }
        }
    }

    /**
     * Pasang satu widget; kegagalan pada satu id tidak menghentikan
     * id lain. Bila pembangunan tampilan gagal total, coba sekali lagi
     * dengan RemoteViews polos dari layout awal.
     */
    private fun updateOne(
        context: Context, manager: AppWidgetManager, id: Int,
        fallbackLayout: Int, build: () -> RemoteViews
    ) {
        val views = safely<RemoteViews?>(null) { build() }
            ?: safely<RemoteViews?>(null) {
                RemoteViews(context.packageName, fallbackLayout)
            }
        if (views != null) {
            safely(Unit) { manager.updateAppWidget(id, views) }
        }
    }

    private class WidgetData(
        val placeName: String,
        val todayTimes: IntArray,
        val next: ScheduleLogic.NextPrayerInfo,
        val countdown: String,
        /** Periode ilustrasi: "pagi", "siang", "sore", atau "malam". */
        val period: String,
        /** Peristiwa Ramadhan berikutnya (Imsak/Berbuka), bila mode aktif. */
        val ramadanEvent: RamadanLogic.RamadanEvent? = null,
        val ramadanActive: Boolean = false
    )

    /**
     * Ilustrasi widget per ukuran (v2.2). Akar widget terlihat
     * kosong: ilustrasi lama masjidnya kecil di kanan dengan
     * langit kosong lebar di kiri, dan centerCrop widget kecil
     * persegi memotong masjidnya sehingga tersisa langit.
     * Sekarang widget kecil memakai potongan persegi masjid
     * besar, widget jadwal potongan lebar masjid lebih besar.
     */
    private fun artDrawable(data: WidgetData, small: Boolean): Int {
        val key = ReadingLayoutLogic.widgetArtVariant(
            data.period, data.ramadanActive, small
        ).removeSuffix("_kecil").removeSuffix("_lebar")
        return if (small) {
            when (key) {
                "pagi" -> R.drawable.widget_pagi_kecil
                "siang" -> R.drawable.widget_siang_kecil
                "sore" -> R.drawable.widget_sore_kecil
                "ramadan" -> R.drawable.widget_ramadan_kecil
                else -> R.drawable.widget_malam_kecil
            }
        } else {
            when (key) {
                "pagi" -> R.drawable.widget_pagi_lebar
                "siang" -> R.drawable.widget_siang_lebar
                "sore" -> R.drawable.widget_sore_lebar
                "ramadan" -> R.drawable.widget_ramadan_lebar
                else -> R.drawable.widget_malam_lebar
            }
        }
    }

    private fun loadData(context: Context): WidgetData {
        val prefs = context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
        val lat = prefs.getFloat("lat", -6.23f).toDouble()
        val lng = prefs.getFloat("lng", 106.72f).toDouble()
        val placeName = prefs.getString("name", "Ciledug, Kota Tangerang")
            ?: "Ciledug, Kota Tangerang"
        val displayName = prefs.getString("display_name", "") ?: ""
        val name = displayName.ifBlank { placeName }
        val isDemo = prefs.getBoolean("demo", true)
        val now = System.currentTimeMillis()
        val tzHours = TimeZone.getDefault().getOffset(now) / 3_600_000.0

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
                PersonalizationSettings(context)
                    .params(RamadanSettings(context).isActive(date))
            )
        }

        val today = times(0)
        val tomorrow = times(1)
        val next = ScheduleLogic.nextPrayerInfo(now, today, tomorrow)
        val ramadan = RamadanSettings(context)
        val todayDate = java.time.LocalDate.now()
        val ramadanEvent = RamadanLogic.nextEvent(
            now, today, tomorrow, ramadan.imsakOffset,
            ramadan.isActive(todayDate), ramadan.isActive(todayDate.plusDays(1))
        )
        val calNow = Calendar.getInstance()
        val nowMinutes = calNow.get(Calendar.HOUR_OF_DAY) * 60 +
            calNow.get(Calendar.MINUTE)
        return WidgetData(
            placeName = name + if (isDemo) " (contoh)" else "",
            todayTimes = today,
            next = next,
            countdown = ScheduleLogic.countdownLabel(now, next.triggerMillis),
            period = ScheduleLogic.timeOfDayPeriod(
                nowMinutes, today[0], today[2], today[3], today[4]
            ),
            ramadanEvent = ramadanEvent,
            ramadanActive = ramadan.isActive(todayDate)
        )
    }

    private fun formatMinutes(minutes: Int): String =
        String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)

    /**
     * Hitung mundur ringkas untuk widget kecil agar jam + sisa waktu
     * muat pada lebar minimum 110dp: "2 j 05 mnt lagi" menjadi
     * "2j 05m", "45 mnt lagi" menjadi "45m", "sekarang" tetap.
     */
    private fun compactCountdown(countdown: String): String =
        countdown.removeSuffix(" lagi")
            .replace(" j ", "j ")
            .replace(" mnt", "m")

    private fun openIntent(context: Context, screen: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_SCREEN, screen)
        }
        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Pasang ketuk buka Beranda/Kiblat; tidak boleh menggagalkan widget. */
    private fun attachClicks(
        context: Context, views: RemoteViews,
        homeRequestCode: Int, kiblatRequestCode: Int
    ) {
        safely(Unit) {
            views.setOnClickPendingIntent(
                R.id.widget_root, openIntent(context, MainActivity.SCREEN_HOME, homeRequestCode)
            )
        }
        safely(Unit) {
            views.setOnClickPendingIntent(
                R.id.widget_kiblat,
                openIntent(context, MainActivity.SCREEN_KIBLAT, kiblatRequestCode)
            )
        }
    }

    private fun buildSmall(context: Context): RemoteViews {
        Lang.init(context)
        val views = RemoteViews(context.packageName, R.layout.widget_small)
        safely(Unit) {
            views.setTextViewText(R.id.widget_kiblat, Lang.tr("Kiblat"))
        }
        // Bila data gagal dimuat, teks bawaan layout tetap tampil dan
        // widget tetap bisa ditambahkan; klik dipasang di bawah.
        val data = safely<WidgetData?>(null) { loadData(context) }
        if (data != null) {
            safely(Unit) {
                val nextName = Lang.prayerName(data.next.index)
                val nextTime = formatMinutes(
                    if (data.next.isTomorrow) {
                        // Jam Subuh besok diturunkan dari epoch pemicunya.
                        val cal = Calendar.getInstance()
                            .apply { timeInMillis = data.next.triggerMillis }
                        cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
                    } else {
                        data.todayTimes[data.next.index]
                    }
                )
                views.setImageViewResource(R.id.widget_art, artDrawable(data, small = true))
                views.setTextViewText(R.id.widget_place, data.placeName)
                val event = data.ramadanEvent
                views.setTextViewText(
                    R.id.widget_next_label,
                    Lang.tr(when {
                        event != null -> "Ramadhan \u2022 ${event.label}"
                        data.next.isTomorrow -> "Berikutnya (besok)"
                        else -> "Berikutnya"
                    })
                )
                views.setTextViewText(R.id.widget_next_name, nextName)
                views.setTextViewText(
                    R.id.widget_countdown,
                    if (event != null) {
                        val cal = Calendar.getInstance()
                            .apply { timeInMillis = event.triggerMillis }
                        val eventTime = formatMinutes(
                            cal.get(Calendar.HOUR_OF_DAY) * 60 +
                                cal.get(Calendar.MINUTE)
                        )
                        val left = ScheduleLogic.countdownLabel(
                            System.currentTimeMillis(), event.triggerMillis
                        )
                        "$eventTime \u2022 ${compactCountdown(left)}"
                    } else {
                        "$nextTime \u2022 ${compactCountdown(data.countdown)}"
                    }
                )
            }
        }
        attachClicks(context, views, homeRequestCode = 700, kiblatRequestCode = 701)
        return views
    }

    private fun buildMedium(context: Context): RemoteViews {
        Lang.init(context)
        val views = RemoteViews(context.packageName, R.layout.widget_medium)
        safely(Unit) {
            views.setTextViewText(R.id.widget_kiblat, Lang.tr("Kiblat"))
        }
        val data = safely<WidgetData?>(null) { loadData(context) }
        if (data != null) {
            safely(Unit) {
                val nextName = Lang.prayerName(data.next.index)
                views.setImageViewResource(R.id.widget_art, artDrawable(data, small = false))
                views.setTextViewText(R.id.widget_place, data.placeName)
                val event = data.ramadanEvent
                views.setTextViewText(
                    R.id.widget_next_label,
                    Lang.tr(if (event != null) {
                        val left = ScheduleLogic.countdownLabel(
                            System.currentTimeMillis(), event.triggerMillis
                        )
                        "${event.label} $left"
                    } else {
                        "$nextName ${data.countdown}" +
                            if (data.next.isTomorrow) " (besok)" else ""
                    })
                )

                val cellIds = listOf(
                    R.id.widget_cell_subuh, R.id.widget_cell_dzuhur, R.id.widget_cell_ashar,
                    R.id.widget_cell_maghrib, R.id.widget_cell_isya
                )
                val nameIds = listOf(
                    R.id.widget_name_subuh, R.id.widget_name_dzuhur, R.id.widget_name_ashar,
                    R.id.widget_name_maghrib, R.id.widget_name_isya
                )
                val timeIds = listOf(
                    R.id.widget_time_subuh, R.id.widget_time_dzuhur, R.id.widget_time_ashar,
                    R.id.widget_time_maghrib, R.id.widget_time_isya
                )
                for ((position, idx) in ScheduleLogic.OBLIGATORY.withIndex()) {
                    views.setTextViewText(nameIds[position], Lang.prayerName(idx))
                    views.setTextViewText(timeIds[position], formatMinutes(data.todayTimes[idx]))
                    val isNext = !data.next.isTomorrow && data.next.index == idx
                    views.setInt(
                        cellIds[position], "setBackgroundResource",
                        if (isNext) R.drawable.widget_cell_highlight else 0
                    )
                    views.setTextColor(
                        timeIds[position],
                        if (isNext) Color.WHITE else Color.parseColor("#E3F1FC")
                    )
                }
            }
        }
        attachClicks(context, views, homeRequestCode = 702, kiblatRequestCode = 703)
        return views
    }
}

/** Widget kecil: sholat berikutnya, jam, dan hitung mundur. */
class PrayerWidgetSmall : AppWidgetProvider() {
    override fun onUpdate(
        context: Context, manager: AppWidgetManager, ids: IntArray
    ) {
        // Masing-masing dibungkus sendiri: kegagalan penjadwalan tidak
        // boleh menggagalkan pemasangan widget, dan sebaliknya.
        try {
            PrayerWidgets.updateAll(context)
        } catch (t: Throwable) {
            // Widget tetap terpasang dengan layout awal.
        }
        try {
            AdhanScheduler.scheduleAll(context)
        } catch (t: Throwable) {
            // Penjadwalan berikutnya akan dicoba lagi pada pembaruan lain.
        }
    }

    override fun onEnabled(context: Context) {
        try {
            AdhanScheduler.scheduleAll(context)
        } catch (t: Throwable) {
            // Sama seperti onUpdate: jangan gagalkan penambahan widget.
        }
    }
}

/** Widget sedang: lima waktu hari ini, berikutnya disorot. */
class PrayerWidgetMedium : AppWidgetProvider() {
    override fun onUpdate(
        context: Context, manager: AppWidgetManager, ids: IntArray
    ) {
        try {
            PrayerWidgets.updateAll(context)
        } catch (t: Throwable) {
            // Widget tetap terpasang dengan layout awal.
        }
        try {
            AdhanScheduler.scheduleAll(context)
        } catch (t: Throwable) {
            // Penjadwalan berikutnya akan dicoba lagi pada pembaruan lain.
        }
    }

    override fun onEnabled(context: Context) {
        try {
            AdhanScheduler.scheduleAll(context)
        } catch (t: Throwable) {
            // Sama seperti onUpdate: jangan gagalkan penambahan widget.
        }
    }
}
