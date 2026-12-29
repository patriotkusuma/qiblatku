package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Al-Qur'an mendalam offline (v2.6.0): cari, mushaf, tafsir. */
class V260QuranDeepTest {

    // Contoh kecil meniru format aset Tanzil; ayat 1 surah 2
    // membawa basmalah menempel seperti berkas aslinya.
    private val arab = mapOf(
        1 to listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
            "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            "مَٰلِكِ يَوْمِ ٱلدِّينِ",
            "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
            "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ"
        ),
        2 to listOf(
            QuranData.BASMALAH + " الٓمٓ",
            "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ"
        ),
        112 to listOf(
            QuranData.BASMALAH + " قُلْ هُوَ ٱللَّهُ أَحَدٌ",
            "ٱللَّهُ ٱلصَّمَدُ",
            "لَمْ يَلِدْ وَلَمْ يُولَدْ",
            "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌ"
        )
    )

    private val arti = mapOf(
        1 to listOf(
            "Dengan menyebut nama Allah Yang Maha Pemurah lagi Maha Penyayang.",
            "Segala puji bagi Allah, Tuhan semesta alam.",
            "Maha Pemurah lagi Maha Penyayang.",
            "Yang menguasai di Hari Pembalasan.",
            "Hanya Engkaulah yang kami sembah, dan hanya kepada Engkaulah kami meminta pertolongan.",
            "Tunjukilah kami jalan yang lurus,",
            "yaitu jalan orang-orang yang telah Engkau beri nikmat kepada mereka;"
        ),
        2 to listOf(
            "Alif Laam Miim.",
            "Kitab (Al Quran) ini tidak ada keraguan padanya; petunjuk bagi mereka yang bertakwa,"
        ),
        112 to listOf(
            "Katakanlah: \"Dialah Allah, Yang Maha Esa.",
            "Allah adalah Tuhan yang bergantung kepada-Nya segala sesuatu.",
            "Dia tiada beranak dan tidak pula diperanakkan,",
            "dan tidak ada seorangpun yang setara dengan Dia\"."
        )
    )

    @Test
    fun cariArabGundulDanBerharakat() {
        // Gundul menemukan teks berharakat Utsmani.
        val gundul = QuranDeepLogic.cariAyat("الرحمن", arab, arti)
        assertTrue(gundul.hasil.any { it.surah == 1 && it.ayat == 1 })
        assertTrue(gundul.hasil.any { it.surah == 1 && it.ayat == 3 })
        // Berharakat menemukan ayat yang sama.
        val berharakat = QuranDeepLogic.cariAyat("ٱلرَّحْمَٰنِ", arab, arti)
        assertEquals(
            gundul.hasil.map { it.surah to it.ayat },
            berharakat.hasil.map { it.surah to it.ayat }
        )
        // Ejaan biasa dengan alif penuh menemukan dagger alif.
        val malik = QuranDeepLogic.cariAyat("مالك", arab, arti)
        assertTrue(malik.hasil.any { it.surah == 1 && it.ayat == 4 })
        // Frasa Arab dua kata.
        val frasa = QuranDeepLogic.cariAyat("رب العالمين", arab, arti)
        assertTrue(frasa.hasil.any { it.surah == 1 && it.ayat == 2 })
    }

    @Test
    fun cariIndonesiaDanBasmalahBukanAyat() {
        val hasil = QuranDeepLogic.cariAyat("bertakwa", arab, arti)
        assertEquals(1, hasil.totalCocok)
        assertEquals(2, hasil.hasil[0].surah)
        assertEquals(2, hasil.hasil[0].ayat)
        assertTrue(hasil.hasil[0].cocokArti)
        assertTrue(hasil.hasil[0].potonganArti.contains("bertakwa"))
        // Basmalah kepala surah tidak ikut dicari sebagai ayat 1:
        // "bismillah" gundul hanya cocok Al-Fatihah ayat 1.
        val basmalah = QuranDeepLogic.cariAyat("بسم الله", arab, arti)
        assertEquals(listOf(1 to 1), basmalah.hasil.map { it.surah to it.ayat })
        // Huruf besar/kecil dan tanda baca tidak mengganggu.
        val besar = QuranDeepLogic.cariAyat("SEMBah,", arab, arti)
        assertTrue(besar.hasil.any { it.surah == 1 && it.ayat == 5 })
    }

    @Test
    fun cariBatasDanTerlaluPendek() {
        val pendek = QuranDeepLogic.cariAyat("di", arab, arti)
        assertTrue(pendek.terlaluPendek)
        assertTrue(pendek.hasil.isEmpty())
        val kosong = QuranDeepLogic.cariAyat("   ", arab, arti)
        assertTrue(kosong.terlaluPendek)
        // Batas tampil dihormati, total tetap dihitung.
        val banyak = QuranDeepLogic.cariAyat("allah", arab, arti, batas = 2)
        assertEquals(2, banyak.hasil.size)
        assertTrue(banyak.totalCocok > 2)
        val tidakAda = QuranDeepLogic.cariAyat("zebra", arab, arti)
        assertEquals(0, tidakAda.totalCocok)
        assertFalse(tidakAda.terlaluPendek)
    }

    @Test
    fun normalisasiHanyaUntukPencarian() {
        assertEquals(
            "الرحمن الرحيم",
            QuranDeepLogic.normalisasiCari("ٱلرَّحْمَٰنِ ٱلرَّحِيمِ")
        )
        assertEquals(
            "maha pemurah",
            QuranDeepLogic.normalisasiCari("Maha  Pemurah!")
        )
    }

    @Test
    fun mushaf604HalamanDanJuz() {
        assertEquals(604, QuranDeepLogic.AWAL_HALAMAN.size)
        assertEquals(30, QuranDeepLogic.AWAL_JUZ.size)
        assertEquals(1 to 1, QuranDeepLogic.AWAL_HALAMAN.first())
        assertEquals(112 to 1, QuranDeepLogic.AWAL_HALAMAN.last())
        // Awal halaman menaik ketat dan mencakup semua ayat.
        val posisi = QuranDeepLogic.AWAL_HALAMAN.map {
            QuranDeepLogic.posisiAyat(it.first, it.second)
        }
        assertTrue(posisi.zipWithNext().all { (a, b) -> a < b })
        var totalAyat = 0
        for (halaman in 1..604) {
            val isi = QuranDeepLogic.isiHalaman(halaman)
            assertEquals(halaman, isi.halaman)
            assertTrue(isi.ayat.isNotEmpty())
            assertEquals(QuranDeepLogic.AWAL_HALAMAN[halaman - 1], isi.ayat.first())
            totalAyat += isi.ayat.size
        }
        assertEquals(QuranData.TOTAL_AYAHS, totalAyat)
        // Halaman terakhir: Al-Ikhlas sampai An-Nas.
        val terakhir = QuranDeepLogic.isiHalaman(604)
        assertEquals(114 to 6, terakhir.ayat.last())
        assertEquals(30, terakhir.juz)
    }

    @Test
    fun halamanDanJuzDariAyat() {
        assertEquals(1, QuranDeepLogic.halamanDariAyat(1, 1))
        assertEquals(1, QuranDeepLogic.juzDariAyat(1, 1))
        assertEquals(2, QuranDeepLogic.halamanDariAyat(2, 1))
        assertEquals(604, QuranDeepLogic.halamanDariAyat(114, 6))
        // Awal juz 2 adalah Al-Baqarah ayat 142.
        assertEquals(2, QuranDeepLogic.juzDariAyat(2, 142))
        assertEquals(1, QuranDeepLogic.juzDariAyat(2, 141))
        assertEquals(
            QuranDeepLogic.halamanDariAyat(2, 142),
            QuranDeepLogic.halamanAwalJuz(2)
        )
        // Setiap awal juz berada di halaman yang memuatnya.
        for (juz in 1..30) {
            val awal = QuranDeepLogic.AWAL_JUZ[juz - 1]
            val isi = QuranDeepLogic.isiHalaman(
                QuranDeepLogic.halamanAwalJuz(juz)
            )
            assertTrue(awal in isi.ayat || isi.juz == juz)
        }
        // Di luar rentang dipotong aman.
        assertEquals(1, QuranDeepLogic.isiHalaman(0).halaman)
        assertEquals(604, QuranDeepLogic.isiHalaman(999).halaman)
    }

    @Test
    fun posisiAyatBolakBalik() {
        assertEquals(0, QuranDeepLogic.posisiAyat(1, 1))
        assertEquals(6235, QuranDeepLogic.posisiAyat(114, 6))
        for ((surah, ayat) in listOf(1 to 7, 2 to 286, 36 to 83, 114 to 6)) {
            assertEquals(
                surah to ayat,
                QuranDeepLogic.ayatDariPosisi(
                    QuranDeepLogic.posisiAyat(surah, ayat)
                )
            )
        }
    }

    @Test
    fun tafsirUrlTerpakuDanUkuran() {
        val urls = QuranDeepLogic.urlTafsir(36)
        assertTrue(urls.all { it.contains("/v1.4.1/") })
        assertTrue(urls.all { it.endsWith("/in-tafsir-jalalayn/36.json") })
        assertEquals(114, QuranDeepLogic.UKURAN_TAFSIR.size)
        assertEquals(114, QuranDeepLogic.SHA256_TAFSIR.size)
        assertTrue(QuranDeepLogic.UKURAN_TAFSIR.all { it > 0 })
        assertTrue(
            QuranDeepLogic.SHA256_TAFSIR.all {
                it.length == 64 && it.all { c -> c.isDigit() || c in 'a'..'f' }
            }
        )
        // Ukuran terukur dari tag v1.4.1 (29 Desember 2026).
        assertEquals(3614, QuranDeepLogic.ukuranTafsir(1))
        assertEquals(239021, QuranDeepLogic.ukuranTafsir(2))
        assertEquals("3,5 KB", QuranDeepLogic.labelUkuran(3614))
        assertEquals("233 KB", QuranDeepLogic.labelUkuran(239021))
    }

    @Test
    fun tafsirVerifikasiSha() {
        val data = "abc".toByteArray()
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            QuranDeepLogic.sha256Hex(data)
        )
        assertFalse(QuranDeepLogic.tafsirUtuh(1, data))
        assertFalse(QuranDeepLogic.tafsirUtuh(1, ByteArray(3614)))
    }

    @Test
    fun parseTafsirJson() {
        val json = """
            [
              {"text": "(Dengan nama Allah) teks \"berkutip\" dan baris\nbaru", "ayah": 1, "surah": 1},
              {"text": "Ayat kedua.", "ayah": 2, "surah": 1},
              {"text": "Surah lain diabaikan.", "ayah": 1, "surah": 2},
              {"text": "", "ayah": 3, "surah": 1},
              {"text": "Di luar rentang.", "ayah": 99, "surah": 1},
              {"text": "Ganda diabaikan.", "ayah": 2, "surah": 1}
            ]
        """.trimIndent()
        val hasil = QuranDeepLogic.parseTafsir(json, 1)
        assertEquals(listOf(1, 2), hasil.map { it.ayat })
        assertTrue(hasil[0].teks.contains("\"berkutip\""))
        assertTrue(hasil[0].teks.contains("\n"))
        assertEquals("Ayat kedua.", hasil[1].teks)
        assertTrue(QuranDeepLogic.parseTafsir("bukan json", 1).isEmpty())
        assertTrue(QuranDeepLogic.parseTafsir("[]", 36).isEmpty())
    }
}
