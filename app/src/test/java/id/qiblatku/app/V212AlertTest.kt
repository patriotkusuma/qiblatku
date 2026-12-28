package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji revisi v2.1.2 dari pemilik:
 * - alert informasi tajwid menyertakan potongan ayat yang
 *   ditekan, utuh menyambung, kata hukum di dalamnya;
 * - jarak antar baris Arab tidak lagi terlalu tinggi dan
 *   nilai lama pengguna dipetakan ke pilihan baru;
 * - cara membaca tiap hukum tersedia bahasa awam.
 */
class V212AlertTest {

    @Test
    fun potonganAyatPendekTampilSeluruhnya() {
        val text = "مِن شَرِّ مَا خَلَقَ"
        val spans = TajwidHighlight.wordSpans(text)
        assertTrue(spans.isNotEmpty())
        val span = spans.first()
        val excerpt = TajwidHighlight.excerptAround(
            text, span.start, span.end
        )
        assertTrue(excerpt.wholeAyah)
        assertEquals(text, excerpt.text)
        // Kata hukum utuh di dalam potongan, berbatas spasi.
        val word = excerpt.text.substring(
            excerpt.highlightStart, excerpt.highlightEnd
        )
        assertEquals(text.substring(span.start, span.end), word)
        assertFalse(word.contains(' '))
    }

    @Test
    fun potonganAyatPanjangPerKataUtuhDiSekitarKataDitekan() {
        // Ayat panjang buatan dari kata-kata utuh berurutan.
        val words = (1..30).map { "كَلِمَة$it" }
        val text = words.joinToString(" ")
        val targetStart = text.indexOf(words[19])
        val excerpt = TajwidHighlight.excerptAround(
            text, targetStart + 2, targetStart + 4
        )
        assertFalse(excerpt.wholeAyah)
        val excerptWords = excerpt.text.split(' ')
        assertEquals(11, excerptWords.size)
        // Kata yang ditekan ada utuh di tengah potongan.
        assertTrue(words[19] in excerptWords)
        assertEquals(
            words[19],
            excerpt.text.substring(
                excerpt.highlightStart, excerpt.highlightEnd
            )
        )
        // Potongan tidak memotong kata: semua katanya kata asli.
        assertTrue(excerptWords.all { it in words })
    }

    @Test
    fun potonganDiAwalDanAkhirAyatTetapUtuh() {
        val words = (1..20).map { "كَلِمَة$it" }
        val text = words.joinToString(" ")
        val first = TajwidHighlight.excerptAround(text, 0, 3)
        assertEquals(words.first(), first.text.split(' ').first())
        val lastStart = text.indexOf(words.last())
        val last = TajwidHighlight.excerptAround(
            text, lastStart, lastStart + 3
        )
        assertEquals(words.last(), last.text.split(' ').last())
        assertEquals(
            words.last(),
            last.text.substring(last.highlightStart, last.highlightEnd)
        )
    }

    @Test
    fun jarakBarisBaruLebihRapatDanNilaiLamaDipetakan() {
        assertEquals(listOf(1.45f, 1.65f, 1.85f), ReadingThemes.LINE_SPACINGS)
        assertEquals(1.45f, ReadingThemes.DEFAULT_LINE_SPACING)
        // Pengguna baru dan nilai lama setara kelegaannya.
        assertEquals(1.45f, ReadingThemes.migrateLineSpacing(null))
        assertEquals(1.45f, ReadingThemes.migrateLineSpacing(1.9f))
        assertEquals(1.65f, ReadingThemes.migrateLineSpacing(2.2f))
        assertEquals(1.85f, ReadingThemes.migrateLineSpacing(2.5f))
        // Nilai baru diteruskan apa adanya.
        assertEquals(1.45f, ReadingThemes.migrateLineSpacing(1.45f))
        assertEquals(1.65f, ReadingThemes.migrateLineSpacing(1.65f))
        assertEquals(1.85f, ReadingThemes.migrateLineSpacing(1.85f))
        assertEquals("Rapat", ReadingThemes.lineSpacingLabel(1.45f))
        assertEquals("Nyaman", ReadingThemes.lineSpacingLabel(1.65f))
        assertEquals("Lega", ReadingThemes.lineSpacingLabel(1.85f))
    }

    @Test
    fun caraMembacaTiapKelompokHukumAda() {
        for (group in TajwidHighlight.Group.entries) {
            val steps = TajwidHighlight.howToRead(group, group.label)
            assertTrue(group.id, steps.size >= 3)
            assertTrue(steps.all { it.isNotBlank() })
        }
        // Hukum spesifik disebut cara bacanya sendiri.
        val ikhfa = TajwidHighlight.howToRead(
            TajwidHighlight.Group.NUN, "Ikhfa"
        ).joinToString(" ")
        assertTrue(ikhfa.contains("samar"))
        val iqlab = TajwidHighlight.howToRead(
            TajwidHighlight.Group.NUN, "Iqlab"
        ).joinToString(" ")
        assertTrue(iqlab.contains("mim"))
    }
}
