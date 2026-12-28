package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji sorotan kata per kata saat murottal v2.1.3:
 * - data waktu kata asli MP3Quran ter-parse (rapi dan rapat),
 *   basmalah ayat 0 dipertahankan, isti'adzah dibuang;
 * - pemetaan posisi audio ke kata: awal, tengah, akhir ayat,
 *   jeda napas, kata diulang, dan tumpang tindih idgham;
 * - rentang kata utuh berbatas spasi, tanda waqaf berdiri
 *   sendiri bukan kata, kalimat ayat tidak dipecah;
 * - perkiraan cadangan berbobot panjang kata untuk ayat
 *   pendek dan panjang, di luar ayat tidak ada sorotan.
 * Tempo pemutaran tidak mengubah pemetaan: posisi audio dalam
 * milidetik berkas sama pada tempo berapa pun, jadi jeda
 * membekukan sorotan dan lanjut meneruskannya.
 */
class V213WordHighlightTest {

    private val jsonRapi = """
        {
          "data": {
            "surah": 112,
            "complete": true,
            "words": [
              [0, 1, 233, 900, 1],
              [0, 2, 900, 1500, 1],
              [1, 1, 7200, 7600, 1],
              [1, 2, 7600, 8300, 1],
              [1, 3, 8300, 9000, 1],
              [1, 4, 9000, 9900, 1]
            ],
            "estimated": [4]
          }
        }
    """.trimIndent()

    @Test
    fun parseWaktuKataAsliBasmalahDanPerkiraanSumber() {
        val words = MurottalLogic.parseWordTimings(jsonRapi)
        assertEquals(6, words.size)
        // Basmalah pembuka ayat 0, bukan ayat bernomor.
        assertEquals(0, words[0].ayah)
        assertEquals(1, words[0].position)
        assertEquals(1, words[2].ayah)
        // Indeks estimated dari sumber ditandai jujur.
        assertTrue(words[4].estimated)
        assertTrue(!words[3].estimated)
    }

    @Test
    fun parseWaktuKataRapatDanIstiadzahDibuang() {
        val json = """{"data":{"surah":1,"words":[[-1,1,0,200,1],[1,1,233,900,1],[1,2,900,1500,2]]}}"""
        val words = MurottalLogic.parseWordTimings(json)
        assertEquals(2, words.size)
        assertEquals(1, words[0].ayah)
        assertEquals(2, words[1].occurrence)
        assertTrue(MurottalLogic.parseWordTimings("{}").isEmpty())
        assertTrue(MurottalLogic.parseWordTimings("").isEmpty())
    }

    @Test
    fun kataDiAwalTengahAkhirAyat() {
        val words = MurottalLogic.parseWordTimings(jsonRapi)
        // Awal ayat 1.
        assertEquals(1, MurottalLogic.wordAtPosition(words, 7200)?.position)
        // Tengah ayat.
        assertEquals(3, MurottalLogic.wordAtPosition(words, 8600)?.position)
        // Akhir ayat, kata terakhir.
        assertEquals(4, MurottalLogic.wordAtPosition(words, 9800)?.position)
        // Sebelum kata pertama tidak ada sorotan.
        assertNull(MurottalLogic.wordAtPosition(words, 100))
        // Jauh sesudah ayat selesai sorotan hilang.
        assertNull(MurottalLogic.wordAtPosition(words, 60_000))
    }

    @Test
    fun jedaNapasPendekSorotanTetapDiKataTerakhir() {
        val words = listOf(
            MurottalLogic.WordTiming(1, 1, 0, 1000),
            MurottalLogic.WordTiming(1, 2, 3000, 4000)
        )
        // Jeda napas 500 ms: masih kata pertama, tidak berkedip.
        assertEquals(1, MurottalLogic.wordAtPosition(words, 1500)?.position)
        // Jeda lama: sorotan hilang sampai kata berikutnya.
        assertNull(MurottalLogic.wordAtPosition(words, 2900))
        assertEquals(2, MurottalLogic.wordAtPosition(words, 3100)?.position)
    }

    @Test
    fun kataDiulangDanTumpangTindihIdgham() {
        val words = listOf(
            MurottalLogic.WordTiming(1, 10, 1000, 2000, occurrence = 1),
            MurottalLogic.WordTiming(1, 11, 1900, 2800, occurrence = 1),
            MurottalLogic.WordTiming(1, 10, 5000, 6000, occurrence = 2)
        )
        // Tumpang tindih: kata yang paling akhir mulai menang.
        assertEquals(11, MurottalLogic.wordAtPosition(words, 1950)?.position)
        // Pengulangan qari kembali menyorot kata yang sama.
        val repeated = MurottalLogic.wordAtPosition(words, 5500)
        assertEquals(10, repeated?.position)
        assertEquals(2, repeated?.occurrence)
    }

    @Test
    fun rentangKataUtuhBerbatasSpasiDanWaqafBukanKata() {
        val text = "۞ إِنَّ ٱللَّهَ لَا يَسْتَحْىِۦٓ أَن يَضْرِبَ ۚ مَثَلًا"
        val ranges = MurottalLogic.wordRanges(text)
        // Rubu' dan tanda waqaf berdiri sendiri bukan kata.
        assertEquals(7, ranges.size)
        for (range in ranges) {
            val word = text.substring(range)
            assertTrue(word.isNotBlank())
            assertTrue(!word.contains(' '))
            // Berbatas spasi atau tepi teks: huruf tidak dipecah.
            assertTrue(range.first == 0 || text[range.first - 1] == ' ')
            assertTrue(
                range.last + 1 == text.length ||
                    text[range.last + 1] == ' '
            )
        }
        assertEquals("إِنَّ", text.substring(ranges[0]))
        assertEquals("مَثَلًا", text.substring(ranges.last()))
    }

    @Test
    fun basmalahEmpatKataUtuh() {
        val ranges = MurottalLogic.wordRanges(QuranData.BASMALAH)
        assertEquals(4, ranges.size)
        assertEquals(
            QuranData.BASMALAH.split(' '),
            ranges.map { QuranData.BASMALAH.substring(it) }
        )
    }

    @Test
    fun perkiraanKataAyatPendekBerbobotPanjangKata() {
        // Al-Ikhlash ayat 1: empat kata, kata panjang dapat
        // jatah waktu lebih besar daripada kata pendek.
        val text = "قُلْ هُوَ ٱللَّهُ أَحَدٌ"
        val weights = MurottalLogic.wordWeights(text)
        assertEquals(4, weights.size)
        assertEquals(
            1,
            MurottalLogic.estimatedWordPosition(weights, 0, 4000, 100)
        )
        assertEquals(
            4,
            MurottalLogic.estimatedWordPosition(weights, 0, 4000, 3900)
        )
        // Di luar ayat tidak ada sorotan perkiraan.
        assertNull(
            MurottalLogic.estimatedWordPosition(weights, 0, 4000, 4000)
        )
        assertNull(
            MurottalLogic.estimatedWordPosition(weights, 1000, 5000, 500)
        )
    }

    @Test
    fun perkiraanKataAyatPanjangMajuBerurutan() {
        val words = (1..40).map { "كَلِمَة" }
        val text = words.joinToString(" ")
        val weights = MurottalLogic.wordWeights(text)
        var previous = 0
        var position = 0L
        while (position < 40_000L) {
            val current = MurottalLogic.estimatedWordPosition(
                weights, 0, 40_000, position
            ) ?: break
            // Sorotan hanya maju, tidak melompat mundur.
            assertTrue(current >= previous)
            previous = current
            position += 250
        }
        assertEquals(40, previous)
    }

    @Test
    fun urlWaktuKataUntukKeduaQari() {
        for (reciter in MurottalLogic.RECITERS) {
            val url = MurottalLogic.wordTimingsUrl(reciter, 36)
            assertTrue(url.contains(reciter.code))
            assertTrue(url.endsWith("/surahs/36/word-timings"))
        }
    }
}
