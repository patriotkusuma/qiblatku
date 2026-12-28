package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji revisi v2.1.1 dari pemilik:
 * - highlight tajwid mewarnai kata utuh, kalimat ayat tidak
 *   dipecah huruf demi huruf dan tidak kepotong kotak;
 * - tombol kembali mengikuti halaman/tab sebelumnya (bug mode
 *   Pemula kembali melompat ke Al-Qur'an);
 * - preset Murottal anak-anak jujur memakai qari berizin.
 */
class V211RevisionTest {

    @Test
    fun highlightPerKataUtuhBerbatasSpasi() {
        // Al-Falaq 2 dan potongan Al-Baqarah 2 (ayat panjang).
        val texts = listOf(
            "مِن شَرِّ مَا خَلَقَ",
            "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ",
            QuranData.BASMALAH,
            "قُلْ هُوَ ٱللَّهُ أَحَدٌ"
        )
        for (text in texts) {
            val spans = TajwidHighlight.wordSpans(text)
            assertTrue(spans.isNotEmpty())
            for (span in spans) {
                // Batas warna selalu di spasi atau tepi teks:
                // tidak ada batas di tengah kata yang memisah huruf.
                assertTrue(
                    span.start == 0 || text[span.start - 1] == ' '
                )
                assertTrue(
                    span.end == text.length || text[span.end] == ' '
                )
                // Kata berwarna tidak mengandung spasi (satu kata).
                assertTrue(!text.substring(span.start, span.end)
                    .contains(' '))
                assertTrue(span.rules.isNotEmpty())
            }
            // Tidak tumpang tindih, urut dari awal ayat.
            for (i in 1 until spans.size) {
                assertTrue(spans[i].start >= spans[i - 1].end)
            }
        }
    }

    @Test
    fun expandToWordUtuh() {
        val text = "مِن شَرِّ مَا خَلَقَ"
        // Rentang nun di dalam kata pertama diperluas ke kata utuh.
        val word = TajwidHighlight.expandToWord(text, 0, 2)
        assertEquals("مِن", text.substring(word.first, word.last + 1))
        // Contoh tajwid yang menyorot sebagian kata jadi kata utuh.
        val example = "وَلَمْ يَجْعَل لَّهُۥ عِوَجَا"
        val start = example.indexOf("يَجْعَل")
        val whole = TajwidHighlight.expandToWord(
            example, start + 2, start + 4
        )
        assertEquals(
            "يَجْعَل", example.substring(whole.first, whole.last + 1)
        )
    }

    @Test
    fun jarakBarisMinimumTidakMemotongHarakat() {
        // v2.1.2: jarak 1,9 terlalu tinggi menurut pemilik;
        // pilihan baru lebih rapat tetapi tetap di atas 1,4.
        assertTrue(ReadingThemes.LINE_SPACINGS.all { it in 1.4f..1.9f })
    }

    @Test
    fun kembaliDariPemulaKePemulaBukanAlQuran() {
        // Jalur bug pemilik: Beranda -> Belajar (Pemula) -> baca
        // surah -> kembali harus ke Belajar Pemula, lalu Beranda.
        val stack = NavigationStack<String>()
        var current = "HOME"
        fun go(next: String) {
            stack.push(current, next)
            current = next
        }
        go("BELAJAR:PEMULA")
        go("QURAN_READ:112:1")
        assertEquals("BELAJAR:PEMULA", stack.pop())
        assertEquals("HOME", stack.pop())
        assertNull(stack.pop())
    }

    @Test
    fun kembaliMengikutiTabDanHalamanSebelumnya() {
        val stack = NavigationStack<String>()
        var current = "HOME"
        fun go(next: String) {
            stack.push(current, next)
            current = next
        }
        // Tab dan halaman bersarang: Atur -> kelompok -> Bantuan,
        // Belajar Anak -> tajwid -> pelajaran halaman 2 -> kuis.
        go("SETTINGS:root")
        stack.push(current) // masuk kelompok di layar sama
        current = "SETTINGS:ADHAN"
        go("HELP")
        assertEquals("SETTINGS:ADHAN", stack.pop())
        assertEquals("SETTINGS:root", stack.pop())
        assertEquals("HOME", stack.pop())

        current = "BELAJAR:ANAK"
        go("TAJWID")
        go("TAJWID_LESSON:nun-sakinah:0")
        stack.push(current) // lanjut bagian di layar sama
        current = "TAJWID_LESSON:nun-sakinah:1"
        go("TAJWID_QUIZ:nun-sakinah")
        assertEquals("TAJWID_LESSON:nun-sakinah:1", stack.pop())
        assertEquals("TAJWID_LESSON:nun-sakinah:0", stack.pop())
        assertEquals("TAJWID", stack.pop())
        assertEquals("BELAJAR:ANAK", stack.pop())
    }

    @Test
    fun segarkanLayarSamaTidakDicatat() {
        val stack = NavigationStack<String>()
        stack.push("QURAN_READ", "QURAN_READ")
        assertTrue(stack.isEmpty())
        stack.push("BELAJAR:PEMULA", "QURAN_READ")
        stack.push("BELAJAR:PEMULA", "QURAN_READ")
        assertEquals(1, stack.size)
    }

    @Test
    fun presetMurottalAnakJujurDanBerizin() {
        val preset = MurottalLogic.KidsPreset
        // Qari preset adalah qari yang sudah berizin di aplikasi.
        assertTrue(
            MurottalLogic.RECITERS.any { it.id == preset.RECITER_ID }
        )
        assertTrue(preset.SPEED < 1.0f)
        assertEquals(3, preset.REPEATS)
        // Dinyatakan jujur bukan suara anak.
        assertTrue(preset.DESC.contains("bukan suara anak"))
        assertTrue(
            KidsLearning.SHORT_SURAHS.all { it in 1..114 }
        )
    }
}
