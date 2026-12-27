package id.qiblatku.app

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * Kebiasaan ibadah v1.4: target mingguan pilihan pengguna,
 * ringkasan yang menyemangati, dan pencapaian sederhana.
 * Semua dihitung di HP dari data tracker/dzikir/Ramadhan yang
 * sudah ada; tanpa akun dan tanpa mengirim apa pun.
 */
object HabitLogic {

    /** Target satu pekan (Senin-Minggu), 0 berarti tidak dipakai. */
    data class WeeklyTarget(
        val completeDays: Int = 5,
        val jamaahCount: Int = 7,
        val dzikirDays: Int = 5
    ) {
        val enabled: Boolean
            get() = completeDays > 0 || jamaahCount > 0 || dzikirDays > 0
    }

    data class Summary(
        val from: LocalDate,
        val to: LocalDate,
        val donePrayers: Int,
        val totalPrayers: Int,
        val completeDays: Int,
        val jamaahCount: Int,
        val dzikirDays: Int,
        val dzikirTotal: Int,
        val notesCount: Int,
        val fastDays: Int,
        val tarawihDays: Int
    ) {
        val percent: Int
            get() = if (totalPrayers == 0) 0
            else (donePrayers * 100 + totalPrayers / 2) / totalPrayers
    }

    fun weekStart(today: LocalDate): LocalDate =
        today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun summarize(
        logs: Map<LocalDate, IntArray>,
        dzikirTotals: Map<LocalDate, Int>,
        notesCount: Int,
        ramadan: Map<LocalDate, RamadanDay>,
        from: LocalDate,
        to: LocalDate,
        today: LocalDate
    ): Summary {
        val end = if (to.isAfter(today)) today else to
        if (end.isBefore(from)) {
            return Summary(from, end, 0, 0, 0, 0, 0, 0, notesCount, 0, 0)
        }
        var done = 0
        var complete = 0
        var jamaah = 0
        var dzikirDays = 0
        var dzikirTotal = 0
        var fast = 0
        var tarawih = 0
        var days = 0
        var cursor = from
        while (!cursor.isAfter(end)) {
            val statuses = TrackerLogic.dayStatus(logs, cursor)
            done += TrackerLogic.doneCount(statuses)
            if (TrackerLogic.isComplete(statuses)) complete++
            jamaah += statuses.count { it == TrackerLogic.STATUS_BERJAMAAH }
            val dz = dzikirTotals[cursor] ?: 0
            if (dz > 0) dzikirDays++
            dzikirTotal += dz
            val ram = ramadan[cursor]
            if (ram != null) {
                if (ram.fastStatus == RamadanLogic.FAST_PUASA) fast++
                if (ram.tarawihStatus == RamadanLogic.TARAWIH_SUDAH) tarawih++
            }
            days++
            cursor = cursor.plusDays(1)
        }
        return Summary(
            from, end, done, days * 5, complete, jamaah,
            dzikirDays, dzikirTotal, notesCount, fast, tarawih
        )
    }

    /** Baris capaian terhadap target, bahasa menyemangati. */
    fun targetLines(summary: Summary, target: WeeklyTarget): List<String> {
        if (!target.enabled) return emptyList()
        val lines = mutableListOf<String>()
        if (target.completeDays > 0) {
            lines += if (summary.completeDays >= target.completeDays) {
                "Hari lengkap: ${summary.completeDays} dari target " +
                    "${target.completeDays}. Tercapai, masya Allah."
            } else {
                "Hari lengkap: ${summary.completeDays} dari target " +
                    "${target.completeDays}. Pelan-pelan, masih ada waktu."
            }
        }
        if (target.jamaahCount > 0) {
            lines += if (summary.jamaahCount >= target.jamaahCount) {
                "Berjamaah: ${summary.jamaahCount} dari target " +
                    "${target.jamaahCount}. Tercapai."
            } else {
                "Berjamaah: ${summary.jamaahCount} dari target " +
                    "${target.jamaahCount}."
            }
        }
        if (target.dzikirDays > 0) {
            lines += if (summary.dzikirDays >= target.dzikirDays) {
                "Hari berdzikir: ${summary.dzikirDays} dari target " +
                    "${target.dzikirDays}. Tercapai."
            } else {
                "Hari berdzikir: ${summary.dzikirDays} dari target " +
                    "${target.dzikirDays}."
            }
        }
        return lines
    }

    /** Pencapaian sederhana; kosong bila belum ada yang tercapai. */
    fun achievements(
        streakDays: Int,
        totalCompleteDays: Int,
        totalJamaah: Int,
        week: Summary,
        target: WeeklyTarget
    ): List<String> {
        val list = mutableListOf<String>()
        if (streakDays >= 30) list += "Rentetan 30 hari lengkap"
        else if (streakDays >= 7) list += "Rentetan 7 hari lengkap"
        else if (streakDays >= 3) list += "Rentetan 3 hari lengkap"
        if (totalCompleteDays >= 100) list += "100 hari lima waktu lengkap"
        else if (totalCompleteDays >= 30) list += "30 hari lima waktu lengkap"
        else if (totalCompleteDays >= 7) list += "7 hari lima waktu lengkap"
        if (totalJamaah >= 100) list += "100 kali sholat berjamaah tercatat"
        else if (totalJamaah >= 25) list += "25 kali sholat berjamaah tercatat"
        if (target.enabled && target.completeDays > 0 &&
            week.completeDays >= target.completeDays
        ) {
            list += "Target hari lengkap pekan ini tercapai"
        }
        return list
    }

    /** Teks ringkasan untuk dibagikan atas tindakan pengguna. */
    fun shareText(
        title: String,
        summary: Summary,
        target: WeeklyTarget,
        streakDays: Int
    ): String = buildString {
        appendLine("Ringkasan ibadah Qiblatku — $title")
        appendLine(
            "Sholat tercatat: ${summary.donePrayers} dari " +
                "${summary.totalPrayers} (${summary.percent}%)"
        )
        appendLine("Hari lima waktu lengkap: ${summary.completeDays}")
        appendLine("Berjamaah: ${summary.jamaahCount} kali")
        appendLine(
            "Dzikir: ${summary.dzikirTotal} hitungan dalam " +
                "${summary.dzikirDays} hari"
        )
        if (summary.fastDays > 0 || summary.tarawihDays > 0) {
            appendLine(
                "Puasa: ${summary.fastDays} hari • " +
                    "Tarawih: ${summary.tarawihDays} malam"
            )
        }
        if (streakDays > 0) appendLine("Rentetan hari lengkap: $streakDays hari")
        for (line in targetLines(summary, target)) appendLine(line)
        append("Semoga istiqamah, pelan-pelan tetap dijaga.")
    }.trim()
}
