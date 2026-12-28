package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji v2.1: penanda warna tajwid, tema baca, mode Pemula/Anak.
 * Contoh ayat memakai potongan teks mushaf Utsmani apa adanya;
 * penanda hanya menghitung rentang warna, teks tidak diubah.
 */
class V210ReadingTest {

    private fun rules(text: String): List<String> =
        TajwidHighlight.analyze(text).map { it.rule }

    private fun groups(text: String): Set<TajwidHighlight.Group> =
        TajwidHighlight.analyze(text).map { it.group }.toSet()

    @Test
    fun ikhfaNunSakinah() {
        // مِنْ شَرِّ (Al-Falaq 2): nun sakinah bertemu syin = ikhfa.
        val text = "مِن شَرِّ مَا خَلَقَ"
        assertTrue(rules(text).contains("Ikhfa"))
        assertTrue(groups(text).contains(TajwidHighlight.Group.NUN))
    }

    @Test
    fun idghamBigunnahTanwin() {
        // هُدًى لِّلْمُتَّقِينَ potongan Al-Baqarah 2 dan
        // سَلَٰمٌ قَوْلًا مِّن (Yasin 58): tanwin bertemu mim.
        assertTrue(
            rules("سَلَٰمٌ قَوْلًا مِّن رَّبٍّ رَّحِيمٍ")
                .contains("Idgham bigunnah")
        )
    }

    @Test
    fun idghamBilaghunnahDanWaqaf() {
        // Al-Baqarah 2: tanda waqaf kecil dan هُدًى لِّلْمُتَّقِينَ.
        val text = "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ ۛ فِيهِ ۛ " +
            "هُدًى لِّلْمُتَّقِينَ"
        assertTrue(rules(text).contains("Idgham bilaghunnah"))
        assertTrue(groups(text).contains(TajwidHighlight.Group.WAQAF))
        assertTrue(groups(text).contains(TajwidHighlight.Group.MAD))
    }

    @Test
    fun izharNunSakinah() {
        // أَنْعَمْتَ (Al-Fatihah 7): nun sakinah bertemu ain = izhar,
        // mim sakinah bertemu ta = izhar syafawi.
        val text = "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ"
        assertTrue(rules(text).contains("Izhar"))
        assertTrue(rules(text).contains("Izhar syafawi"))
    }

    @Test
    fun iqlabDanIkhfaSyafawi() {
        // تَرْمِيهِم بِحِجَارَةٍ (Al-Fil 4): mim sakinah bertemu ba.
        assertTrue(
            rules("تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ")
                .contains("Ikhfa syafawi")
        )
        // مِنْ بَعْدِ: nun sakinah bertemu ba = iqlab.
        assertTrue(rules("مِنۢ بَعْدِ").contains("Iqlab"))
    }

    @Test
    fun madDanTafkhim() {
        // ٱلرَّحْمَٰنِ: alif kecil mad, ra bersyaddah tafkhim.
        val text = QuranData.BASMALAH
        assertTrue(groups(text).contains(TajwidHighlight.Group.MAD))
        assertTrue(
            groups(text).contains(TajwidHighlight.Group.TAFKHIM)
        )
        // Di basmalah lam jalalah setelah kasrah dibaca tipis;
        // di awal bacaan (Al-Ikhlash 2) dibaca tebal.
        assertTrue(rules("ٱللَّهُ ٱلصَّمَدُ")
            .contains("Lam jalalah tafkhim"))
    }

    @Test
    fun lamJalalahSetelahKasrahTidakTafkhim() {
        // بِسْمِ ٱللَّهِ: lam jalalah setelah kasrah dibaca tipis,
        // tidak diwarnai tafkhim.
        val spans = TajwidHighlight.analyze("بِسْمِ ٱللَّهِ")
        assertTrue(spans.none { it.rule == "Lam jalalah tafkhim" })
    }

    @Test
    fun qalqalahSukunDanAkhirAyat() {
        // قُلْ (Al-Ikhlash 1) qaf berfathah, lam sukun bukan
        // qalqalah; أَحَدٌ akhir ayat dal tanwin bukan qalqalah
        // sukun. Contoh sukun: يَجْعَلْ jim sukun qalqalah.
        assertTrue(rules("وَلَمْ يَجْعَل لَّهُۥ عِوَجَا")
            .contains("Qalqalah"))
        // Huruf qalqalah di akhir ayat: ٱلْفَلَقِ qaf akhir.
        val spans = TajwidHighlight.analyze("قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ")
        assertTrue(spans.any {
            it.group == TajwidHighlight.Group.QALQALAH
        })
    }

    @Test
    fun basmalahKepalaBukanAyat() {
        // Basmalah kepala surah tetap bukan ayat; ayat 1 bersih.
        val raw = QuranData.BASMALAH + " قُلْ هُوَ ٱللَّهُ أَحَدٌ"
        val display = QuranData.displayAyahText(112, 1, raw)
        assertEquals("قُلْ هُوَ ٱللَّهُ أَحَدٌ", display)
        // Al-Fatihah ayat 1 adalah basmalah, tidak dipisah.
        assertEquals(
            QuranData.BASMALAH,
            QuranData.displayAyahText(1, 1, QuranData.BASMALAH)
        )
        // Penanda warna bekerja pada basmalah tanpa mengubah teks.
        val spans = TajwidHighlight.analyze(QuranData.BASMALAH)
        assertTrue(spans.all {
            it.start >= 0 && it.end <= QuranData.BASMALAH.length &&
                it.start < it.end
        })
    }

    @Test
    fun rentangTidakTumpangTindih() {
        val text = "إِنَّ ٱلَّذِينَ كَفَرُوا۟ سَوَآءٌ عَلَيْهِمْ " +
            "ءَأَنذَرْتَهُمْ أَمْ لَمْ تُنذِرْهُمْ لَا يُؤْمِنُونَ"
        val spans = TajwidHighlight.analyze(text)
        val sorted = spans.sortedBy { it.start }
        for (i in 1 until sorted.size) {
            assertTrue(sorted[i].start >= sorted[i - 1].end)
        }
        // أَنذَرْتَهُمْ: nun sakinah bertemu dzal = ikhfa.
        assertTrue(spans.any { it.rule == "Ikhfa" })
    }

    @Test
    fun temaBacaLengkap() {
        val ids = ReadingThemes.ALL.map { it.id }
        assertEquals(
            listOf("bawaan", "kertas", "hijau", "malam", "kontras", "anak"),
            ids
        )
        assertEquals("kertas", ReadingThemes.byId("kertas").id)
        assertEquals("bawaan", ReadingThemes.byId("tidak-ada").id)
        assertEquals("bawaan", ReadingThemes.byId(null).id)
        assertTrue(ReadingThemes.byId("malam").dark)
        assertTrue(ReadingThemes.LATIN_SIZES.contains(14.5f))
        assertTrue(ReadingThemes.LINE_SPACINGS.contains(1.45f))
    }

    @Test
    fun modeBelajarDanBintang() {
        assertEquals(LearnMode.BIASA, LearnMode.parse(null))
        assertEquals(LearnMode.PEMULA, LearnMode.parse("pemula"))
        assertEquals(LearnMode.ANAK, LearnMode.parse("anak"))
        assertEquals(0, KidsLearning.filledStars(0))
        assertEquals(3, KidsLearning.filledStars(3))
        assertEquals(5, KidsLearning.filledStars(5))
        assertEquals(1, KidsLearning.filledStars(6))
        assertEquals(7, KidsLearning.starsEarned(4, 3))
        assertTrue(KidsLearning.SHORT_SURAHS.contains(112))
        assertTrue(KidsLearning.HIJAIYAH_GROUPS.flatten().size == 28)
        assertTrue(KidsLearning.HARAKAT_STEPS.isNotEmpty())
    }

    @Test
    fun setiapKelompokPunyaPelajaran() {
        for (group in TajwidHighlight.Group.entries) {
            assertTrue(
                "pelajaran ${group.lessonId}",
                TajwidData.lesson(group.lessonId) != null
            )
            assertTrue(group.plain.isNotBlank())
        }
    }
}
