package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Uji v1.4: perbaikan masjid kosong, kebiasaan ibadah, cadangan
 * favorit, dan regresi guliran murottal (video pengguna: Ali
 * 'Imran ayat 20 diketuk, layar melompat ke atas).
 */
class V14LogicTest {

    @Test
    fun mosqueQueryCoversIndonesianNamesAnd20Km() {
        val query = MosqueLogic.overpassQuery(-6.23, 106.72, 20000)
        assertTrue(query.contains("around:20000,-6.230000,106.720000"))
        assertTrue(query.contains("masjid|musholla|mushola|musala|langgar|surau"))
        assertTrue(query.contains("\"building\"=\"religious\""))
        assertTrue(query.contains("out center tags 200"))
        // Radius tetap dibatasi agar tidak membebani layanan publik.
        assertTrue(
            MosqueLogic.overpassQuery(-6.23, 106.72, 999999)
                .contains("around:20000")
        )
        assertEquals(
            listOf(1000, 2000, 5000, 10000, 20000),
            MosqueLogic.RADIUS_CHOICES_M
        )
        assertFalse(MosqueLogic.ATTRIBUTION.contains("ODbL"))
    }

    @Test
    fun mosqueParseNameOnlyPlacesAndSkipsOtherReligions() {
        val json = """
            {"version":0.6,"elements":[
            {"type":"node","id":1,"lat":-6.2310,"lon":106.7210,
             "tags":{"name":"Masjid Jami Al-Ikhlas"}},
            {"type":"node","id":2,"lat":-6.2320,"lon":106.7220,
             "tags":{"name":"Langgar RT 05"}},
            {"type":"way","id":3,"center":{"lat":-6.2250,"lon":106.7150},
             "tags":{"building":"religious","religion":"muslim",
             "name":"Mushola Nurul Iman"}},
            {"type":"node","id":4,"lat":-6.2330,"lon":106.7230,
             "tags":{"amenity":"place_of_worship","religion":"christian",
             "name":"Gereja Bethel"}},
            {"type":"node","id":5,"lat":-6.2340,"lon":106.7240,
             "tags":{"building":"mosque"}}
            ]}
        """.trimIndent()
        val places = MosqueLogic.parseOverpass(json, -6.23, 106.72)
        assertEquals(4, places.size)
        assertTrue(places.none { it.name.contains("Gereja") })
        assertEquals(
            MosqueLogic.Kind.MUSHOLLA,
            places.first { it.name.startsWith("Langgar") }.kind
        )
        assertEquals(
            MosqueLogic.Kind.MUSHOLLA,
            places.first { it.name.startsWith("Mushola") }.kind
        )
        assertEquals(
            "Masjid",
            places.first { it.name.isBlank() }.displayName
        )
    }

    @Test
    fun mosqueErrorResponseIsNotEmptyResult() {
        assertTrue(
            MosqueLogic.responseHasError(
                """{"remark":"runtime error: Query timed out"}"""
            )
        )
        assertTrue(
            MosqueLogic.responseHasError(
                """{"remark":"Too many requests"}"""
            )
        )
        assertFalse(
            MosqueLogic.responseHasError(
                """{"elements":[]}"""
            )
        )
        assertTrue(MosqueLogic.ENDPOINTS.size >= 2)
    }

    @Test
    fun habitSummaryWeekMonthAndTarget() {
        val monday = LocalDate.of(2026, 12, 21)
        val today = LocalDate.of(2026, 12, 27) // Minggu
        assertEquals(monday, HabitLogic.weekStart(today))
        val logs = mutableMapOf<LocalDate, IntArray>()
        for (i in 0..6) {
            logs[monday.plusDays(i.toLong())] = intArrayOf(2, 1, 1, 1, 1)
        }
        val dzikir = mapOf(
            monday to 33, monday.plusDays(1) to 33,
            monday.plusDays(2) to 100
        )
        val summary = HabitLogic.summarize(
            logs, dzikir, 2, emptyMap(),
            monday, monday.plusDays(6), today
        )
        assertEquals(35, summary.donePrayers)
        assertEquals(100, summary.percent)
        assertEquals(7, summary.completeDays)
        assertEquals(7, summary.jamaahCount)
        assertEquals(3, summary.dzikirDays)
        assertEquals(166, summary.dzikirTotal)
        val lines = HabitLogic.targetLines(
            summary, HabitLogic.WeeklyTarget(5, 7, 5)
        )
        assertEquals(3, lines.size)
        assertTrue(lines[0].contains("Tercapai"))
        assertTrue(
            HabitLogic.achievements(
                7, 7, 7, summary, HabitLogic.WeeklyTarget(5, 7, 5)
            ).isNotEmpty()
        )
        assertTrue(
            HabitLogic.shareText(
                "pekan ini", summary,
                HabitLogic.WeeklyTarget(5, 7, 5), 7
            ).contains("35 dari 35")
        )
        // Rentang masa depan tidak dihitung.
        val future = HabitLogic.summarize(
            logs, dzikir, 0, emptyMap(),
            today.plusDays(1), today.plusDays(7), today
        )
        assertEquals(0, future.totalPrayers)
    }

    @Test
    fun backupKeepsMosqueFavoritesStringSet() {
        val data = BackupData(
            version = BackupLogic.VERSION,
            exportedAtMillis = 123L,
            prefs = mapOf(
                "mosque_favorites" to setOf("node/1", "way/2"),
                "habit_target_complete" to 5
            ),
            tables = emptyMap()
        )
        val decoded = BackupLogic.decode(BackupLogic.encode(data))
        assertEquals(
            setOf("node/1", "way/2"),
            decoded.prefs["mosque_favorites"]
        )
        assertEquals(5, decoded.prefs["habit_target_complete"])
    }

    /**
     * Skenario video: ayat 20 diketuk saat kartu ayat 20 terlihat
     * di layar; keputusan gulir harus "tetap" (null), bukan lompat
     * ke atas. Ayat berikutnya yang keluar pandangan digulir
     * seperlunya ke posisi ayat itu, bukan ke 0.
     */
    @Test
    fun murottalScrollStaysAtTappedAyah20() {
        // Kartu ayat 20 di y 4200..4700, layar bergulir di 3900,
        // tinggi pandang 1600: ayat terlihat, tidak perlu gulir.
        assertEquals(
            null,
            MurottalLogic.scrollTargetForCard(
                cardTop = 4200, cardBottom = 4700, scrollY = 3900,
                viewportHeight = 1600, topMargin = 270, bottomMargin = 360
            )
        )
        // Ayat 21 di bawah pandangan: target dekat ayat 21, bukan 0.
        val target = MurottalLogic.scrollTargetForCard(
            cardTop = 5600, cardBottom = 6100, scrollY = 3900,
            viewportHeight = 1600, topMargin = 270, bottomMargin = 360
        )
        assertEquals(5600 - 270, target)
        // Ayat tengah halaman terlihat: tetap.
        assertEquals(
            null,
            MurottalLogic.scrollTargetForCard(
                cardTop = 2000, cardBottom = 2400, scrollY = 1500,
                viewportHeight = 1600, topMargin = 270, bottomMargin = 360
            )
        )
        // Ayat di atas pandangan: target posisi ayat itu sendiri.
        assertEquals(
            900 - 270,
            MurottalLogic.scrollTargetForCard(
                cardTop = 900, cardBottom = 1200, scrollY = 3000,
                viewportHeight = 1600, topMargin = 270, bottomMargin = 360
            )
        )
    }
}
