package id.qiblatku.app

import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

/**
 * Logika murni fitur v0.3 (jadwal bulanan, pencarian catatan, ilustrasi
 * widget), tanpa dependensi Android agar bisa diuji unit test JVM.
 */
object V03Logic {

    /** Nama bulan Bahasa Indonesia, indeks 0 = Januari. */
    val MONTH_NAMES = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    /** Nama hari singkat, indeks 0 = Senin (mengikuti DayOfWeek.value - 1). */
    val DAY_SHORT = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    fun monthLabel(month: YearMonth): String =
        "${MONTH_NAMES[month.monthValue - 1]} ${month.year}"

    fun formatMinutes(minutes: Int): String =
        String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)

    /** Satu baris jadwal bulanan: tanggal + enam waktu Subuh sampai Isya. */
    data class MonthRow(val date: LocalDate, val times: IntArray) {
        override fun equals(other: Any?): Boolean =
            other is MonthRow && date == other.date &&
                times.contentEquals(other.times)

        override fun hashCode(): Int = 31 * date.hashCode() + times.contentHashCode()
    }

    /**
     * Bangun jadwal satu bulan memakai fungsi perhitungan yang sama
     * dengan jadwal harian ([timesForDate]), sehingga jadwal bulanan
     * selalu sama dengan jadwal harian untuk tanggal yang sama.
     */
    fun monthSchedule(
        month: YearMonth,
        timesForDate: (LocalDate) -> IntArray
    ): List<MonthRow> =
        (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            MonthRow(date, timesForDate(date))
        }

    /**
     * Teks jadwal bulanan untuk dibagikan: judul, nama tempat, metode,
     * lalu satu baris per tanggal dengan lima waktu wajib + Syuruq.
     */
    fun monthScheduleText(
        month: YearMonth,
        placeName: String,
        rows: List<MonthRow>,
        methodLabel: String = "Kemenag RI"
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Jadwal Sholat ${monthLabel(month)}")
        sb.appendLine(placeName)
        sb.appendLine("Metode $methodLabel • Qiblatku")
        sb.appendLine()
        sb.appendLine("Tgl  Subuh Syuruq Dzuhur Ashar Maghrib Isya")
        for (row in rows) {
            val t = row.times
            sb.appendLine(
                String.format(
                    Locale.US, "%2d   %s %s  %s  %s  %s   %s",
                    row.date.dayOfMonth,
                    formatMinutes(t[0]), formatMinutes(t[1]),
                    formatMinutes(t[2]), formatMinutes(t[3]),
                    formatMinutes(t[4]), formatMinutes(t[5])
                )
            )
        }
        return sb.toString().trimEnd()
    }

    /** Cari catatan berdasarkan judul/isi, tidak peka huruf besar/kecil. */
    fun searchNotes(notes: List<Note>, query: String): List<Note> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return notes
        return notes.filter {
            it.title.lowercase().contains(q) || it.body.lowercase().contains(q)
        }
    }

    /**
     * Kunci ilustrasi widget menurut periode waktu hari. Widget wajib
     * berilustrasi pagi/siang/sore/malam sama seperti kartu Beranda
     * (permintaan pengguna, dicatat di PRD.md); periode dihitung dari
     * jadwal sholat lokasi aktif lewat [ScheduleLogic.timeOfDayPeriod].
     */
    fun widgetArtKey(period: String): String = when (period) {
        "pagi", "siang", "sore", "malam" -> period
        else -> "malam"
    }
}
