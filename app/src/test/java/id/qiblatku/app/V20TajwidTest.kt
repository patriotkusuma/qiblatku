package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit test v2.0: data pelajaran tajwid dan kuisnya. */
class V20TajwidTest {

    @Test
    fun delapanPelajaranDenganIdUnik() {
        assertEquals(8, TajwidData.LESSONS.size)
        val ids = TajwidData.LESSONS.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.isNotBlank() })
    }

    @Test
    fun tiapPelajaranPunyaContohDanBodyDwibahasa() {
        for (lesson in TajwidData.LESSONS) {
            assertTrue(lesson.id, lesson.title.isNotBlank())
            assertTrue(lesson.id, lesson.titleEn.isNotBlank())
            assertTrue(lesson.id, lesson.summary.isNotBlank())
            assertTrue(lesson.id, lesson.summaryEn.isNotBlank())
            assertTrue(lesson.id, lesson.body.size in 3..6)
            assertTrue(lesson.id, lesson.bodyEn.size in 2..4)
            assertTrue(lesson.id, lesson.body.all { it.isNotBlank() })
            assertTrue(lesson.id, lesson.bodyEn.all { it.isNotBlank() })
            assertTrue(lesson.id, lesson.letters.isNotBlank())
            assertTrue(lesson.id, lesson.examples.size >= 2)
            for (example in lesson.examples) {
                assertTrue(lesson.id, example.arabic.isNotBlank())
                assertTrue(lesson.id, example.highlight.isNotBlank())
                assertTrue(lesson.id, example.arabic.contains(example.highlight))
                assertTrue(lesson.id, example.transliteration.isNotBlank())
                assertTrue(lesson.id, example.surah in 1..114)
                assertTrue(lesson.id, example.ayah >= 1)
            }
        }
    }

    @Test
    fun hurufIzharEnamDanIkhfaLimaBelasTercatat() {
        val nun = TajwidData.lesson("nun-sakinah")
        assertNotNull(nun)
        val huruf = nun!!.letters.split(" ").filter { it.isNotBlank() }.toSet()

        val izhar = setOf("ء", "ه", "ع", "ح", "غ", "خ")
        assertEquals(6, izhar.size)
        assertTrue(huruf.containsAll(izhar))

        val ikhfa = setOf(
            "ص", "ذ", "ث", "ك", "ج", "ش", "ق", "س",
            "د", "ط", "ز", "ف", "ت", "ض", "ظ"
        )
        assertEquals(15, ikhfa.size)
        assertTrue(huruf.containsAll(ikhfa))

        // Huruf idgham dan iqlab juga tercatat, dan tidak tumpang tindih
        // dengan huruf izhar maupun ikhfa.
        val idghamBighunnah = setOf("ي", "ن", "م", "و")
        val idghamBilaghunnah = setOf("ل", "ر")
        val iqlab = setOf("ب")
        assertTrue(huruf.containsAll(idghamBighunnah))
        assertTrue(huruf.containsAll(idghamBilaghunnah))
        assertTrue(huruf.containsAll(iqlab))
        val semua = izhar + ikhfa + idghamBighunnah + idghamBilaghunnah + iqlab
        assertEquals(28, semua.size)
        assertEquals(semua, huruf)
    }

    @Test
    fun hurufQalqalahLimaTercatat() {
        val pelajaran = TajwidData.lesson("qalqalah-tafkhim")
        assertNotNull(pelajaran)
        val huruf = pelajaran!!.letters.split(" ").filter { it.isNotBlank() }.toSet()
        assertTrue(huruf.containsAll(setOf("ق", "ط", "ب", "ج", "د")))
    }

    @Test
    fun kuisMinimalSepuluhDanKunciDalamRentangOpsi() {
        assertTrue(TajwidData.QUIZ.size >= 10)
        val ids = TajwidData.QUIZ.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (soal in TajwidData.QUIZ) {
            assertTrue(soal.id, soal.question.isNotBlank())
            assertTrue(soal.id, soal.questionEn.isNotBlank())
            assertTrue(soal.id, soal.arabic.isNotBlank())
            assertTrue(soal.id, soal.options.size >= 2)
            assertEquals(soal.id, soal.options.size, soal.optionsEn.size)
            assertTrue(soal.id, soal.answerIndex in soal.options.indices)
            assertTrue(soal.id, soal.options.all { it.isNotBlank() })
            assertTrue(soal.id, soal.optionsEn.all { it.isNotBlank() })
            assertEquals(soal.id, soal.options.size, soal.options.toSet().size)
            assertTrue(soal.id, soal.explanation.isNotBlank())
            assertTrue(soal.id, soal.explanationEn.isNotBlank())
            assertTrue(soal.id, soal.surah in 1..114)
            assertTrue(soal.id, soal.ayah >= 1)
        }
    }

    @Test
    fun lessonMencariBerdasarkanId() {
        assertEquals("Mim Sakinah", TajwidData.lesson("mim-sakinah")?.title)
        assertNull(TajwidData.lesson("tidak-ada"))
        assertNull(TajwidData.lesson(""))
    }

    @Test
    fun searchBekerja() {
        // Query kosong mengembalikan semua pelajaran.
        assertEquals(TajwidData.LESSONS, TajwidData.search(""))
        assertEquals(TajwidData.LESSONS, TajwidData.search("   "))

        // Kata kunci Bahasa Indonesia, tidak peka huruf besar-kecil.
        val ikhfa = TajwidData.search("IKHFA")
        assertTrue(ikhfa.any { it.id == "nun-sakinah" })
        assertTrue(ikhfa.any { it.id == "mim-sakinah" })

        // Kata kunci Bahasa Inggris.
        val waqf = TajwidData.search("stopping")
        assertTrue(waqf.any { it.id == "waqaf" })

        // Kata yang hanya ada di isi pelajaran.
        val talaqqi = TajwidData.search("talaqqi")
        assertTrue(talaqqi.any { it.id == "latihan-talaqqi" })

        // Kata yang tidak ada menghasilkan daftar kosong.
        assertTrue(TajwidData.search("xyzzy-tidak-ada").isEmpty())
    }
}
