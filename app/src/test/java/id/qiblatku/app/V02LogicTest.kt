package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Calendar

/** Unit test v0.2: pengingat/iqamah, widget, dan tracker sholat. */
class V02LogicTest {

    private fun millisAt(dayOffset: Int, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    // Jadwal contoh: Subuh 04:16, Syuruq 05:37, Dzuhur 11:57, Ashar 15:23,
    // Maghrib 18:12, Isya 19:27.
    private val today = intArrayOf(256, 337, 717, 923, 1092, 1167)
    private val tomorrow = intArrayOf(255, 336, 717, 924, 1092, 1168)

    // ---- Pengingat sebelum adzan ----

    @Test
    fun reminderFiresBeforeAdhanToday() {
        val now = millisAt(0, 11, 0)
        val reminders = ScheduleLogic.upcomingReminders(
            now, today, tomorrow, mapOf(2 to 10)
        )
        assertEquals(listOf(2), reminders.map { it.first })
        assertEquals(millisAt(0, 11, 47), reminders[0].second)
    }

    @Test
    fun reminderAlreadyPassedMovesToTomorrowEvenBeforeAdhan() {
        // 11:50 — pengingat Dzuhur (11:47) sudah lewat, adzan belum.
        val now = millisAt(0, 11, 50)
        val reminders = ScheduleLogic.upcomingReminders(
            now, today, tomorrow, mapOf(2 to 10)
        )
        assertEquals(millisAt(1, 11, 47), reminders[0].second)
    }

    @Test
    fun reminderOffPrayerIsSkippedAndOthersUnaffected() {
        val now = millisAt(0, 3, 0)
        val reminders = ScheduleLogic.upcomingReminders(
            now, today, tomorrow,
            mapOf(0 to 0, 2 to 15, 3 to 5, 4 to 30, 5 to 0)
        )
        assertEquals(listOf(2, 3, 4), reminders.map { it.first })
        assertTrue(reminders.all { it.second > now })
        assertEquals(millisAt(0, 17, 42), reminders.first { it.first == 4 }.second)
    }

    // ---- Iqamah ----

    @Test
    fun iqamahScheduledAfterAdhan() {
        val now = millisAt(0, 17, 0)
        val iqamah = ScheduleLogic.upcomingIqamah(
            now, today, tomorrow, mapOf(4 to 5)
        )
        assertEquals(millisAt(0, 18, 17), iqamah[0].second)
    }

    @Test
    fun iqamahStillTodayAfterAdhanPassed() {
        // 18:14 — adzan Maghrib lewat, iqamah 18:17 belum.
        val now = millisAt(0, 18, 14)
        val iqamah = ScheduleLogic.upcomingIqamah(
            now, today, tomorrow, mapOf(4 to 5)
        )
        assertEquals(millisAt(0, 18, 17), iqamah[0].second)
    }

    @Test
    fun iqamahPassedMovesToTomorrow() {
        val now = millisAt(0, 18, 20)
        val iqamah = ScheduleLogic.upcomingIqamah(
            now, today, tomorrow, mapOf(4 to 5)
        )
        assertEquals(millisAt(1, 18, 17), iqamah[0].second)
    }

    @Test
    fun currentIqamahOnlyDuringGap() {
        val gaps = mapOf(0 to 20, 2 to 10, 3 to 10, 4 to 5, 5 to 10)
        // Tepat adzan Maghrib: iqamah mulai berjalan.
        assertEquals(
            4 to millisAt(0, 18, 17),
            ScheduleLogic.currentIqamah(millisAt(0, 18, 12), today, gaps)
        )
        // Di tengah jeda.
        assertEquals(
            4, ScheduleLogic.currentIqamah(millisAt(0, 18, 15), today, gaps)?.first
        )
        // Tepat iqamah: selesai.
        assertNull(ScheduleLogic.currentIqamah(millisAt(0, 18, 17), today, gaps))
        // Sebelum adzan: belum.
        assertNull(ScheduleLogic.currentIqamah(millisAt(0, 18, 0), today, gaps))
        // Iqamah dimatikan: tidak pernah berjalan.
        assertNull(
            ScheduleLogic.currentIqamah(millisAt(0, 18, 15), today, mapOf(4 to 0))
        )
    }

    @Test
    fun defaultIqamahGapsMatchPrd() {
        assertEquals(20, ScheduleLogic.defaultIqamahGap(0))
        assertEquals(10, ScheduleLogic.defaultIqamahGap(2))
        assertEquals(10, ScheduleLogic.defaultIqamahGap(3))
        assertEquals(5, ScheduleLogic.defaultIqamahGap(4))
        assertEquals(10, ScheduleLogic.defaultIqamahGap(5))
    }

    // ---- Sholat berikutnya (widget) & hitung mundur ----

    @Test
    fun nextPrayerInfoRollsToTomorrowSubuh() {
        val evening = ScheduleLogic.nextPrayerInfo(millisAt(0, 20, 0), today, tomorrow)
        assertEquals(0, evening.index)
        assertTrue(evening.isTomorrow)
        assertEquals(millisAt(1, 4, 15), evening.triggerMillis)

        val morning = ScheduleLogic.nextPrayerInfo(millisAt(0, 10, 0), today, tomorrow)
        assertEquals(2, morning.index)
        assertFalse(morning.isTomorrow)
        assertEquals(millisAt(0, 11, 57), morning.triggerMillis)
    }

    @Test
    fun countdownLabelFormats() {
        val now = millisAt(0, 10, 0)
        assertEquals("45 mnt lagi", ScheduleLogic.countdownLabel(now, millisAt(0, 10, 45)))
        assertEquals("1 j 57 mnt lagi", ScheduleLogic.countdownLabel(now, millisAt(0, 11, 57)))
        assertEquals("sekarang", ScheduleLogic.countdownLabel(now, now))
    }

    // ---- Tracker ----

    private fun day(vararg statuses: Int): IntArray = intArrayOf(*statuses)

    @Test
    fun streakCountsCompleteDaysAndSurvivesIncompleteToday() {
        val today = LocalDate.of(2026, 12, 27)
        val logs = mapOf(
            today to day(1, 1, 0, 0, 0),                 // hari ini belum lengkap
            today.minusDays(1) to day(1, 2, 1, 1, 1),
            today.minusDays(2) to day(1, 1, 1, 1, 3),
            today.minusDays(3) to day(1, 1, 1, 0, 1),    // putus di sini
            today.minusDays(4) to day(1, 1, 1, 1, 1)
        )
        assertEquals(2, TrackerLogic.streak(logs, today))
        // Hari ini dilengkapi -> rentetan bertambah.
        val completed = logs + (today to day(2, 2, 1, 1, 1))
        assertEquals(3, TrackerLogic.streak(completed, today))
        // Tanpa data sama sekali -> 0.
        assertEquals(0, TrackerLogic.streak(emptyMap(), today))
    }

    @Test
    fun streakCrossesMonthAndYearBoundary() {
        val today = LocalDate.of(2027, 1, 1)
        val logs = mapOf(
            today to day(1, 1, 1, 1, 1),
            LocalDate.of(2026, 12, 31) to day(1, 1, 1, 1, 1),
            LocalDate.of(2026, 12, 30) to day(1, 1, 1, 1, 1)
        )
        assertEquals(3, TrackerLogic.streak(logs, today))
    }

    @Test
    fun weeklyAndMonthlyStats() {
        val today = LocalDate.of(2026, 12, 27)
        val logs = mapOf(
            today to day(1, 1, 1, 0, 0),                       // 3
            today.minusDays(1) to day(1, 1, 1, 1, 1),          // 5
            today.minusDays(6) to day(0, 1, 1, 1, 1)           // 4, batas minggu
        )
        val week = TrackerLogic.weeklyStats(logs, today)
        assertEquals(7, week.days)
        assertEquals(12, week.done)
        assertEquals(35, week.total)
        assertEquals(34, week.percent)
        // Subuh kosong 5 hari (27, 25, 24, 23, 22 Des... dihitung dari data),
        // terbanyak di antara kelimanya.
        assertEquals(0, week.mostMissedPosition)

        val month = TrackerLogic.monthlyStats(logs, today)
        assertEquals(27, month.days)
        assertEquals(12, month.done)
    }

    @Test
    fun editableWindowIsTodayThroughThirtyDaysAgo() {
        val today = LocalDate.of(2026, 12, 27)
        assertTrue(TrackerLogic.isEditable(today, today))
        assertTrue(TrackerLogic.isEditable(today.minusDays(30), today))
        assertFalse(TrackerLogic.isEditable(today.minusDays(31), today))
        assertFalse(TrackerLogic.isEditable(today.plusDays(1), today))
    }

    @Test
    fun qadhaDebtAdjustsOnMarkAndUnmark() {
        // Menandai qadha mengurangi utang, tidak di bawah nol.
        assertEquals(2, TrackerLogic.adjustedQadhaDebt(3, 0, TrackerLogic.STATUS_QADHA))
        assertEquals(0, TrackerLogic.adjustedQadhaDebt(0, 1, TrackerLogic.STATUS_QADHA))
        // Membatalkan tanda qadha mengembalikan utang.
        assertEquals(3, TrackerLogic.adjustedQadhaDebt(2, TrackerLogic.STATUS_QADHA, 0))
        // Perubahan lain tidak mengubah utang.
        assertEquals(2, TrackerLogic.adjustedQadhaDebt(2, 0, TrackerLogic.STATUS_SUDAH))
        assertEquals(
            2,
            TrackerLogic.adjustedQadhaDebt(2, TrackerLogic.STATUS_QADHA, TrackerLogic.STATUS_QADHA)
        )
    }
}
