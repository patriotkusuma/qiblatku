package id.qiblatku.app

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

/**
 * Logika kalender Hijriah, hari penting, dan puasa sunnah (v0.4).
 *
 * Memakai [HijrahDate] (kronologi Umm al-Qura, tersedia di Android
 * API 26+ dan JVM) agar logika murni dan teruji unit test. Tanggal
 * Hijriah hasil perhitungan dapat berbeda 1 hari dari penetapan
 * resmi pemerintah/ormas; UI wajib menyatakannya.
 */
object BelajarLogic {

    val HIJRI_MONTHS = listOf(
        "Muharram", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal",
        "Jumadilakhir", "Rajab", "Syaban", "Ramadhan", "Syawal",
        "Zulkaidah", "Zulhijah"
    )

    /** Nama bulan Masehi Bahasa Indonesia (Januari = indeks 0). */
    val GREGORIAN_MONTHS = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November",
        "Desember"
    )

    /** Nama hari Bahasa Indonesia, Senin = indeks 0. */
    val DAY_NAMES = listOf(
        "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    )

    /** Label Masehi lengkap, mis. "Minggu, 27 Desember 2026". */
    fun gregorianFullLabel(date: LocalDate): String =
        "${DAY_NAMES[date.dayOfWeek.value - 1]}, ${date.dayOfMonth} " +
            "${GREGORIAN_MONTHS[date.monthValue - 1]} ${date.year}"

    /**
     * Rentang bulan Hijriah yang tersentuh satu bulan Masehi, untuk
     * kepala kalender mode Masehi. Contoh: "Rajab-Syaban 1448 H",
     * atau "Rajab 1448 H" bila hanya satu bulan, dan menyebut kedua
     * tahun bila melintasi tahun baru Hijriah.
     */
    fun hijriRangeLabel(first: LocalDate, last: LocalDate): String {
        val a = hijriOf(first)
        val b = hijriOf(last)
        return when {
            a.month == b.month && a.year == b.year ->
                "${HIJRI_MONTHS[a.month - 1]} ${a.year} H"
            a.year == b.year ->
                "${HIJRI_MONTHS[a.month - 1]}-${HIJRI_MONTHS[b.month - 1]} " +
                    "${a.year} H"
            else ->
                "${HIJRI_MONTHS[a.month - 1]} ${a.year} H - " +
                    "${HIJRI_MONTHS[b.month - 1]} ${b.year} H"
        }
    }

    /**
     * Rentang bulan Masehi yang tersentuh satu bulan Hijriah, untuk
     * kepala kalender mode Hijriah. Contoh: "Desember 2026 -
     * Januari 2027".
     */
    fun gregorianRangeLabel(first: LocalDate, last: LocalDate): String =
        when {
            first.month == last.month && first.year == last.year ->
                "${GREGORIAN_MONTHS[first.monthValue - 1]} ${first.year}"
            first.year == last.year ->
                "${GREGORIAN_MONTHS[first.monthValue - 1]}-" +
                    "${GREGORIAN_MONTHS[last.monthValue - 1]} ${first.year}"
            else ->
                "${GREGORIAN_MONTHS[first.monthValue - 1]} ${first.year} - " +
                    "${GREGORIAN_MONTHS[last.monthValue - 1]} ${last.year}"
        }

    /** Satu sel kalender ganda: tanggal Masehi + pasangan Hijriahnya. */
    data class CalendarDay(
        val date: LocalDate,
        val hijri: HijriParts,
        val importantName: String?,
        val isAyyamulBidh: Boolean
    )

    /** Sel untuk satu tanggal Masehi beserta keterangan Islamnya. */
    fun calendarDay(date: LocalDate): CalendarDay {
        val hijri = hijriOf(date)
        return CalendarDay(
            date = date,
            hijri = hijri,
            importantName = importantDay(hijri.month, hijri.day),
            isAyyamulBidh = hijri.day in 13..15 && hijri.month != 9
        )
    }

    /**
     * Semua hari dalam satu bulan Masehi, urut tanggal 1 sampai
     * akhir bulan. Dipakai grid kalender mode Masehi (tampilan awal
     * sejak v1.0.1 agar orang awam tidak bingung).
     */
    fun gregorianMonthDays(year: Int, month: Int): List<CalendarDay> {
        val first = LocalDate.of(year, month, 1)
        return (0 until first.lengthOfMonth()).map {
            calendarDay(first.plusDays(it.toLong()))
        }
    }

    /** Semua hari dalam satu bulan Hijriah, urut tanggal 1..akhir. */
    fun hijriMonthDays(year: Int, month: Int): List<CalendarDay> =
        (1..hijriMonthLength(year, month)).map {
            calendarDay(gregorianOf(year, month, it))
        }

    data class HijriParts(val day: Int, val month: Int, val year: Int) {
        fun label(): String = "$day ${HIJRI_MONTHS[month - 1]} $year H"
    }

    fun hijriOf(date: LocalDate): HijriParts {
        val hijri = HijrahDate.from(date)
        return HijriParts(
            day = hijri.get(ChronoField.DAY_OF_MONTH),
            month = hijri.get(ChronoField.MONTH_OF_YEAR),
            year = hijri.get(ChronoField.YEAR)
        )
    }

    /** Jumlah hari dalam bulan Hijriah [month] (1-12) tahun [year]. */
    fun hijriMonthLength(year: Int, month: Int): Int =
        HijrahDate.of(year, month, 1).lengthOfMonth()

    /** Tanggal Masehi untuk tanggal Hijriah tertentu. */
    fun gregorianOf(year: Int, month: Int, day: Int): LocalDate =
        LocalDate.from(HijrahDate.of(year, month, day))

    /**
     * Hari penting Islam menurut kalender Hijriah perhitungan.
     * Mengembalikan nama hari penting untuk (bulan, tanggal) Hijriah,
     * atau null bila hari biasa. Penetapan resmi dapat berbeda.
     */
    fun importantDay(month: Int, day: Int): String? = when (month to day) {
        1 to 1 -> "Tahun Baru Hijriah"
        1 to 10 -> "Hari Asyura"
        3 to 12 -> "Maulid Nabi Muhammad"
        7 to 27 -> "Isra Mikraj"
        8 to 15 -> "Nisfu Syaban"
        9 to 1 -> "Awal Ramadhan"
        9 to 17 -> "Nuzulul Quran"
        10 to 1 -> "Idulfitri"
        12 to 9 -> "Hari Arafah"
        12 to 10 -> "Iduladha"
        12 to 11, 12 to 12, 12 to 13 -> "Hari Tasyrik"
        else -> null
    }

    /** Semua hari penting dalam satu bulan Hijriah: tanggal -> nama. */
    fun importantDaysInMonth(year: Int, month: Int): Map<Int, String> {
        val result = mutableMapOf<Int, String>()
        for (day in 1..hijriMonthLength(year, month)) {
            importantDay(month, day)?.let { result[day] = it }
        }
        return result
    }

    /**
     * Alasan puasa sunnah pada satu tanggal Masehi, atau null bila
     * bukan hari puasa sunnah yang dilacak: Senin, Kamis, dan
     * Ayyamul Bidh (13, 14, 15 Hijriah). Di bulan Ramadhan puasa
     * bersifat wajib, jadi tidak ditandai sebagai sunnah.
     */
    fun fastingReason(date: LocalDate): String? {
        val hijri = hijriOf(date)
        if (hijri.month == 9) return null
        val reasons = mutableListOf<String>()
        when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> reasons += "Puasa Senin"
            DayOfWeek.THURSDAY -> reasons += "Puasa Kamis"
            else -> Unit
        }
        if (hijri.day in 13..15) reasons += "Ayyamul Bidh"
        return if (reasons.isEmpty()) null else reasons.joinToString(" + ")
    }

    /** Hari puasa sunnah berikutnya mulai [from] (termasuk [from]). */
    fun nextFastingDay(from: LocalDate): Pair<LocalDate, String> {
        var date = from
        repeat(40) {
            fastingReason(date)?.let { return date to it }
            date = date.plusDays(1)
        }
        // Tidak akan tercapai: Senin/Kamis selalu ada dalam 7 hari
        // di luar Ramadhan, dan Ramadhan paling lama 30 hari.
        return date to "Puasa sunnah"
    }

    /** Jam pengingat puasa: malam sebelumnya pukul 19.30 setempat. */
    const val FASTING_REMINDER_HOUR = 19
    const val FASTING_REMINDER_MINUTE = 30

    /**
     * Waktu pengingat puasa berikutnya (epoch millis): pukul 19.30
     * pada malam sebelum hari puasa sunnah, yang pertama setelah
     * [nowMillis]. Mengembalikan pasangan (waktu, alasan puasa besok).
     */
    fun nextFastingReminder(
        nowMillis: Long, zone: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, String> {
        val today = LocalDate.ofInstant(
            java.time.Instant.ofEpochMilli(nowMillis), zone
        )
        var candidate = today
        repeat(45) {
            val tomorrow = candidate.plusDays(1)
            val reason = fastingReason(tomorrow)
            if (reason != null) {
                val trigger = candidate
                    .atTime(FASTING_REMINDER_HOUR, FASTING_REMINDER_MINUTE)
                    .atZone(zone).toInstant().toEpochMilli()
                if (trigger > nowMillis) return trigger to reason
            }
            candidate = candidate.plusDays(1)
        }
        return (nowMillis + 86_400_000L) to "Puasa sunnah"
    }
}
