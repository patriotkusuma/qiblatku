package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Uji v2.0: bahasa Inggris dan panduan/splash. */
class V20LogicTest {

    @Test
    fun indonesianIsDefaultAndUnchanged() {
        Lang.english = false
        assertEquals("Beranda", Lang.tr("Beranda"))
        assertEquals("Subuh", Lang.prayerName(0))
        assertEquals(
            listOf("Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya"),
            Lang.prayerNames()
        )
    }

    @Test
    fun englishLabelsAndPrayerNames() {
        Lang.english = true
        try {
            assertEquals("Home", Lang.tr("Beranda"))
            assertEquals("Schedule", Lang.tr("Jadwal"))
            assertEquals("Settings", Lang.tr("Atur"))
            assertEquals("Fajr", Lang.prayerName(0))
            assertEquals("Dhuhr", Lang.prayerName(2))
            assertEquals("Isha", Lang.prayerName(5))
            assertEquals("Cancel", Lang.tr("Batal"))
            assertEquals("Encrypted backup", Lang.tr("Cadangan terenkripsi"))
        } finally {
            Lang.english = false
        }
    }

    @Test
    fun englishSentencesAndTemplates() {
        Lang.english = true
        try {
            val reminder = Lang.tr("10 menit lagi Subuh")
            assertTrue(reminder.contains("minutes to"))
            assertTrue(reminder.contains("Fajr"))
            val paused = Lang.tr("Ali 'Imran:20 • Dijeda")
            assertTrue(paused.contains("Paused"))
            val verse = Lang.tr("Putar ayat 20")
            assertEquals("Play verse 20", verse)
        } finally {
            Lang.english = false
        }
    }

    @Test
    fun religiousContentStaysIndonesian() {
        Lang.english = true
        try {
            val dua = DuaData.ALL.first()
            assertEquals(dua.title, Lang.tr(dua.title))
            assertEquals(dua.translation, Lang.tr(dua.translation))
            val name = BelajarData.ASMAUL_HUSNA.first()
            assertEquals(name.meaning, Lang.tr(name.meaning))
        } finally {
            Lang.english = false
        }
    }

    @Test
    fun splashOnceAndNotForDeepLink() {
        assertTrue(OnboardingLogic.shouldShowSplash(false, false))
        assertFalse(OnboardingLogic.shouldShowSplash(true, false))
        assertFalse(OnboardingLogic.shouldShowSplash(false, true))
        assertEquals(0L, OnboardingLogic.splashDurationMs(0f))
        assertTrue(OnboardingLogic.splashDurationMs(1f) in 1200L..1800L)
    }

    @Test
    fun guideOnceSkipFinishRepeat() {
        assertTrue(OnboardingLogic.shouldShowGuide(false))
        assertFalse(OnboardingLogic.shouldShowGuide(true))
        assertEquals(1, OnboardingLogic.nextStep(0))
        assertEquals(
            OnboardingLogic.STEP_COUNT - 1,
            OnboardingLogic.nextStep(OnboardingLogic.STEP_COUNT - 1)
        )
        assertEquals(0, OnboardingLogic.prevStep(0))
        assertTrue(OnboardingLogic.isLast(OnboardingLogic.STEP_COUNT - 1))
        assertFalse(OnboardingLogic.isLast(0))
    }
}
