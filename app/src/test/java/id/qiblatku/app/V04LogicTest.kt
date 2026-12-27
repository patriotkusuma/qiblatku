package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/** Unit test v0.4: Al-Qur'an, Belajar, kalender Hijriah, puasa sunnah. */
class V04LogicTest {

    @Test
    fun surahMetadataLengkap() {
        assertEquals(114, QuranData.SURAHS.size)
        assertEquals(6236, QuranData.SURAHS.sumOf { it.ayahCount })
        assertEquals(6236, QuranData.TOTAL_AYAHS)
        assertEquals(7, QuranData.surah(1).ayahCount)
        assertEquals(286, QuranData.surah(2).ayahCount)
        assertEquals(129, QuranData.surah(9).ayahCount)
        assertEquals(6, QuranData.surah(114).ayahCount)
        for (info in QuranData.SURAHS) {
            assertTrue(info.latinName.isNotBlank())
            assertTrue(info.arabicName.isNotBlank())
            assertTrue(info.meaning.isNotBlank())
            assertTrue(info.revelation in listOf("Makkiyah", "Madaniyah"))
        }
        assertEquals((1..114).toList(), QuranData.SURAHS.map { it.number })
    }

    @Test
    fun pencarianSurahToleran() {
        assertEquals(114, QuranData.searchSurahs("").size)
        assertEquals(2, QuranData.searchSurahs("baqarah").first().number)
        assertEquals(2, QuranData.searchSurahs("Al-Baqarah").first().number)
        assertEquals(2, QuranData.searchSurahs("sapi").first().number)
        assertEquals(36, QuranData.searchSurahs("36").first().number)
        assertEquals(1, QuranData.searchSurahs("fatihah").first().number)
        assertTrue(QuranData.searchSurahs("xyzqq").isEmpty())
    }

    @Test
    fun parseBarisTanzilVerbatim() {
        val lines = sequenceOf(
            "# komentar lisensi",
            "",
            "1|1|بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            "1|2|ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
            "baris rusak",
            "2|1|الٓمٓ",
            "2|2|ذَٰلِكَ ٱلْكِتَٰبُ | dengan pipa di teks"
        )
        val parsed = QuranData.parseAyahLines(lines)
        assertEquals(2, parsed[1]?.size)
        assertEquals(2, parsed[2]?.size)
        // Teks tidak diubah, termasuk pipa di dalam teks ayat.
        assertEquals("ذَٰلِكَ ٱلْكِتَٰبُ | dengan pipa di teks", parsed[2]?.get(1))
    }

    @Test
    fun asmaulHusnaLengkapDanPencarian() {
        assertEquals(99, BelajarData.ASMAUL_HUSNA.size)
        assertEquals((1..99).toList(), BelajarData.ASMAUL_HUSNA.map { it.number })
        for (item in BelajarData.ASMAUL_HUSNA) {
            assertTrue(item.arabic.isNotBlank())
            assertTrue(item.latin.isNotBlank())
            assertTrue(item.meaning.isNotBlank())
        }
        assertEquals(99, BelajarData.searchAsmaul("").size)
        assertTrue(BelajarData.searchAsmaul("rahman").isNotEmpty())
        assertTrue(BelajarData.searchAsmaul("xyzqq").isEmpty())
    }

    @Test
    fun haditsDanAyatHarianRotasi() {
        assertTrue(BelajarData.HADITHS.size >= 14)
        assertTrue(BelajarData.DAILY_VERSES.size >= 14)
        for (hadith in BelajarData.HADITHS) {
            assertTrue(hadith.arabic.isNotBlank())
            assertTrue(hadith.translation.isNotBlank())
            assertTrue(hadith.source.isNotBlank())
        }
        for ((surah, ayah) in BelajarData.DAILY_VERSES) {
            assertTrue(surah in 1..114)
            assertTrue(ayah in 1..QuranData.surah(surah).ayahCount)
        }
        // Rotasi deterministik dan aman untuk hari berapa pun.
        assertEquals(
            BelajarData.hadithForDay(1),
            BelajarData.hadithForDay(1 + BelajarData.HADITHS.size)
        )
        assertNotNull(BelajarData.hadithForDay(0))
        assertNotNull(BelajarData.hadithForDay(-5))
        assertEquals(
            BelajarData.verseForDay(3),
            BelajarData.verseForDay(3 + BelajarData.DAILY_VERSES.size)
        )
    }

    @Test
    fun kalenderHijriahKonsisten() {
        // 27 Desember 2026 = 18 Rajab 1448 H (Umm al-Qura).
        val parts = BelajarLogic.hijriOf(LocalDate.of(2026, 12, 27))
        assertEquals(18, parts.day)
        assertEquals(7, parts.month)
        assertEquals(1448, parts.year)
        assertEquals("18 Rajab 1448 H", parts.label())
        // Bolak-balik Masehi <-> Hijriah harus sama.
        val back = BelajarLogic.gregorianOf(parts.year, parts.month, parts.day)
        assertEquals(LocalDate.of(2026, 12, 27), back)
        // Panjang bulan Hijriah selalu 29 atau 30.
        for (month in 1..12) {
            assertTrue(BelajarLogic.hijriMonthLength(1448, month) in 29..30)
        }
    }

    @Test
    fun hariPentingHijriah() {
        assertEquals("Tahun Baru Hijriah", BelajarLogic.importantDay(1, 1))
        assertEquals("Hari Asyura", BelajarLogic.importantDay(1, 10))
        assertEquals("Isra Mikraj", BelajarLogic.importantDay(7, 27))
        assertEquals("Idulfitri", BelajarLogic.importantDay(10, 1))
        assertEquals("Iduladha", BelajarLogic.importantDay(12, 10))
        assertNull(BelajarLogic.importantDay(2, 5))
        val rajab = BelajarLogic.importantDaysInMonth(1448, 7)
        assertEquals("Isra Mikraj", rajab[27])
    }

    @Test
    fun puasaSunnahSeninKamisDanBidh() {
        // 28 Desember 2026 adalah Senin.
        val monday = LocalDate.of(2026, 12, 28)
        assertTrue(BelajarLogic.fastingReason(monday)?.contains("Senin") == true)
        // 31 Desember 2026 adalah Kamis.
        val thursday = LocalDate.of(2026, 12, 31)
        assertTrue(BelajarLogic.fastingReason(thursday)?.contains("Kamis") == true)
        // Ayyamul Bidh: 13 Rajab 1448 = 22 Desember 2026 (Selasa).
        val bidh = BelajarLogic.gregorianOf(1448, 7, 13)
        assertTrue(BelajarLogic.fastingReason(bidh)?.contains("Ayyamul Bidh") == true)
        // Di bulan Ramadhan tidak ditandai sunnah.
        val ramadhanMonday = generateSequence(
            BelajarLogic.gregorianOf(1448, 9, 1)
        ) { it.plusDays(1) }.first {
            it.dayOfWeek == java.time.DayOfWeek.MONDAY
        }
        assertNull(BelajarLogic.fastingReason(ramadhanMonday))
        // Hari berikutnya selalu ditemukan dan benar-benar hari puasa.
        val (nextDate, reason) = BelajarLogic.nextFastingDay(LocalDate.of(2026, 12, 27))
        assertEquals(monday, nextDate)
        assertTrue(reason.contains("Senin"))
    }

    @Test
    fun pengingatPuasaMalamSebelumnya() {
        val zone = ZoneId.of("Asia/Jakarta")
        // Minggu 27 Des 2026 pukul 12.00 -> pengingat malam ini 19.30
        // untuk puasa Senin 28 Des.
        val now = LocalDate.of(2026, 12, 27).atTime(12, 0)
            .atZone(zone).toInstant().toEpochMilli()
        val (trigger, reason) = BelajarLogic.nextFastingReminder(now, zone)
        val expected = LocalDate.of(2026, 12, 27).atTime(19, 30)
            .atZone(zone).toInstant().toEpochMilli()
        assertEquals(expected, trigger)
        assertTrue(reason.contains("Senin"))
        // Setelah 19.30, pengingat berikutnya untuk puasa Kamis
        // (Rabu 30 Des 19.30), bukan yang sudah lewat.
        val after = LocalDate.of(2026, 12, 27).atTime(20, 0)
            .atZone(zone).toInstant().toEpochMilli()
        val (trigger2, reason2) = BelajarLogic.nextFastingReminder(after, zone)
        assertTrue(trigger2 > after)
        assertTrue(reason2.contains("Kamis"))
    }

    @Test
    fun migrasiSkemaV3HanyaMenambahTabel() {
        // Skema naik ke v5 pada v1.0 (Ramadhan); migrasi lama
        // tetap hanya menambah tabel.
        assertEquals(5, StoreSchema.DB_VERSION)
        val fromV3 = StoreSchema.migrationSql(3, 4)
        assertTrue(fromV3.isNotEmpty())
        assertTrue(fromV3.all { it.startsWith("CREATE TABLE IF NOT EXISTS") })
        assertTrue(fromV3.any { it.contains("saved_location") })
        val fromV2 = StoreSchema.migrationSql(2, 3)
        assertTrue(fromV2.isNotEmpty())
        assertTrue(fromV2.all { it.startsWith("CREATE TABLE IF NOT EXISTS") })
        assertTrue(fromV2.none {
            it.contains("DROP", ignoreCase = true) ||
                it.contains("DELETE", ignoreCase = true)
        })
        // Dari v1 langsung ke v3: tabel v2 dan v3 sama-sama dibuat.
        val fromV1 = StoreSchema.migrationSql(1, 3)
        assertTrue(fromV1.size > fromV2.size)
        assertFalse(StoreSchema.createAllSql().any {
            it.contains("DROP", ignoreCase = true)
        })
    }
}
