package id.qiblatku.app.ui

import android.icu.util.IslamicCalendar
import java.util.Calendar
import java.util.Locale
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
import id.qiblatku.app.backup.*
import id.qiblatku.app.belajar.*
import id.qiblatku.app.calendar.*
import id.qiblatku.app.developer.*
import id.qiblatku.app.hafalan.*
import id.qiblatku.app.halal.*
import id.qiblatku.app.help.*
import id.qiblatku.app.home.*
import id.qiblatku.app.ibadah.*
import id.qiblatku.app.location.*
import id.qiblatku.app.mosque.*
import id.qiblatku.app.navigation.*
import id.qiblatku.app.onboarding.*
import id.qiblatku.app.prayer.*
import id.qiblatku.app.qibla.*
import id.qiblatku.app.quran.*
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Tema warna dan komponen UI bersama (tombol, kartu, baris pilihan).
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

internal fun MainActivity.dateLabel(): String {
    val days = if (Lang.english) {
        listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    } else {
        listOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    }
    val months = if (Lang.english) {
        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    } else {
        listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
    }
    val cal = Calendar.getInstance()
    val gregorian = "${days[cal.get(Calendar.DAY_OF_WEEK) - 1]}, " +
        "${cal.get(Calendar.DAY_OF_MONTH)} ${months[cal.get(Calendar.MONTH)]} " +
        "${cal.get(Calendar.YEAR)}"
    return try {
        val hijriMonths = listOf(
            "Muharram", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal",
            "Jumadilakhir", "Rajab", "Syaban", "Ramadhan", "Syawal",
            "Zulkaidah", "Zulhijah"
        ).map { Lang.tr(it) }
        val islamic = IslamicCalendar()
        val hijri = "${islamic.get(Calendar.DAY_OF_MONTH)} " +
            "${hijriMonths[islamic.get(Calendar.MONTH)]} " +
            "${islamic.get(Calendar.YEAR)} H"
        "$gregorian • $hijri"
    } catch (_: Exception) {
        gregorian
    }
}

internal fun MainActivity.formatMinutes(minutes: Int): String =
    String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)

internal fun MainActivity.formatKm(km: Double): String =
    String.format(Locale("in", "ID"), "%,.0f km", km)

internal fun MainActivity.formatDeg(deg: Double): String =
    String.format(Locale.US, "%.1f°", deg)
