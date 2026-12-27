package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Unit test v1.0.1: koreksi pengguna dari pemakaian nyata.
 * 1) Basmalah tidak masuk hitungan ayat.
 * 2) Teks Al-Qur'an bertanda waqaf.
 * 3) Kalender ganda Masehi & Hijriah.
 */
class V101LogicTest {

    // Contoh teks persis berkas Tanzil Uthmani bertanda waqaf.
    private val basmalah = QuranData.BASMALAH

    @Test
    fun alFatihahBasmalahAdalahAyat1() {
        assertEquals(7, QuranData.surah(1).ayahCount)
        assertFalse(QuranData.hasBasmalahHeader(1))
        // Ayat 1 Al-Fatihah adalah basmalah dan tetap ditampilkan
        // sebagai ayat bernomor, tidak dilepas.
        assertEquals(
            basmalah,
            QuranData.displayAyahText(1, 1, basmalah)
        )
    }

    @Test
    fun alBaqarahAyat1BukanBasmalah() {
        assertEquals(286, QuranData.surah(2).ayahCount)
        assertTrue(QuranData.hasBasmalahHeader(2))
        // Di berkas Tanzil ayat 1 Al-Baqarah diawali basmalah;
        // tampilan ayat 1 harus bersih: Alif Lam Mim saja.
        val raw = basmalah + " " + "الٓمٓ"
        assertEquals("الٓمٓ", QuranData.displayAyahText(2, 1, raw))
        // Ayat lain tidak disentuh.
        val ayah2 = "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ"
        assertEquals(ayah2, QuranData.displayAyahText(2, 2, ayah2))
    }

    @Test
    fun atTaubahTanpaBasmalah() {
        assertEquals(129, QuranData.surah(9).ayahCount)
        assertFalse(QuranData.hasBasmalahHeader(9))
        val raw = "بَرَآءَةٌ مِّنَ ٱللَّهِ وَرَسُولِهِۦٓ"
        assertEquals(raw, QuranData.displayAyahText(9, 1, raw))
    }

    @Test
    fun anNamlAyat30BasmalahUtuh() {
        // Basmalah di tengah ayat 30 An-Naml adalah bagian ayat.
        val raw = "إِنَّهُۥ مِن سُلَيْمَٰنَ وَإِنَّهُۥ " + basmalah
        assertEquals(raw, QuranData.displayAyahText(27, 30, raw))
        assertTrue(raw.contains(basmalah))
    }

    @Test
    fun semuaSurahKepalaBasmalahKecualiFatihahDanTaubah() {
        for (surah in 1..114) {
            assertEquals(
                surah != 1 && surah != 9,
                QuranData.hasBasmalahHeader(surah)
            )
        }
        assertEquals(6236, QuranData.SURAHS.sumOf { it.ayahCount })
        assertEquals(6236, QuranData.TOTAL_AYAHS)
    }

    @Test
    fun teksBertandaWaqaf() {
        // Al-Baqarah ayat 2 varian Tanzil bertanda waqaf memuat
        // tanda berhenti ۛ (U+06DB); varian lama tidak memuatnya.
        val withMarks =
            "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ"
        assertTrue(QuranData.hasWaqafMarks(withMarks))
        assertFalse(
            QuranData.hasWaqafMarks(
                "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ فِيهِ هُدًى لِّلْمُتَّقِينَ"
            )
        )
    }

    @Test
    fun kalenderMasehiSebulanPenuhDenganPasanganHijriah() {
        val days = BelajarLogic.gregorianMonthDays(2026, 12)
        assertEquals(31, days.size)
        assertEquals(LocalDate.of(2026, 12, 1), days.first().date)
        assertEquals(LocalDate.of(2026, 12, 31), days.last().date)
        // Setiap sel punya pasangan Hijriah yang konsisten bolak-balik.
        for (day in days) {
            assertEquals(
                day.date,
                BelajarLogic.gregorianOf(
                    day.hijri.year, day.hijri.month, day.hijri.day
                )
            )
        }
        // Februari tahun kabisat 2028: 29 hari.
        assertEquals(29, BelajarLogic.gregorianMonthDays(2028, 2).size)
        assertEquals(28, BelajarLogic.gregorianMonthDays(2027, 2).size)
    }

    @Test
    fun labelKalenderBahasaAwam() {
        assertEquals(
            "Minggu, 27 Desember 2026",
            BelajarLogic.gregorianFullLabel(LocalDate.of(2026, 12, 27))
        )
        val range = BelajarLogic.hijriRangeLabel(
            LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)
        )
        assertTrue(range.endsWith(" H"))
        assertTrue(range.contains("Rajab"))
        val gregorianRange = BelajarLogic.gregorianRangeLabel(
            LocalDate.of(2026, 12, 20), LocalDate.of(2027, 1, 18)
        )
        assertEquals("Desember 2026 - Januari 2027", gregorianRange)
    }

    @Test
    fun kalenderHijriahTetapKonsistenDanDitandai() {
        val days = BelajarLogic.hijriMonthDays(1448, 9)
        assertTrue(days.size in 29..30)
        assertEquals(1, days.first().hijri.day)
        assertEquals("Awal Ramadhan", days.first().importantName)
        // Ayyamul Bidh tidak ditandai di Ramadhan.
        assertTrue(days.none { it.isAyyamulBidh })
        val rajab = BelajarLogic.hijriMonthDays(1448, 7)
        assertEquals(
            listOf(13, 14, 15),
            rajab.filter { it.isAyyamulBidh }.map { it.hijri.day }
        )
        assertTrue(
            rajab.any {
                it.hijri.day == 27 &&
                    it.importantName == "Isra Mikraj"
            }
        )
    }
}
