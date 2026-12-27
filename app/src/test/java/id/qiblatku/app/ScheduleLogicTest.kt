package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/** Unit test logika penjadwalan alarm adzan berikutnya. */
class ScheduleLogicTest {

    private fun millisAt(dayOffset: Int, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    @Test
    fun prayerLaterTodaySchedulesToday() {
        val now = millisAt(0, 10, 0)
        val next = ScheduleLogic.nextOccurrenceMillis(now, 11 * 60 + 57, 11 * 60 + 57)
        assertEquals(millisAt(0, 11, 57), next)
    }

    @Test
    fun prayerAlreadyPassedSchedulesTomorrow() {
        val now = millisAt(0, 20, 0)
        // Subuh hari ini 04:16 sudah lewat -> besok 04:15.
        val next = ScheduleLogic.nextOccurrenceMillis(now, 4 * 60 + 16, 4 * 60 + 15)
        assertEquals(millisAt(1, 4, 15), next)
    }

    @Test
    fun exactlyAtPrayerTimeSchedulesTomorrow() {
        val now = millisAt(0, 18, 12)
        val next = ScheduleLogic.nextOccurrenceMillis(now, 18 * 60 + 12, 18 * 60 + 12)
        assertEquals(millisAt(1, 18, 12), next)
    }

    @Test
    fun timeOfDayPeriodBoundaries() {
        // Subuh 04:16, Dzuhur 11:57, Ashar 15:23, Maghrib 18:12.
        val subuh = 4 * 60 + 16; val dzuhur = 11 * 60 + 57
        val ashar = 15 * 60 + 23; val maghrib = 18 * 60 + 12
        fun period(h: Int, m: Int) =
            ScheduleLogic.timeOfDayPeriod(h * 60 + m, subuh, dzuhur, ashar, maghrib)
        assertEquals("malam", period(0, 30))
        assertEquals("malam", period(4, 15))   // sebelum Subuh
        assertEquals("pagi", period(4, 16))    // tepat Subuh
        assertEquals("pagi", period(11, 56))
        assertEquals("siang", period(11, 57))  // tepat Dzuhur
        assertEquals("siang", period(15, 22))
        assertEquals("sore", period(15, 23))   // tepat Ashar
        assertEquals("sore", period(18, 11))
        assertEquals("malam", period(18, 12))  // tepat Maghrib
        assertEquals("malam", period(23, 59))
    }

    @Test
    fun upcomingAlarmsOnlyEnabledAndAlwaysFuture() {
        val now = millisAt(0, 13, 0)
        val today = intArrayOf(256, 337, 716, 923, 1090, 1167)
        val tomorrow = intArrayOf(256, 337, 716, 923, 1090, 1167)
        val alarms = ScheduleLogic.upcomingAlarms(
            now, today, tomorrow, enabled = setOf(0, 3, 4, 5) // Dzuhur dimatikan
        )
        assertEquals(listOf(0, 3, 4, 5), alarms.map { it.first })
        assertTrue(alarms.all { it.second > now })
        // Ashar hari ini, Subuh besok.
        assertEquals(millisAt(0, 15, 23), alarms.first { it.first == 3 }.second)
        assertEquals(millisAt(1, 4, 16), alarms.first { it.first == 0 }.second)
    }
}
