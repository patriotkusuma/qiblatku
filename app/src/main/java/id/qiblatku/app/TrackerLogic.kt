package id.qiblatku.app

import java.time.LocalDate

/**
 * Logika murni tracker sholat (tanpa dependensi Android, diuji unit test JVM).
 *
 * Data diwakili peta tanggal -> IntArray(5) status per sholat wajib dengan
 * urutan posisi 0..4 = Subuh, Dzuhur, Ashar, Maghrib, Isya
 * (posisi p berkorespondensi dengan indeks jadwal Rust OBLIGATORY[p]).
 * Tanggal memakai LocalDate setempat agar pergantian hari/zona waktu
 * mengikuti kalender pengguna.
 */
object TrackerLogic {

    const val STATUS_KOSONG = 0
    const val STATUS_SUDAH = 1
    const val STATUS_BERJAMAAH = 2
    const val STATUS_QADHA = 3

    val STATUS_LABELS = listOf("Kosong", "Sudah", "Jamaah", "Qadha")

    /** Nama sholat menurut posisi tracker 0..4. */
    val POSITION_NAMES = listOf("Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya")

    /** Batas hari lampau yang masih boleh diubah. */
    const val MAX_EDIT_DAYS_AGO = 30L

    fun emptyDay(): IntArray = IntArray(5)

    /** Status satu hari; hari tanpa catatan = semua kosong. */
    fun dayStatus(logs: Map<LocalDate, IntArray>, date: LocalDate): IntArray =
        logs[date] ?: emptyDay()

    /** Jumlah sholat yang ditandai (sudah/jamaah/qadha) pada satu hari. */
    fun doneCount(statuses: IntArray): Int = statuses.count { it != STATUS_KOSONG }

    /** Hari lengkap = kelima sholat ditandai. */
    fun isComplete(statuses: IntArray): Boolean = doneCount(statuses) == 5

    /** Boleh diubah: hari ini sampai 30 hari ke belakang, bukan masa depan. */
    fun isEditable(date: LocalDate, today: LocalDate): Boolean =
        !date.isAfter(today) && !date.isBefore(today.minusDays(MAX_EDIT_DAYS_AGO))

    /**
     * Rentetan (streak) hari lengkap berurutan. Bila hari ini belum lengkap,
     * rentetan dihitung sampai kemarin agar tidak langsung putus di pagi
     * hari — bahasa menyemangati, bukan menghakimi.
     */
    fun streak(logs: Map<LocalDate, IntArray>, today: LocalDate): Int {
        var cursor = if (isComplete(dayStatus(logs, today))) today else today.minusDays(1)
        var count = 0
        while (isComplete(dayStatus(logs, cursor))) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    data class RangeStats(
        val days: Int,
        val done: Int,
        val total: Int,
        val percent: Int,
        /** Posisi sholat yang paling sering kosong, atau -1 bila tidak ada data. */
        val mostMissedPosition: Int,
        val mostMissedCount: Int
    )

    /**
     * Ringkasan rentang tanggal inklusif [from]..[to]. Hari di masa depan
     * (setelah [today]) tidak dihitung; untuk hari ini hanya sholat yang
     * sudah ditandai yang dihitung sebagai selesai, sisanya tetap masuk
     * penyebut agar persentase jujur.
     */
    fun rangeStats(
        logs: Map<LocalDate, IntArray>,
        from: LocalDate,
        to: LocalDate,
        today: LocalDate
    ): RangeStats {
        val end = if (to.isAfter(today)) today else to
        if (end.isBefore(from)) return RangeStats(0, 0, 0, 0, -1, 0)
        var days = 0
        var done = 0
        val missed = IntArray(5)
        var cursor = from
        while (!cursor.isAfter(end)) {
            val statuses = dayStatus(logs, cursor)
            days++
            done += doneCount(statuses)
            for (pos in 0..4) {
                if (statuses[pos] == STATUS_KOSONG) missed[pos]++
            }
            cursor = cursor.plusDays(1)
        }
        val total = days * 5
        val percent = if (total == 0) 0 else (done * 100 + total / 2) / total
        var mostMissed = -1
        var mostMissedCount = 0
        for (pos in 0..4) {
            if (missed[pos] > mostMissedCount) {
                mostMissedCount = missed[pos]
                mostMissed = pos
            }
        }
        return RangeStats(days, done, total, percent, mostMissed, mostMissedCount)
    }

    /** Ringkasan 7 hari terakhir termasuk hari ini. */
    fun weeklyStats(logs: Map<LocalDate, IntArray>, today: LocalDate): RangeStats =
        rangeStats(logs, today.minusDays(6), today, today)

    /** Ringkasan bulan berjalan (tanggal 1 sampai hari ini). */
    fun monthlyStats(logs: Map<LocalDate, IntArray>, today: LocalDate): RangeStats =
        rangeStats(logs, today.withDayOfMonth(1), today, today)

    /**
     * Penyesuaian catatan utang qadha saat status berubah:
     * menandai "Qadha" mengurangi utang satu (tidak di bawah nol),
     * membatalkan tanda "Qadha" mengembalikannya satu.
     * Mengembalikan jumlah utang baru.
     */
    fun adjustedQadhaDebt(currentDebt: Int, oldStatus: Int, newStatus: Int): Int = when {
        oldStatus != STATUS_QADHA && newStatus == STATUS_QADHA ->
            (currentDebt - 1).coerceAtLeast(0)
        oldStatus == STATUS_QADHA && newStatus != STATUS_QADHA ->
            currentDebt + 1
        else -> currentDebt
    }

    /** Pesan penyemangat berdasarkan capaian hari ini (tidak menghakimi). */
    fun encouragement(doneToday: Int, streakDays: Int): String = when {
        doneToday >= 5 -> "Masya Allah, lima waktu hari ini lengkap. Semoga istiqamah."
        streakDays >= 7 -> "Rentetan $streakDays hari lengkap. Pelan-pelan, tetap dijaga."
        doneToday >= 3 -> "Sudah $doneToday dari 5 hari ini. Sedikit lagi, semangat."
        doneToday >= 1 -> "Awal yang baik. Satu langkah kecil tetap berarti."
        else -> "Belum ada tanda hari ini. Mulai dari sholat berikutnya, ya."
    }
}
