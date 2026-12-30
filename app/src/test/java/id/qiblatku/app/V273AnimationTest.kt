package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Uji logika animasi halus v2.7.3. */
class V273AnimationTest {

    @Test
    fun animasiHanyaJalanBilaSemuaMengizinkan() {
        assertTrue(AnimationLogic.enabled(true, 1f, false))
        assertFalse(AnimationLogic.enabled(false, 1f, false))
        assertFalse(AnimationLogic.enabled(true, 0f, false))
        // Hemat baterai menyala: animasi berhenti sendiri.
        assertFalse(AnimationLogic.enabled(true, 1f, true))
    }

    @Test
    fun posisiLangitMengikutiJam() {
        // Pagi awal di kiri, tengah hari di tengah, sore di kanan.
        assertTrue(AnimationLogic.skyBodyFraction(6 * 60) < 0.2f)
        val noon = AnimationLogic.skyBodyFraction(12 * 60)
        assertTrue(noon in 0.4f..0.6f)
        assertTrue(AnimationLogic.skyBodyFraction(18 * 60) > 0.85f)
        // Tengah malam bulan di tengah lintasan malam.
        val midnight = AnimationLogic.skyBodyFraction(0)
        assertTrue(midnight in 0.4f..0.7f)
        // Busur tertinggi di tengah.
        assertTrue(
            AnimationLogic.skyBodyHeight(0.5f) >
                AnimationLogic.skyBodyHeight(0.05f)
        )
    }

    @Test
    fun awanBerputarPelan() {
        assertEquals(0f, AnimationLogic.cloudOffsetFraction(0), 0.001f)
        assertEquals(
            0.5f, AnimationLogic.cloudOffsetFraction(45_000), 0.001f
        )
        assertEquals(
            0f, AnimationLogic.cloudOffsetFraction(90_000), 0.001f
        )
    }

    @Test
    fun kompasGetarSekaliSaatTepat() {
        assertTrue(AnimationLogic.compassAligned(5f))
        assertTrue(AnimationLogic.compassAligned(-5f))
        assertFalse(AnimationLogic.compassAligned(6f))
        assertTrue(AnimationLogic.shouldVibrateCompass(false, true))
        assertFalse(AnimationLogic.shouldVibrateCompass(true, true))
        assertFalse(AnimationLogic.shouldVibrateCompass(false, false))
    }

    @Test
    fun arahGeserSurahDanKemajuan() {
        assertEquals(1, AnimationLogic.surahSlideDirection(2, 3))
        assertEquals(-1, AnimationLogic.surahSlideDirection(3, 2))
        assertEquals(0, AnimationLogic.surahSlideDirection(2, 2))
        assertEquals(0f, AnimationLogic.progressFraction(-10), 0.001f)
        assertEquals(0.5f, AnimationLogic.progressFraction(50), 0.001f)
        assertEquals(1f, AnimationLogic.progressFraction(150), 0.001f)
        // Jeda kartu dibatasi agar halaman tidak terasa lambat.
        assertTrue(AnimationLogic.staggerDelayMs(99) <= 300L)
    }
}
