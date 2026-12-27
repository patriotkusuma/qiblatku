package id.qiblatku.app

import java.util.Calendar

/**
 * Logika murni penjadwalan alarm adzan (tanpa dependensi Android,
 * sehingga bisa diuji dengan unit test JVM).
 */
object ScheduleLogic {

    /** Indeks sholat wajib dalam array jadwal Rust [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya]. */
    val OBLIGATORY = listOf(0, 2, 3, 4, 5)

    val PRAYER_NAMES = listOf("Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya")

    /**
     * Waktu kemunculan berikutnya (epoch millis) untuk satu sholat.
     *
     * @param nowMillis waktu sekarang
     * @param todayMinutes menit sejak tengah malam hari ini
     * @param tomorrowMinutes menit sejak tengah malam besok
     * @return epoch millis kejadian berikutnya, selalu > nowMillis
     */
    fun nextOccurrenceMillis(nowMillis: Long, todayMinutes: Int, tomorrowMinutes: Int): Long {
        val today = atMinutes(nowMillis, 0, todayMinutes)
        return if (today > nowMillis) today else atMinutes(nowMillis, 1, tomorrowMinutes)
    }

    private fun atMinutes(nowMillis: Long, dayOffset: Int, minutes: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMillis
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        cal.set(Calendar.HOUR_OF_DAY, minutes / 60)
        cal.set(Calendar.MINUTE, minutes % 60)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * Semua alarm berikutnya: pasangan (indeks sholat, epoch millis)
     * untuk sholat yang diaktifkan saja.
     */
    /**
     * Periode ilustrasi kartu beranda berdasarkan waktu sholat hari ini:
     * "pagi" Subuh-Dzuhur, "siang" Dzuhur-Ashar, "sore" Ashar-Maghrib,
     * "malam" Maghrib-Subuh (termasuk sebelum Subuh dini hari).
     */
    fun timeOfDayPeriod(
        nowMinutes: Int, subuh: Int, dzuhur: Int, ashar: Int, maghrib: Int
    ): String = when {
        nowMinutes < subuh -> "malam"
        nowMinutes < dzuhur -> "pagi"
        nowMinutes < ashar -> "siang"
        nowMinutes < maghrib -> "sore"
        else -> "malam"
    }

    fun upcomingAlarms(
        nowMillis: Long,
        todayTimes: IntArray,
        tomorrowTimes: IntArray,
        enabled: Set<Int>
    ): List<Pair<Int, Long>> =
        OBLIGATORY.filter { it in enabled }.map { idx ->
            idx to nextOccurrenceMillis(nowMillis, todayTimes[idx], tomorrowTimes[idx])
        }

    // =====================================================================
    // Pengingat sebelum adzan & iqamah (v0.2)
    // =====================================================================

    /** Pilihan menit pengingat sebelum adzan; 0 = mati. */
    val REMINDER_CHOICES = listOf(0, 5, 10, 15, 30)

    /** Pilihan jeda iqamah (menit setelah adzan); 0 = mati. */
    val IQAMAH_CHOICES = listOf(0, 5, 10, 15, 20, 25, 30)

    /** Jeda iqamah awal per sholat: Subuh 20, Dzuhur 10, Ashar 10, Maghrib 5, Isya 10. */
    fun defaultIqamahGap(prayerIndex: Int): Int = when (prayerIndex) {
        0 -> 20
        4 -> 5
        else -> 10
    }

    /**
     * Kemunculan berikutnya dari peristiwa yang bergeser [offsetMinutes]
     * dari waktu sholat (negatif = sebelum adzan, positif = iqamah).
     * Selalu > nowMillis: bila peristiwa hari ini sudah lewat, dipakai
     * jadwal besok (termasuk bila adzannya belum lewat tetapi pengingatnya
     * sudah, atau adzan sudah lewat tetapi iqamahnya belum).
     */
    fun nextOffsetOccurrenceMillis(
        nowMillis: Long,
        todayMinutes: Int,
        tomorrowMinutes: Int,
        offsetMinutes: Int
    ): Long {
        val today = atMinutes(nowMillis, 0, todayMinutes) + offsetMinutes * 60_000L
        return if (today > nowMillis) today
        else atMinutes(nowMillis, 1, tomorrowMinutes) + offsetMinutes * 60_000L
    }

    /**
     * Semua alarm pengingat berikutnya: (indeks sholat, epoch millis)
     * untuk sholat yang pengingatnya tidak mati (menit > 0).
     */
    fun upcomingReminders(
        nowMillis: Long,
        todayTimes: IntArray,
        tomorrowTimes: IntArray,
        reminderMinutes: Map<Int, Int>
    ): List<Pair<Int, Long>> =
        OBLIGATORY.mapNotNull { idx ->
            val minutes = reminderMinutes[idx] ?: 0
            if (minutes <= 0) null
            else idx to nextOffsetOccurrenceMillis(
                nowMillis, todayTimes[idx], tomorrowTimes[idx], -minutes
            )
        }

    /**
     * Semua alarm iqamah berikutnya: (indeks sholat, epoch millis iqamah)
     * untuk sholat yang jeda iqamahnya tidak mati (menit > 0).
     */
    fun upcomingIqamah(
        nowMillis: Long,
        todayTimes: IntArray,
        tomorrowTimes: IntArray,
        iqamahGaps: Map<Int, Int>
    ): List<Pair<Int, Long>> =
        OBLIGATORY.mapNotNull { idx ->
            val gap = iqamahGaps[idx] ?: 0
            if (gap <= 0) null
            else idx to nextOffsetOccurrenceMillis(
                nowMillis, todayTimes[idx], tomorrowTimes[idx], gap
            )
        }

    /**
     * Iqamah yang sedang berjalan sekarang, bila ada: adzan sudah lewat
     * tetapi iqamah belum tiba. Mengembalikan (indeks sholat, epoch millis
     * iqamah) atau null. Dipakai hitung mundur iqamah di Beranda.
     */
    fun currentIqamah(
        nowMillis: Long,
        todayTimes: IntArray,
        iqamahGaps: Map<Int, Int>
    ): Pair<Int, Long>? {
        for (idx in OBLIGATORY) {
            val gap = iqamahGaps[idx] ?: 0
            if (gap <= 0) continue
            val adhanAt = atMinutes(nowMillis, 0, todayTimes[idx])
            val iqamahAt = adhanAt + gap * 60_000L
            if (nowMillis in adhanAt until iqamahAt) return idx to iqamahAt
        }
        return null
    }

    /** Sholat wajib berikutnya: indeks, epoch millis, dan apakah besok. */
    data class NextPrayerInfo(val index: Int, val triggerMillis: Long, val isTomorrow: Boolean)

    fun nextPrayerInfo(
        nowMillis: Long,
        todayTimes: IntArray,
        tomorrowTimes: IntArray
    ): NextPrayerInfo {
        for (idx in OBLIGATORY) {
            val at = atMinutes(nowMillis, 0, todayTimes[idx])
            if (at > nowMillis) return NextPrayerInfo(idx, at, isTomorrow = false)
        }
        return NextPrayerInfo(
            0, atMinutes(nowMillis, 1, tomorrowTimes[0]), isTomorrow = true
        )
    }

    /** Teks hitung mundur ringkas untuk widget: "2 j 05 mnt", "45 mnt", "<1 mnt". */
    fun countdownLabel(nowMillis: Long, targetMillis: Long): String {
        val diffMinutes = ((targetMillis - nowMillis) / 60_000L).coerceAtLeast(0)
        return when {
            diffMinutes <= 0L -> "sekarang"
            diffMinutes < 60 -> "$diffMinutes mnt lagi"
            else -> "${diffMinutes / 60} j ${"%02d".format(diffMinutes % 60)} mnt lagi"
        }
    }
}
