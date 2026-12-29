package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Kartu Al-Qur'an di Beranda (v2.3.1). */
class V231HomeQuranTest {

    @Test
    fun surahPilihanCepatEmpatSurahDikenal() {
        assertEquals(listOf(1, 18, 36, 67), HomeQuran.quickSurahs)
        assertEquals(
            listOf("Al-Fatihah", "Al-Kahf", "Yasin", "Al-Mulk"),
            HomeQuran.quickSurahs.map { QuranData.surah(it).latinName }
        )
    }

    @Test
    fun lanjutkanKeAyatTerakhirDibaca() {
        assertEquals(18 to 10, HomeQuran.continueTarget(18 to 10))
        assertTrue(HomeQuran.hasLastRead(18 to 10))
    }

    @Test
    fun belumPernahBacaMulaiDariAlFatihah() {
        assertEquals(1 to 1, HomeQuran.continueTarget(null))
        assertFalse(HomeQuran.hasLastRead(null))
    }

    @Test
    fun nilaiRusakTidakMembuatBerandaGagal() {
        assertEquals(1 to 1, HomeQuran.continueTarget(0 to 5))
        assertEquals(1 to 1, HomeQuran.continueTarget(999 to 5))
        // Ayat melewati jumlah ayat surah dipotong ke ayat terakhir.
        assertEquals(67 to 30, HomeQuran.continueTarget(67 to 999))
        assertEquals(36 to 1, HomeQuran.continueTarget(36 to 0))
    }
}
