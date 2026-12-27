package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test v2.0.4: teks tajwid tidak menumpuk — pelajaran
 * dibuka per halaman bagian dan paragraf dipecah jadi poin
 * kalimat pendek tanpa mengurangi materi.
 */
class V204TajwidReadingTest {

    @Test
    fun poinKalimatTidakMengurangiMateri() {
        for (lesson in TajwidData.LESSONS) {
            for (paragraph in lesson.body + lesson.bodyEn) {
                val points = TajwidReadingLogic.points(paragraph)
                assertTrue(lesson.id, points.isNotEmpty())
                // Gabungan poin sama dengan paragraf asli
                // (selain spasi di batas kalimat).
                assertEquals(
                    lesson.id,
                    paragraph.replace("  ", " ").trim(),
                    points.joinToString(" ")
                )
            }
        }
    }

    @Test
    fun poinCukupPendekUntukLayarKecil() {
        for (lesson in TajwidData.LESSONS) {
            for (paragraph in lesson.body) {
                for (point in TajwidReadingLogic.points(paragraph)) {
                    assertTrue(
                        "${lesson.id}: $point",
                        point.length <= 260
                    )
                }
            }
        }
    }

    @Test
    fun halamanPelajaranUrutDanLengkap() {
        for (lesson in TajwidData.LESSONS) {
            val isGlossary = lesson.id == "glosarium"
            val pages = TajwidReadingLogic.pages(
                lesson.body.size,
                lesson.examples.size,
                if (isGlossary) TajwidData.GLOSSARY.size else 0
            )
            assertEquals(
                TajwidReadingLogic.PageKind.INTI, pages.first()
            )
            assertEquals(
                TajwidReadingLogic.PageKind.LATIHAN, pages.last()
            )
            assertEquals(
                TajwidReadingLogic.PageKind.INGAT,
                pages[pages.lastIndex - 1]
            )
            assertEquals(
                lesson.body.size,
                pages.count {
                    it == TajwidReadingLogic.PageKind.MATERI
                }
            )
            if (isGlossary) {
                assertEquals(
                    TajwidReadingLogic.termPages(
                        TajwidData.GLOSSARY.size
                    ),
                    pages.count {
                        it == TajwidReadingLogic.PageKind.ISTILAH
                    }
                )
            } else {
                assertEquals(
                    lesson.examples.size,
                    pages.count {
                        it == TajwidReadingLogic.PageKind.CONTOH
                    }
                )
            }
            // Satu layar tidak memuat semua: halaman cukup banyak
            // untuk dibaca satu bagian setiap kali.
            assertTrue(lesson.id, pages.size >= 7)
        }
    }

    @Test
    fun peringatanKesalahanUmumTertangkap() {
        val warnings = TajwidReadingLogic.warnings(
            listOf(
                "Mad dipanjangkan dua harakat. " +
                    "Jangan menambahnya menjadi empat. " +
                    "Bunyi tetap ringan."
            )
        )
        assertEquals(1, warnings.size)
        assertTrue(warnings.first().contains("Jangan"))
        // Pelajaran nyata yang menyebut larangan harus punya
        // halaman peringatan berisi.
        val mad = TajwidData.lesson("mad")!!
        assertTrue(
            TajwidReadingLogic.warnings(mad.body).isNotEmpty()
        )
    }

    @Test
    fun halamanDijagaDalamRentang() {
        assertEquals(0, TajwidReadingLogic.clampPage(-3, 9))
        assertEquals(8, TajwidReadingLogic.clampPage(99, 9))
        assertEquals(4, TajwidReadingLogic.clampPage(4, 9))
        assertEquals(0, TajwidReadingLogic.clampPage(2, 0))
    }

    @Test
    fun materiDanKemajuanTidakBerubah() {
        assertEquals(21, TajwidData.LESSONS.size)
        assertTrue(TajwidData.QUIZ.size >= 40)
        assertTrue(TajwidData.GLOSSARY.size >= 25)
        for (lesson in TajwidData.LESSONS) {
            assertTrue(lesson.body.size >= 3)
            assertTrue(lesson.examples.size >= 2)
            assertTrue(
                TajwidData.quizForLesson(lesson.id).isNotEmpty()
            )
        }
    }
}
